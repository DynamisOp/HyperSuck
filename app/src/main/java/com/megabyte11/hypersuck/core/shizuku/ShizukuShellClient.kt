package com.megabyte11.hypersuck.core.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.megabyte11.hypersuck.BuildConfig
import com.megabyte11.hypersuck.shizuku.IShellService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

/**
 * On-demand Shizuku client. Keeps ZERO background services running once unbound.
 */
class ShizukuShellClient(private val context: Context) {

    companion object {
        const val SHIZUKU_PERMISSION_REQUEST_CODE = 4201
        private const val SERVICE_TAG = "hypersuck_shell_v1"
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    }

    private val _status = MutableStateFlow(ShizukuStatus.NOT_RUNNING)
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    @Volatile
    private var shellService: IShellService? = null
    private val execMutex = Mutex()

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
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        _status.value = ShizukuStatus.NOT_RUNNING
    }

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    bindUserService()
                } else {
                    _status.value = ShizukuStatus.PERMISSION_REQUIRED
                }
            }
        }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service != null && service.pingBinder()) {
                shellService = IShellService.Stub.asInterface(service)
                _status.value = ShizukuStatus.CONNECTED
            } else {
                shellService = null
                _status.value = ShizukuStatus.NOT_RUNNING
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
            if (_status.value == ShizukuStatus.CONNECTED) {
                _status.value = ShizukuStatus.NOT_RUNNING
            }
        }
    }

    fun registerListeners() {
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
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        val alive = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        if (!alive) {
            shellService = null
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        val granted = try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
        if (!granted) {
            _status.value = ShizukuStatus.PERMISSION_REQUIRED
            return
        }
        if (shellService?.asBinder()?.pingBinder() == true) {
            _status.value = ShizukuStatus.CONNECTED
        } else {
            bindUserService()
        }
    }

    fun requestPermissionOrConnect() {
        if (!isShizukuInstalled()) {
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        if (!Shizuku.pingBinder()) {
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            bindUserService()
        } else {
            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
        }
    }

    fun bindUserService() {
        try {
            _status.value = ShizukuStatus.CONNECTING
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        } catch (_: Throwable) {
            _status.value = ShizukuStatus.NOT_RUNNING
        }
    }

    fun unbindUserService() {
        try {
            Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
        } catch (_: Throwable) {
            // Ignore if already unbound or Shizuku stopped
        } finally {
            shellService = null
            if (_status.value == ShizukuStatus.CONNECTED) {
                _status.value = ShizukuStatus.NOT_RUNNING
            }
        }
    }

    suspend fun exec(command: String): CommandResult = withContext(Dispatchers.IO) {
        execMutex.withLock {
            val svc = shellService
            if (svc == null || !svc.asBinder().pingBinder()) {
                return@withContext CommandResult(
                    command = command,
                    stdout = "",
                    stderr = "Shizuku no está conectado.",
                    exitCode = -2
                )
            }
            return@withContext try {
                val raw = svc.runCommand(command)
                parseRaw(command, raw)
            } catch (t: Throwable) {
                CommandResult(command, "", "${t.javaClass.simpleName}: ${t.message}", -1)
            }
        }
    }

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
