package com.megabyte11.hypersuck.core.shizuku

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.IntentSender
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.content.pm.VersionedPackage
import android.os.Build
import android.os.IBinder
import android.os.IInterface
import com.megabyte11.hypersuck.core.debug.DebugLogger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper
import java.util.UUID

/**
 * Invokes Android's official IPackageInstaller Binder API via ShizukuBinderWrapper
 * (the exact mechanism used by Canta), avoiding Android 17's PackageManagerShellCommand
 * CLI block ("only root can delete system app for a particular user").
 */
class ShizukuPackageManager(private val context: Context) {

    companion object {
        private const val TAG = "ShizukuPM"
        private const val DELETE_SYSTEM_APP = 0x00000004
        private const val SHELL_CALLER_PKG = "com.android.shell"
    }

    @SuppressLint("PrivateApi", "UnspecifiedRegisterReceiverFlag")
    suspend fun uninstallForUser0ViaBinder(packageName: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            return@withContext false to "Shizuku binder no disponible"
        }

        val action = "com.megabyte11.hypersuck.UNINSTALL_${UUID.randomUUID()}"
        val statusDeferred = CompletableDeferred<Pair<Int, String>>()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
                if (!statusDeferred.isCompleted) {
                    statusDeferred.complete(status to msg)
                }
            }
        }

        val filter = IntentFilter(action)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

        try {
            val rawPmBinder = SystemServiceHelper.getSystemService("package")
                ?: return@withContext false to "No se obtuvo binder de package"
            val wrappedPmBinder: IBinder = ShizukuBinderWrapper(rawPmBinder)

            val iPmStub = Class.forName("android.content.pm.IPackageManager\$Stub")
            val iPm = iPmStub.getMethod("asInterface", IBinder::class.java)
                .invoke(null, wrappedPmBinder)
                ?: return@withContext false to "IPackageManager nulo"

            val rawInstaller = iPm.javaClass.getMethod("getPackageInstaller").invoke(iPm)
                ?: return@withContext false to "IPackageInstaller nulo"

            // Wrap IPackageInstaller's own binder in ShizukuBinderWrapper so the IPC executes as uid=2000 (shell)
            val installerBinder = (rawInstaller as IInterface).asBinder()
            val wrappedInstallerBinder = ShizukuBinderWrapper(installerBinder)
            val iPiStub = Class.forName("android.content.pm.IPackageInstaller\$Stub")
            val iPackageInstaller = iPiStub.getMethod("asInterface", IBinder::class.java)
                .invoke(null, wrappedInstallerBinder)
                ?: return@withContext false to "IPackageInstaller wrapper nulo"

            val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                packageName.hashCode(),
                Intent(action).setPackage(context.packageName),
                piFlags
            )
            val sender: IntentSender = pendingIntent.intentSender
            val versionedPkg = VersionedPackage(packageName, PackageManager.VERSION_CODE_HIGHEST.toLong())

            // Prefer uninstall(VersionedPackage, callerPackageName, flags, statusReceiver, userId) with DELETE_SYSTEM_APP
            val methods = iPackageInstaller.javaClass.methods
            val uninstall5 = methods.firstOrNull { m ->
                m.name == "uninstall" && m.parameterTypes.size == 5 &&
                    m.parameterTypes[0] == VersionedPackage::class.java &&
                    m.parameterTypes[1] == String::class.java &&
                    m.parameterTypes[2] == Int::class.javaPrimitiveType &&
                    m.parameterTypes[3] == IntentSender::class.java &&
                    m.parameterTypes[4] == Int::class.javaPrimitiveType
            }
            val uninstallExisting4 = methods.firstOrNull { m ->
                m.name == "uninstallExistingPackage" && m.parameterTypes.size == 4 &&
                    m.parameterTypes[0] == VersionedPackage::class.java &&
                    m.parameterTypes[1] == String::class.java &&
                    m.parameterTypes[2] == IntentSender::class.java &&
                    m.parameterTypes[3] == Int::class.javaPrimitiveType
            }

            when {
                uninstallExisting4 != null -> {
                    DebugLogger.info(TAG, "Invocando IPackageInstaller.uninstallExistingPackage($packageName, user=0)")
                    uninstallExisting4.invoke(iPackageInstaller, versionedPkg, SHELL_CALLER_PKG, sender, 0)
                }
                uninstall5 != null -> {
                    DebugLogger.info(TAG, "Invocando IPackageInstaller.uninstall($packageName, DELETE_SYSTEM_APP, user=0)")
                    uninstall5.invoke(iPackageInstaller, versionedPkg, SHELL_CALLER_PKG, DELETE_SYSTEM_APP, sender, 0)
                }
                else -> {
                    return@withContext false to "Firma IPackageInstaller.uninstall no hallada"
                }
            }

            val result = withTimeoutOrNull(4_500L) { statusDeferred.await() }
                ?: return@withContext false to "Timeout esperando respuesta de IPackageInstaller"

            val (statusCode, statusMsg) = result
            if (statusCode == PackageInstaller.STATUS_SUCCESS) {
                DebugLogger.ok(TAG, "Binder IPackageInstaller OK en $packageName")
                true to "Desinstalado limpiamente vía Shizuku Binder (usuario 0)."
            } else {
                DebugLogger.warn(TAG, "Binder IPackageInstaller status=$statusCode msg=$statusMsg en $packageName")
                false to "Binder status=$statusCode ($statusMsg)"
            }
        } catch (t: Throwable) {
            val cause = t.cause ?: t
            DebugLogger.warn(TAG, "Excepción Shizuku Binder en $packageName: ${cause.javaClass.simpleName}: ${cause.message}")
            false to "${cause.javaClass.simpleName}: ${cause.message}"
        } finally {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
