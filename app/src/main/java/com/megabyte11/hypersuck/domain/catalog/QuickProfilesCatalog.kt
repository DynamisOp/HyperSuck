package com.megabyte11.hypersuck.domain.catalog

import com.megabyte11.hypersuck.domain.model.MythEntry
import com.megabyte11.hypersuck.domain.model.QuickProfile

object QuickProfilesCatalog {

    val profiles: List<QuickProfile> = listOf(
        QuickProfile(
            id = "post_reboot",
            name = "Re-aplicar Post-Reinicio",
            tagline = "Restaura en 2 s lo que HyperOS 4 reinicia al encender",
            badge = "POST-BOOT",
            whatItDoesList = listOf(
                "Apaga de nuevo enable_ble_broadcast, fastconnect_service_cloud y miao_xiang (que com.xiaomi.bluetooth reescribe al arrancar).",
                "Apaga wifi_wakeup_enabled, odi_captions_volume_ui_enabled, misettings_support_repost y refuerza disable_voicetrigger.",
                "Saca com.milink.service y com.xiaomi.aicr de la lista blanca de Doze.",
                "Aplica force-stop (stay_stopped=true) a demonios sin uso y apps drenadoras para dejar 0 procesos zombi."
            ),
            whatItDoesNotTouch = "No toca tus juegos, resolución, DPI, cuentas ni apps protegidas (WhatsApp, Telegram, bancos, BatteryGuru).",
            tweakIds = VerifiedTweaksCatalog.postRebootResetIds,
            runPostRebootCleanup = true
        ),
        QuickProfile(
            id = "daily_max_battery",
            name = "Plan Maestro Batería + Fluidez",
            tagline = "Las 31 claves verificadas + contención estricta + TRIM",
            badge = "COMPLETO",
            whatItDoesList = listOf(
                "Guarda primero un Backup JSON automático de tus valores originales si aún no existe.",
                "Aplica las 31 optimizaciones verificadas (BLE/Offline Find, telemetría, Content Capture, Perfetto, animaciones rápidas nativas, tasa adaptativa 60–120 Hz, auto-restricción Android 17).",
                "Saca MiLink y Xiaomi AI de Doze y desactiva Phantom Process Killer.",
                "Contiene apps drenadoras con appops + bucket restricted + stay_stopped (protegiendo mensajería, bancos y alarmas).",
                "Ejecuta fstrim y pm art cleanup para mantener la latencia UFS 4.0 en ~1 ms."
            ),
            whatItDoesNotTouch = "NO baja tu resolución de juegos, NO toca Joyose/PowerKeeper, NO toca Google Play Services ni apps bancarias.",
            tweakIds = VerifiedTweaksCatalog.allTweaks.map { it.id },
            runPostRebootCleanup = true,
            runStrictContainment = true,
            runStorageTrim = true
        ),
        QuickProfile(
            id = "clean_telemetry_only",
            name = "Solo Privacidad y Cero Escaneos",
            tagline = "Corta BLE pasivo, telemetría Xiaomi y raspado IA sin tocar apps",
            badge = "LIGERO",
            whatItDoesList = listOf(
                "Apaga los 18 escaneos BLE/Offline Find/XiaoAi/TV/Gafas/AirPods/Sony.",
                "Corta send_action_app_error (Global + Secure), reportes de seguridad, quality_service y misettings_repost.",
                "Desactiva Content Capture, Live Captions residente, Feed de noticias y detiene Perfetto (traced)."
            ),
            whatItDoesNotTouch = "No restringe ninguna app de usuario, no modifica DNS ni pantalla ni juegos.",
            tweakIds = VerifiedTweaksCatalog.allTweaks
                .filter { it.category.name in listOf("BLE_ECOSYSTEM", "TELEMETRY_AI") }
                .map { it.id }
        )
    )
}

object MythsCatalog {

    val myths: List<MythEntry> = listOf(
        MythEntry(
            claim = "Desinstalar Joyose o PowerKeeper da más FPS y batería",
            verdict = "PELIGROSO",
            explanation = "En HyperOS 4 rompe Game Turbo, la tasa adaptativa 60–120 Hz y el control térmico de 44 °C, degradando la batería Si/C y rompiendo OTAs."
        ),
        MythEntry(
            claim = "cmd tare ahorra batería en HyperOS 4",
            verdict = "NO EXISTE EN HYPEROS",
            explanation = "Probado en vivo en POCO X7 Pro: devuelve 'Can't find service: tare'. Xiaomi reemplazó TARE por PowerKeeper + Millet."
        ),
        MythEntry(
            claim = "device_config set_sync_disabled_for_tests persistent",
            verdict = "RIESGOSO",
            explanation = "Bandera interna de pruebas de Google que congela parches de Phenotype y puede provocar bucles de drenaje en Android 16/17."
        ),
        MythEntry(
            claim = "debug.sf.hw=1 / windowsmgr.max_events_per_sec=300",
            verdict = "PLACEBO OBSOLETO",
            explanation = "Propiedades de Android 4 ignoradas por completo en Android 17. HWUI sobre Vulkan (ro.hwui.use_vulkan=true) ya es obligatorio de fábrica."
        ),
        MythEntry(
            claim = "Poner Google Play Services (GMS) en bucket restricted",
            verdict = "ROMPE APPS",
            explanation = "Retrasa notificaciones push de WhatsApp/Telegram y rompe validaciones de Nequi, Nu, Google Wallet y Play Integrity."
        ),
        MythEntry(
            claim = "Apagar 'Optimización de MIUI/HyperOS' en Desarrollador",
            verdict = "ROMPE PERMISOS",
            explanation = "Desordena permisos, ventanas flotantes, menú compartir y gestión de memoria."
        )
    )
}
