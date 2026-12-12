package com.megabyte11.hypersuck.core.shizuku

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.IInterface
import android.os.Parcel
import com.megabyte11.hypersuck.core.debug.DebugLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * In-process IntentSender backed by a plain Binder speaking android.content.IIntentSender
 * (same technique used by Canta), avoiding BroadcastReceiver/PendingIntent overhead.
 */
private class LocalIntentSender : Binder() {
    companion object {
        private const val DESCRIPTOR = "android.content.IIntentSender"
    }

    private val result = CompletableFuture<Intent>()

    @SuppressLint("PrivateApi")
    val intentSender: IntentSender by lazy {
        val stubClass = Class.forName("$DESCRIPTOR\$Stub")
        val target = stubClass.getMethod("asInterface", IBinder::class.java).invoke(null, this)
        IntentSender::class.java.getConstructor(Class.forName(DESCRIPTOR)).newInstance(target)
    }

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        if (code != FIRST_CALL_TRANSACTION) return super.onTransact(code, data, reply, flags)
        data.enforceInterface(DESCRIPTOR)
        data.readInt() // result code
        if (data.readInt() != 0) {
            result.complete(Intent.CREATOR.createFromParcel(data))
        }
        return true
    }

    fun await(timeoutMs: Long): Intent? = try {
        result.get(timeoutMs, TimeUnit.MILLISECONDS)
    } catch (_: TimeoutException) {
        null
    }
}

/**
 * Uses the exact same Shizuku Binder mechanism as Canta (PackageOperations.kt):
 * 1) Wraps IPackageInstaller in ShizukuBinderWrapper("com.android.shell", userId=0)
 * 2) Constructs a real android.content.pm.PackageInstaller backed by it
 * 3) Invokes PackageInstaller.uninstall(packageName, DELETE_SYSTEM_APP, LocalIntentSender)
 *    (twice for UPDATED_SYSTEM_APP: first strips update, second removes factory app for user 0).
 * 4) Reinstalls cleanly via IPackageInstaller.installExistingPackage(...).
 */
class ShizukuPackageManager(private val context: Context) {

    companion object {
        private const val TAG = "ShizukuPM"
        private const val DELETE_SYSTEM_APP = 0x00000004
        private const val INSTALL_ALL_WHITELIST_RESTRICTED_PERMISSIONS = 0x00400000
        private const val INSTALLER_PACKAGE = "com.android.shell"
        private const val RESULT_TIMEOUT_MS = 12_000L
    }

    @SuppressLint("PrivateApi")
    private fun obtainWrappedIPackageInstaller(): Pair<Class<*>, Any> {
        val rawPmBinder = SystemServiceHelper.getSystemService("package")
            ?: error("No se obtuvo binder de package")
        val wrappedPmBinder: IBinder = ShizukuBinderWrapper(rawPmBinder)
        val iPmStub = Class.forName("android.content.pm.IPackageManager\$Stub")
        val iPm = iPmStub.getMethod("asInterface", IBinder::class.java).invoke(null, wrappedPmBinder)
            ?: error("IPackageManager nulo")

        val rawInstaller = iPm.javaClass.getMethod("getPackageInstaller").invoke(iPm)
            ?: error("IPackageInstaller nulo")
        val installerBinder = (rawInstaller as IInterface).asBinder()
        val wrappedInstallerBinder = ShizukuBinderWrapper(installerBinder)
        val iPiClass = Class.forName("android.content.pm.IPackageInstaller")
        val iPiStub = Class.forName("android.content.pm.IPackageInstaller\$Stub")
        val iPackageInstaller = iPiStub.getMethod("asInterface", IBinder::class.java)
            .invoke(null, wrappedInstallerBinder)
            ?: error("IPackageInstaller wrapper nulo")
        return iPiClass to iPackageInstaller
    }

    @SuppressLint("PrivateApi")
    private fun buildPrivilegedPackageInstaller(): PackageInstaller {
        val (iPiClass, wrappedIPi) = obtainWrappedIPackageInstaller()
        return if (Build.VERSION.SDK_INT > Build.VERSION_CODES.R) {
            PackageInstaller::class.java
                .getConstructor(
                    iPiClass,
                    String::class.java,
                    String::class.java,
                    Int::class.javaPrimitiveType
                )
                .newInstance(wrappedIPi, INSTALLER_PACKAGE, null, 0)
        } else {
            PackageInstaller::class.java
                .getConstructor(
                    iPiClass,
                    String::class.java,
                    Int::class.javaPrimitiveType
                )
                .newInstance(wrappedIPi, INSTALLER_PACKAGE, 0)
        }
    }

