package com.megabyte11.hypersuck.core.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import com.megabyte11.hypersuck.BuildConfig
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.shizuku.IShellService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Method

enum class ShizukuEngineMode(val label: String) {
    NONE("Disconnected"),
    USER_SERVICE("UserService AIDL"),
    DIRECT_PROCESS("DirectProcess (Android 17)")
}

/**
 * Dual-engine on-demand Shizuku client:
 * 1) Tries UserService (daemon=false) with a strict 2.5s timeout.
 * 2) On Android 16/17 / HyperOS 4 where UserService binding may hang,
 *    automatically falls back to Shizuku DirectProcess (newProcess) verified via `id`.
 * Keeps ZERO background services running once disconnected or closed.
 */
class ShizukuShellClient(private val context: Context) {

    companion object {
        const val SHIZUKU_PERMISSION_REQUEST_CODE = 4201
        private const val SERVICE_TAG = "hypersuck_shell_v1"
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        private const val TAG = "Shizuku"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var connectTimeoutJob: Job? = null

    private val _status = MutableStateFlow(ShizukuStatus.NOT_RUNNING)
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    private val _engineMode = MutableStateFlow(ShizukuEngineMode.NONE)
    val engineMode: StateFlow<ShizukuEngineMode> = _engineMode.asStateFlow()

    @Volatile
    private var shellService: IShellService? = null
    private val execMutex = Mutex()

    private val newProcessMethod: Method? by lazy {
        runCatching {
            Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
        }.onFailure {
            DebugLogger.warn(TAG, "Shizuku.newProcess reflection unavailable: ${it.message}")
        }.getOrNull()
    }

    private val userServiceArgs: Shizuku.UserServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ShellUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("shell")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
            .tag(SERVICE_TAG)
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        DebugLogger.info(TAG, "Binder received (Shizuku v${safeShizukuVersion()}, uid=${safeShizukuUid()})")
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        DebugLogger.warn(TAG, "Binder dead: Shizuku stopped")
        connectTimeoutJob?.cancel()
        shellService = null
        _engineMode.value = ShizukuEngineMode.NONE
        _status.value = ShizukuStatus.NOT_RUNNING
    }

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    DebugLogger.ok(TAG, "Shizuku permission granted")
                    connectBestEngine()
                } else {
                    DebugLogger.warn(TAG, "Shizuku permission denied by user")
                    _status.value = ShizukuStatus.PERMISSION_REQUIRED
                }
            }
        }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            connectTimeoutJob?.cancel()
            if (service != null && service.pingBinder()) {
                shellService = IShellService.Stub.asInterface(service)
                _engineMode.value = ShizukuEngineMode.USER_SERVICE
                _status.value = ShizukuStatus.CONNECTED
                DebugLogger.ok(TAG, "UserService connected successfully")
            } else {
                DebugLogger.warn(TAG, "onServiceConnected received null/dead binder, trying DirectProcess")
                tryDirectProcessFallback()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            DebugLogger.warn(TAG, "UserService disconnected")
            shellService = null
            if (_engineMode.value == ShizukuEngineMode.USER_SERVICE) {
                _engineMode.value = ShizukuEngineMode.NONE
                _status.value = ShizukuStatus.NOT_RUNNING
            }
        }
    }

    fun registerListeners() {
        DebugLogger.info(TAG, "Registering Shizuku listeners")
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        refreshStatus()
    }

    fun unregisterAndDisconnect() {
        unbindUserService()
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionListener)
    }

    fun isShizukuInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun refreshStatus() {
        if (!isShizukuInstalled()) {
            DebugLogger.warn(TAG, "Shizuku is not installed")
            _engineMode.value = ShizukuEngineMode.NONE
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        val alive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (!alive) {
            DebugLogger.info(TAG, "pingBinder=false (Shizuku is not running)")
            shellService = null
            _engineMode.value = ShizukuEngineMode.NONE
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        val granted = runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        if (!granted) {
            DebugLogger.info(TAG, "Binder alive but user permission is missing")
            _engineMode.value = ShizukuEngineMode.NONE
            _status.value = ShizukuStatus.PERMISSION_REQUIRED
            return
        }
        if (_status.value == ShizukuStatus.CONNECTED &&
            (_engineMode.value == ShizukuEngineMode.DIRECT_PROCESS || shellService?.asBinder()?.pingBinder() == true)
        ) {
            return
        }
        connectBestEngine()
    }

    fun requestPermissionOrConnect() {
        DebugLogger.info(TAG, "Manual Shizuku connection requested")
        if (!isShizukuInstalled()) {
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            DebugLogger.warn(TAG, "Shizuku is not responding (open the Shizuku app and start it)")
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        if (runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)) {
            connectBestEngine()
        } else {
            DebugLogger.info(TAG, "Requesting user permission (requestCode=$SHIZUKU_PERMISSION_REQUEST_CODE)")
            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
        }
    }

    /**
     * On Android 15+ (SDK >= 35 / HyperOS 3-4), DirectProcess connects in ~18 ms with zero
     * UserService hang or secondary app_process overhead. Falls back cleanly to UserService if needed.
     */
    fun connectBestEngine(preferDirect: Boolean = false) {
        connectTimeoutJob?.cancel()
        _status.value = ShizukuStatus.CONNECTING

        if (preferDirect || Build.VERSION.SDK_INT >= 35) {
            DebugLogger.info(TAG, "Android ${Build.VERSION.RELEASE}: connecting directly via DirectProcess (~20ms)...")
            tryDirectProcessFirst()
            return
        }

        tryBindUserServiceWithFallback()
    }

    private fun tryDirectProcessFirst() {
        scope.launch {
            val test = execViaDirectProcess("id")
            if (test.isSuccess && test.stdout.contains("uid=")) {
                _engineMode.value = ShizukuEngineMode.DIRECT_PROCESS
                _status.value = ShizukuStatus.CONNECTED
                DebugLogger.ok(TAG, "DirectProcess connected immediately: ${test.stdout.substringBefore(" groups=")}")
            } else {
                DebugLogger.warn(TAG, "DirectProcess did not respond (${test.stderr.take(80)}), trying UserService...")
                tryBindUserServiceWithFallback()
            }
        }
    }

    private fun tryBindUserServiceWithFallback() {
        DebugLogger.info(TAG, "Trying UserService (2.5s timeout)...")
        val bindStarted = runCatching {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
            true
        }.onFailure {
            DebugLogger.warn(TAG, "bindUserService threw exception: ${it.javaClass.simpleName}: ${it.message}")
        }.getOrDefault(false)

        if (!bindStarted) {
            tryDirectProcessFallback()
            return
        }

        connectTimeoutJob = scope.launch {
            delay(2_500L)
            if (_status.value == ShizukuStatus.CONNECTING) {
                DebugLogger.warn(TAG, "UserService did not respond in 2.5s. Falling back to DirectProcess...")
                runCatching { Shizuku.unbindUserService(userServiceArgs, serviceConnection, true) }
                tryDirectProcessFallback()
            }
        }
    }

    private fun tryDirectProcessFallback() {
        scope.launch {
            val test = execViaDirectProcess("id")
            if (test.isSuccess && test.stdout.contains("uid=")) {
                _engineMode.value = ShizukuEngineMode.DIRECT_PROCESS
                _status.value = ShizukuStatus.CONNECTED
                DebugLogger.ok(TAG, "DirectProcess connected and verified: ${test.stdout}")
            } else {
                _engineMode.value = ShizukuEngineMode.NONE
                _status.value = ShizukuStatus.NOT_RUNNING
                DebugLogger.error(
                    TAG,
                    "Both engines failed (UserService and DirectProcess). exit=${test.exitCode} err=${test.stderr}"
                )
            }
        }
    }

    fun unbindUserService() {
        connectTimeoutJob?.cancel()
        runCatching {
            Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
        }
        shellService = null
        _engineMode.value = ShizukuEngineMode.NONE
        _status.value = ShizukuStatus.NOT_RUNNING
        DebugLogger.info(TAG, "Cleanly disconnected from Shizuku (0 background processes)")
    }

    suspend fun exec(command: String): CommandResult = withContext(Dispatchers.IO) {
        execMutex.withLock {
            val startMs = System.currentTimeMillis()
            val preview = command.lines().firstOrNull()?.take(90).orEmpty()
            val result = when (_engineMode.value) {
                ShizukuEngineMode.USER_SERVICE -> {
                    val svc = shellService
                    if (svc != null && svc.asBinder().pingBinder()) {
                        runCatching { parseRaw(command, svc.runCommand(command)) }
                            .getOrElse {
                                DebugLogger.warn(TAG, "UserService failed in exec, using DirectProcess: ${it.message}")
                                execViaDirectProcess(command)
                            }
                    } else {
                        execViaDirectProcess(command)
                    }
                }
                ShizukuEngineMode.DIRECT_PROCESS -> execViaDirectProcess(command)
                ShizukuEngineMode.NONE -> CommandResult(command, "", "Shizuku is not connected.", -2)
            }
            val elapsed = System.currentTimeMillis() - startMs
            if (result.isSuccess) {
                DebugLogger.cmd(TAG, "OK (${elapsed}ms) -> $preview")
            } else {
                DebugLogger.error(TAG, "FAIL exit=${result.exitCode} (${elapsed}ms) -> $preview | ${result.stderr.take(140)}")
            }
            result
        }
    }

    private fun execViaDirectProcess(command: String): CommandResult {
        val method = newProcessMethod
            ?: return CommandResult(command, "", "Shizuku.newProcess is unavailable in this version.", -3)
        return try {
            val proc = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            val stdout = BufferedReader(InputStreamReader(proc.inputStream)).use { it.readText() }
            val stderr = BufferedReader(InputStreamReader(proc.errorStream)).use { it.readText() }
            val exitCode = proc.waitFor()
            CommandResult(command, stdout.trim(), stderr.trim(), exitCode)
        } catch (t: Throwable) {
            val cause = t.cause ?: t
            CommandResult(command, "", "${cause.javaClass.simpleName}: ${cause.message}", -1)
        }
    }

    fun diagnosticsSummary(): String {
        val installed = isShizukuInstalled()
        val binder = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val perm = runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)
        return "installed=$installed | binder=$binder | perm=$perm | ver=${safeShizukuVersion()} | uid=${safeShizukuUid()} | engine=${_engineMode.value.label}"
    }

    private fun safeShizukuVersion(): Int = runCatching { Shizuku.getVersion() }.getOrDefault(-1)
    private fun safeShizukuUid(): Int = runCatching { Shizuku.getUid() }.getOrDefault(-1)

    private fun parseRaw(command: String, raw: String): CommandResult {
        val exitLine = raw.substringBefore("\n")
        val exitCode = exitLine.removePrefix("EXIT:").trim().toIntOrNull() ?: -1
        val outStart = raw.indexOf("<<<OUT>>>\n")
        val errStart = raw.indexOf("\n<<<ERR>>>\n")
        if (outStart == -1 || errStart == -1) {
            return CommandResult(command, raw, "", exitCode)
        }
        val stdout = raw.substring(outStart + "<<<OUT>>>\n".length, errStart)
        val stderr = raw.substring(errStart + "\n<<<ERR>>>\n".length)
        return CommandResult(command, stdout.trim(), stderr.trim(), exitCode)
    }
}
