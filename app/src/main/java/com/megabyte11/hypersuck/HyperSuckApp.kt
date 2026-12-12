package com.megabyte11.hypersuck

import android.app.Application
import com.megabyte11.hypersuck.core.backup.SnapshotManager
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.data.repository.AppContainmentRepository
import com.megabyte11.hypersuck.data.repository.DebloatRepository
import com.megabyte11.hypersuck.data.repository.GamingStorageRepository
import com.megabyte11.hypersuck.data.repository.OptimizationRepository
import com.megabyte11.hypersuck.data.repository.SystemTelemetryRepository

class HyperSuckApp : Application() {
    lateinit var shizukuClient: ShizukuShellClient
        private set
    lateinit var snapshotManager: SnapshotManager
        private set
    lateinit var telemetryRepository: SystemTelemetryRepository
        private set
    lateinit var optimizationRepository: OptimizationRepository
        private set
    lateinit var debloatRepository: DebloatRepository
        private set
    lateinit var containmentRepository: AppContainmentRepository
        private set
    lateinit var gamingStorageRepository: GamingStorageRepository
        private set

    override fun onCreate() {
        super.onCreate()
        DebugLogger.init(this)
        shizukuClient = ShizukuShellClient(this)
        snapshotManager = SnapshotManager(this)
        telemetryRepository = SystemTelemetryRepository(shizukuClient)
        optimizationRepository = OptimizationRepository(shizukuClient, snapshotManager)
        debloatRepository = DebloatRepository(shizukuClient)
        containmentRepository = AppContainmentRepository(this, shizukuClient)
        gamingStorageRepository = GamingStorageRepository(this, shizukuClient)
    }
}