    private fun invokePackageInstallerUninstall(
        installer: PackageInstaller,
        packageName: String,
        flags: Int
    ): Pair<Int, String> {
        val receiver = LocalIntentSender()
        PackageInstaller::class.java
            .getMethod("uninstall", String::class.java, Int::class.javaPrimitiveType, IntentSender::class.java)
            .invoke(installer, packageName, flags, receiver.intentSender)
        val intent = receiver.await(RESULT_TIMEOUT_MS)
            ?: return PackageInstaller.STATUS_FAILURE to "Timeout esperando PackageInstaller"
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        return status to msg
    }

    suspend fun uninstallForUser0ViaBinder(packageName: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            return@withContext false to "Shizuku binder no disponible"
        }

        try {
            val appInfo = runCatching {
                context.packageManager.getApplicationInfo(packageName, PackageManager.MATCH_UNINSTALLED_PACKAGES)
            }.getOrNull()
            val isSystem = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val flags = if (isSystem) DELETE_SYSTEM_APP else 0

            val installer = buildPrivilegedPackageInstaller()
            DebugLogger.info(TAG, "PackageInstaller.uninstall($packageName, flags=$flags, sys=$isSystem, upd=$isUpdatedSystem)")

            // For UPDATED_SYSTEM_APP, first call strips update back to factory; second removes factory app for user 0
            if (isUpdatedSystem) {
                val (s1, m1) = invokePackageInstallerUninstall(installer, packageName, flags)
                DebugLogger.info(TAG, "Paso 1 (quitar actualización) $packageName: status=$s1 ($m1)")
            }

            val (status, msg) = invokePackageInstallerUninstall(installer, packageName, flags)
            if (status == PackageInstaller.STATUS_SUCCESS) {
                DebugLogger.ok(TAG, "PackageInstaller.uninstall OK en $packageName (status=0)")
                true to "Desinstalado limpiamente para usuario 0 (vía Shizuku PackageInstaller)."
            } else {
                DebugLogger.warn(TAG, "PackageInstaller.uninstall falló en $packageName: status=$status ($msg)")
                false to "status=$status ($msg)"
            }
        } catch (t: Throwable) {
            val cause = (t as? InvocationTargetException)?.targetException ?: t.cause ?: t
            DebugLogger.warn(TAG, "Excepción Shizuku PackageInstaller en $packageName: ${cause.javaClass.simpleName}: ${cause.message}")
            false to "${cause.javaClass.simpleName}: ${cause.message}"
        }
    }

    @SuppressLint("PrivateApi")
    suspend fun reinstallForUser0ViaBinder(packageName: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            return@withContext false to "Shizuku binder no disponible"
        }
        try {
            val (iPiClass, wrappedIPi) = obtainWrappedIPackageInstaller()
            val receiver = LocalIntentSender()
            iPiClass.getMethod(
                "installExistingPackage",
                String::class.java,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                IntentSender::class.java,
                Int::class.javaPrimitiveType,
                List::class.java
            ).invoke(
                wrappedIPi,
                packageName,
                INSTALL_ALL_WHITELIST_RESTRICTED_PERMISSIONS,
                PackageManager.INSTALL_REASON_UNKNOWN,
                receiver.intentSender,
                0,
                null
            )
            val intent = receiver.await(RESULT_TIMEOUT_MS)
                ?: return@withContext false to "Timeout reinstalando $packageName"
            val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
            val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
            if (status == PackageInstaller.STATUS_SUCCESS) {
                DebugLogger.ok(TAG, "IPackageInstaller.installExistingPackage OK en $packageName")
                true to "Reinstalado limpiamente para usuario 0."
            } else {
                DebugLogger.warn(TAG, "installExistingPackage status=$status ($msg) en $packageName")
                false to "status=$status ($msg)"
            }
        } catch (t: Throwable) {
            val cause = (t as? InvocationTargetException)?.targetException ?: t.cause ?: t
            DebugLogger.warn(TAG, "Excepción installExistingPackage en $packageName: ${cause.javaClass.simpleName}: ${cause.message}")
            false to "${cause.javaClass.simpleName}: ${cause.message}"
        }
    }
}
