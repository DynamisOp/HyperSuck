package com.megabyte11.hypersuck.domain.catalog

import com.megabyte11.hypersuck.domain.model.DebloatEntry
import com.megabyte11.hypersuck.domain.model.DebloatTier

object DebloatCatalog {

    val entries: List<DebloatEntry> = listOf(
        // ==================== GREEN · SAFE ====================
        DebloatEntry(
            packageName = "com.miui.msa.global",
            name = "MSA (MIUI System Ads)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Motor principal de anuncios dentro de las apps del sistema de HyperOS.",
            ecosystemWarning = "100 % seguro quitarlo. Cero efecto en funciones útiles."
        ),
        DebloatEntry(
            packageName = "com.miui.analytics",
            name = "Xiaomi Analytics",
            tier = DebloatTier.SAFE,
            whatItDoes = "Demonio de recolección de telemetría y estadísticas de uso.",
            ecosystemWarning = "100 % seguro quitarlo. Mejora privacidad y batería."
        ),
        DebloatEntry(
            packageName = "com.miui.daemon",
            name = "MIUI Daemon",
            tier = DebloatTier.SAFE,
            whatItDoes = "Servicio en segundo plano de diagnóstico y métricas de sistema.",
            ecosystemWarning = "100 % seguro quitarlo en ROM Global."
        ),
        DebloatEntry(
            packageName = "com.miui.thirdappassistant",
            name = "Third App Assistant",
            tier = DebloatTier.SAFE,
            whatItDoes = "Asistente oculto de recomendaciones y telemetría de apps de terceros.",
            ecosystemWarning = "Seguro quitarlo o neutralizarlo con appops + stay_stopped."
        ),
        DebloatEntry(
            packageName = "com.android.bookmarkprovider",
            name = "Bookmark Provider",
            tier = DebloatTier.SAFE,
            whatItDoes = "Proveedor heredado de marcadores de navegadores antiguos.",
            ecosystemWarning = "No afecta a Chrome, Brave ni navegadores modernos."
        ),
        DebloatEntry(
            packageName = "com.android.dreams.phototable",
            name = "Salvapantallas Photo Table",
            tier = DebloatTier.SAFE,
            whatItDoes = "Salvapantallas clásico de fotos en base de carga.",
            ecosystemWarning = "100 % seguro quitarlo."
        ),
        DebloatEntry(
            packageName = "com.google.android.partnersetup",
            name = "Google Partner Setup",
            tier = DebloatTier.SAFE,
            whatItDoes = "Asistente usado solo durante la primera configuración del celular nuevo.",
            ecosystemWarning = "Innecesario tras la configuración inicial."
        ),
        DebloatEntry(
            packageName = "com.google.android.safetycore",
            name = "Android System SafetyCore",
            tier = DebloatTier.SAFE,
            whatItDoes = "Clasificador local de contenido multimedia en segundo plano.",
            ecosystemWarning = "Seguro quitarlo si prefieres ahorrar RAM/batería."
        ),
        DebloatEntry(
            packageName = "com.facebook.services",
            name = "Facebook Services",
            tier = DebloatTier.SAFE,
            whatItDoes = "Servicio preinstalado de actualización silenciosa de Meta.",
            ecosystemWarning = "100 % seguro quitarlo; Facebook/WhatsApp siguen funcionando normal."
        ),
        DebloatEntry(
            packageName = "com.facebook.system",
            name = "Facebook App Installer",
            tier = DebloatTier.SAFE,
            whatItDoes = "Instalador silencioso de apps de Meta.",
            ecosystemWarning = "100 % seguro quitarlo."
        ),
        DebloatEntry(
            packageName = "com.facebook.appmanager",
            name = "Facebook App Manager",
            tier = DebloatTier.SAFE,
            whatItDoes = "Gestor en segundo plano de Meta.",
            ecosystemWarning = "100 % seguro quitarlo."
        ),
        DebloatEntry(
            packageName = "com.amazon.appmanager",
            name = "Amazon App Manager",
            tier = DebloatTier.SAFE,
            whatItDoes = "Stub promocional preinstalado de Amazon.",
            ecosystemWarning = "100 % seguro quitarlo."
        ),
        DebloatEntry(
            packageName = "cn.wps.xiaomi.abroad.lite",
            name = "Mi Doc Viewer (WPS Lite)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Visor de documentos WPS preinstalado con anuncios.",
            ecosystemWarning = "Seguro quitarlo si usas Google Drive, PDF reader u otra app."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mipicks",
            name = "GetApps (Tienda Xiaomi)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Tienda alternativa de Xiaomi con notificaciones promocionales.",
            ecosystemWarning = "Seguro quitarlo si usas Play Store. (Se puede restaurar en 1 toque)."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.glgm",
            name = "Game Center Xiaomi",
            tier = DebloatTier.SAFE,
            whatItDoes = "Portal promocional de juegos (NO es Game Turbo).",
            ecosystemWarning = "Quitarlo NO afecta Game Turbo ni WildBoost."
        ),

        // ==================== YELLOW · ONLY WITHOUT ECOSYSTEM ====================
        DebloatEntry(
            packageName = "com.milink.service",
            name = "MiLink / HyperConnect Cast",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Servicio de proyección inalámbrica, Mi Share y continuidad entre equipos Xiaomi.",
            ecosystemWarning = "SOLO quítalo o congélalo si NO proyectas pantalla a TV ni usas tablet/laptop Xiaomi. Si usas Cast o Mi Share, déjalo activo."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.continuity.sdkapp",
            name = "HyperOS Continuity SDK",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Puente de portapapeles compartido y apps continuas entre dispositivos Xiaomi.",
            ecosystemWarning = "SOLO quítalo si usas tu teléfono de forma independiente sin Xiaomi Pad ni PC con HyperConnect."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.hypercomm",
            name = "Xiaomi HyperComm",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Comunicación entre dispositivos del ecosistema HyperOS (llamadas/red compartida).",
            ecosystemWarning = "SOLO quítalo si no tienes otros dispositivos del ecosistema Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mis",
            name = "Xiaomi Interconnectivity (MIS)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Núcleo de descubrimiento de dispositivos del ecosistema Xiaomi.",
            ecosystemWarning = "SOLO quítalo si no usas ecosistema Xiaomi (tablet, reloj, bocina, PC)."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aicr",
            name = "Xiaomi AI Cognition (Galería IA)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Motor IA para borrado mágico, recorte de sujetos y edición IA en Galería.",
            ecosystemWarning = "SOLO quítalo/congélalo si NO usas el borrador IA ni funciones inteligentes de la Galería Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aiservice",
            name = "Xiaomi AI Service",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Servicios auxiliares de HyperAI en segundo plano.",
            ecosystemWarning = "SOLO quítalo si no utilizas funciones de IA nativas de Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.mi.healthglobal",
            name = "Mi Fitness (Salud Global)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "App de seguimiento físico y pulseras/relojes Xiaomi.",
            ecosystemWarning = "SOLO quítalo si NO tienes una Xiaomi Band ni Xiaomi Watch."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.discover",
            name = "Actualizador de Apps del Sistema",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Descarga actualizaciones oficiales de POCO Launcher, Galería y Seguridad.",
            ecosystemWarning = "Recomendación: en vez de borrarlo, mejor congélalo en segundo plano para poder abrirlo tú cuando quieras actualizar."
        ),
        DebloatEntry(
            packageName = "com.miui.cleaner",
            name = "Limpiador Xiaomi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Módulo limpiador de caché de Seguridad.",
            ecosystemWarning = "SOLO congélalo/quítalo si limpias tu caché manualmente y no usas el botón Limpiar de Seguridad."
        ),
        DebloatEntry(
            packageName = "com.google.android.aicore",
            name = "Google AICore (Gemini Nano)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Servicio local de modelos Gemini Nano de Google.",
            ecosystemWarning = "SOLO congélalo si no usas resúmenes IA offline en apps de Google (evita descargas pesadas y uso de RAM)."
        ),

        // ==================== RED · LOCKED ANTI-BOOTLOOP ====================
        DebloatEntry(
            packageName = "com.xiaomi.joyose",
            name = "Joyose (Game Turbo & Térmicas)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Coordina perfiles de Game Turbo, FPSGO, MAGT y protección térmica de 44 °C.",
            ecosystemWarning = "BLOQUEADO: Quitarlo rompe Game Turbo y puede sobrecalentar la batería Si/C."
        ),
        DebloatEntry(
            packageName = "com.miui.powerkeeper",
            name = "PowerKeeper (Energía y 120 Hz)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Controla tasa adaptativa 60–120 Hz, restricciones por app y máquina de estados de energía.",
            ecosystemWarning = "BLOQUEADO: Quitarlo causa drenaje anormal, rompe los 120 Hz dinámicos y falla en OTAs."
        ),
        DebloatEntry(
            packageName = "com.miui.powerinsight",
            name = "PowerInsight (Estadísticas HyperOS 4)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "App privilegiada del menú de Batería en HyperOS 4.",
            ecosystemWarning = "BLOQUEADO: Necesaria para gráficas y salud de batería."
        ),
        DebloatEntry(
            packageName = "com.miui.securitycenter",
            name = "Security Center",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Núcleo de permisos, bloqueo de apps, Game Turbo y energía.",
            ecosystemWarning = "BLOQUEADO: Eliminarlo provoca bootloop seguro en HyperOS."
        ),
        DebloatEntry(
            packageName = "com.miui.guardprovider",
            name = "GuardProvider",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Verificación de paquetes integrada en Seguridad.",
            ecosystemWarning = "BLOQUEADO: Quitarlo provoca cierres forzosos al instalar/actualizar apps."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.finddevice",
            name = "Find Device Framework",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Framework de seguridad de cuenta Xiaomi en arranque.",
            ecosystemWarning = "BLOQUEADO: Eliminarlo garantiza bootloop inmediato."
        ),
        DebloatEntry(
            packageName = "com.mediatek.mt6989.gamedriver",
            name = "MediaTek Game Driver (Mali-G720)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Driver gráfico dedicado de MediaTek para tus juegos y emuladores.",
            ecosystemWarning = "BLOQUEADO: Activo y esencial para el rendimiento gráfico."
        )
    )
}
