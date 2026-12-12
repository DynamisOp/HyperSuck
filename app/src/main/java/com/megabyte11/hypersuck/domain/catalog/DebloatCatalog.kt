package com.megabyte11.hypersuck.domain.catalog

import com.megabyte11.hypersuck.domain.model.DebloatEntry
import com.megabyte11.hypersuck.domain.model.DebloatTier

/**
 * Curated, crash-loop-free Debloat catalog for HyperOS 2/3/4 (Global / POCO / Redmi / Xiaomi).
 * Zero placebo /overlay/ RROs. Every single entry documents explicitly what it affects or breaks.
 */
object DebloatCatalog {

    val entries: List<DebloatEntry> = listOf(
        // ==================== GREEN · 100 % SAFE (30 PACKAGES) ====================
        DebloatEntry(
            packageName = "com.miui.msa.global",
            name = "MSA (MIUI System Ads)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Motor principal de anuncios dentro de las apps del sistema de HyperOS.",
            ecosystemWarning = "No rompe nada útil. Elimina anuncios nativos y ahorra datos/batería."
        ),
        DebloatEntry(
            packageName = "com.miui.analytics",
            name = "Xiaomi Analytics",
            tier = DebloatTier.SAFE,
            whatItDoes = "Demonio de recolección de telemetría y estadísticas de uso.",
            ecosystemWarning = "No rompe nada. Mejora privacidad y reduce actividad en 2.º plano."
        ),
        DebloatEntry(
            packageName = "com.miui.daemon",
            name = "MIUI Daemon",
            tier = DebloatTier.SAFE,
            whatItDoes = "Servicio oculto de diagnóstico y métricas del sistema.",
            ecosystemWarning = "No rompe nada en ROM Global."
        ),
        DebloatEntry(
            packageName = "com.miui.bugreport",
            name = "Informes de Errores Xiaomi",
            tier = DebloatTier.SAFE,
            whatItDoes = "Recopila y sube logs de errores del sistema a servidores de Xiaomi.",
            ecosystemWarning = "Solo quita el generador de reportes de fallos de Xiaomi; no afecta la estabilidad."
        ),
        DebloatEntry(
            packageName = "com.miui.miservice",
            name = "Servicios y Comentarios",
            tier = DebloatTier.SAFE,
            whatItDoes = "App de soporte y envío de feedback a Xiaomi.",
            ecosystemWarning = "No rompe nada del sistema; solo quita la opción 'Comentarios' de Ajustes."
        ),
        DebloatEntry(
            packageName = "com.miui.yellowpage",
            name = "Páginas Amarillas Xiaomi",
            tier = DebloatTier.SAFE,
            whatItDoes = "Identificador comercial de números heredado de MIUI China.",
            ecosystemWarning = "No afecta llamadas ni el identificador de spam de Google Teléfono."
        ),
        DebloatEntry(
            packageName = "com.miui.hybrid",
            name = "Quick Apps (Hybrid)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Motor de mini-apps web sin instalación de Xiaomi.",
            ecosystemWarning = "No rompe apps normales ni Play Store."
        ),
        DebloatEntry(
            packageName = "com.miui.hybrid.accessory",
            name = "Accesorio Quick Apps",
            tier = DebloatTier.SAFE,
            whatItDoes = "Complemento en segundo plano de Quick Apps.",
            ecosystemWarning = "No rompe ninguna función útil."
        ),
        DebloatEntry(
            packageName = "com.miui.thirdappassistant",
            name = "Third App Assistant",
            tier = DebloatTier.SAFE,
            whatItDoes = "Asistente oculto de recomendaciones y telemetría de apps de terceros.",
            ecosystemWarning = "No rompe ninguna app instalada."
        ),
        DebloatEntry(
            packageName = "com.miui.android.fashiongallery",
            name = "Carrusel de Fondos (Glance)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Cambia el fondo de bloqueo por noticias y anuncios en segundo plano.",
            ecosystemWarning = "Quita solo el carrusel promocional; tus fondos normales siguen intactos."
        ),
        DebloatEntry(
            packageName = "com.miui.global.minusscreen",
            name = "Bóveda de Apps (App Vault)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Pantalla -1 de noticias y widgets promocionales a la izquierda del inicio.",
            ecosystemWarning = "No afecta el launcher ni widgets del escritorio principal."
        ),
        DebloatEntry(
            packageName = "com.miui.videoplayer",
            name = "Mi Video",
            tier = DebloatTier.SAFE,
            whatItDoes = "Reproductor con anuncios y notificaciones frecuentes de Xiaomi.",
            ecosystemWarning = "La Galería sigue reproduciendo videos normal (o usa VLC / MX Player)."
        ),
        DebloatEntry(
            packageName = "com.miui.player",
            name = "Mi Música",
            tier = DebloatTier.SAFE,
            whatItDoes = "Reproductor de música preinstalado con anuncios y recomendaciones.",
            ecosystemWarning = "No afecta Spotify, YouTube Music ni otros reproductores."
        ),
        DebloatEntry(
            packageName = "com.android.browser",
            name = "Mi Browser (Clásico)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Navegador nativo de Xiaomi con feed de noticias y telemetría.",
            ecosystemWarning = "No afecta Chrome, Brave ni Firefox."
        ),
        DebloatEntry(
            packageName = "com.mi.globalbrowser",
            name = "Mi Browser Global",
            tier = DebloatTier.SAFE,
            whatItDoes = "Navegador global de Xiaomi con notificaciones promocionales.",
            ecosystemWarning = "Asegúrate de tener otro navegador (Chrome/Brave) antes de quitarlo."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mipicks",
            name = "GetApps (Tienda Xiaomi)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Tienda alternativa de Xiaomi con notificaciones de anuncios.",
            ecosystemWarning = "No afecta Google Play Store ni el Actualizador de Apps del Sistema."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.glgm",
            name = "Game Center Xiaomi",
            tier = DebloatTier.SAFE,
            whatItDoes = "Portal promocional de juegos (NO es Game Turbo).",
            ecosystemWarning = "Quitarlo NO afecta Game Turbo ni WildBoost."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.payment",
            name = "Mi Coin / Pagos Xiaomi",
            tier = DebloatTier.SAFE,
            whatItDoes = "Servicio de monedas virtuales de la tienda de temas china/global.",
            ecosystemWarning = "No afecta Google Wallet, NFC ni pagos bancarios."
        ),
        DebloatEntry(
            packageName = "com.mipay.wallet.in",
            name = "Mi Pay / Mi Credit (Stub)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Servicio financiero regional preinstalado de Xiaomi.",
            ecosystemWarning = "No afecta Google Wallet ni tus apps bancarias."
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
            ecosystemWarning = "No rompe nada; no afecta el Always-On Display (AOD)."
        ),
        DebloatEntry(
            packageName = "com.android.dreams.basic",
            name = "Salvapantallas Básicos",
            tier = DebloatTier.SAFE,
            whatItDoes = "Salvapantallas genérico de colores al cargar.",
            ecosystemWarning = "No rompe nada ni afecta el AOD."
        ),
        DebloatEntry(
            packageName = "com.google.android.partnersetup",
            name = "Google Partner Setup",
            tier = DebloatTier.SAFE,
            whatItDoes = "Asistente usado solo durante la primera configuración del equipo nuevo.",
            ecosystemWarning = "Innecesario tras configurar el teléfono; no afecta Google Play."
        ),
        DebloatEntry(
            packageName = "com.google.android.feedback",
            name = "Agente de Comentarios Google",
            tier = DebloatTier.SAFE,
            whatItDoes = "Envía capturas y reportes cuando una app de Google se cierra.",
            ecosystemWarning = "No afecta el funcionamiento de ninguna app de Google."
        ),
        DebloatEntry(
            packageName = "com.google.android.safetycore",
            name = "Android System SafetyCore",
            tier = DebloatTier.SAFE,
            whatItDoes = "Clasificador local de imágenes en segundo plano de Google.",
            ecosystemWarning = "Solo desactiva el filtro local de contenido sensible en Google Mensajes."
        ),
        DebloatEntry(
            packageName = "com.facebook.services",
            name = "Facebook Services",
            tier = DebloatTier.SAFE,
            whatItDoes = "Servicio oculto de actualización silenciosa de Meta.",
            ecosystemWarning = "No rompe Facebook, Instagram ni WhatsApp."
        ),
        DebloatEntry(
            packageName = "com.facebook.system",
            name = "Facebook App Installer",
            tier = DebloatTier.SAFE,
            whatItDoes = "Instalador silencioso preinstalado de Meta.",
            ecosystemWarning = "No rompe ninguna app de Meta."
        ),
        DebloatEntry(
            packageName = "com.facebook.appmanager",
            name = "Facebook App Manager",
            tier = DebloatTier.SAFE,
            whatItDoes = "Gestor en segundo plano de Meta.",
            ecosystemWarning = "No rompe ninguna app de Meta."
        ),
        DebloatEntry(
            packageName = "com.amazon.appmanager",
            name = "Amazon App Manager",
            tier = DebloatTier.SAFE,
            whatItDoes = "Stub promocional preinstalado de Amazon.",
            ecosystemWarning = "No rompe la app de Amazon Compras ni Prime Video."
        ),
        DebloatEntry(
            packageName = "cn.wps.xiaomi.abroad.lite",
            name = "Mi Doc Viewer (WPS Lite)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Visor de documentos WPS preinstalado con anuncios.",
            ecosystemWarning = "Solo quita el visor integrado; puedes abrir PDFs/Docs con Google Drive u otra app."
        ),

        // ==================== YELLOW · OPTIONAL / ECOSYSTEM (23 PACKAGES) ====================
        DebloatEntry(
            packageName = "com.milink.service",
            name = "MiLink / HyperConnect Cast",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Proyección inalámbrica a TV, Mi Share y continuidad Xiaomi.",
            ecosystemWarning = "Rompe: proyectar pantalla a TV (Cast) y Mi Share con otros equipos Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.continuity.sdkapp",
            name = "HyperOS Continuity SDK",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Portapapeles compartido y apps continuas entre dispositivos Xiaomi.",
            ecosystemWarning = "Rompe: copiar/pegar y abrir apps entre tu celular y una Xiaomi Pad o PC."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.hypercomm",
            name = "Xiaomi HyperComm",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Llamadas y red compartida dentro del ecosistema HyperOS.",
            ecosystemWarning = "Rompe: contestar llamadas o compartir 5G automáticamente con tablet/laptop Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mis",
            name = "Xiaomi Interconnectivity (MIS)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Núcleo de descubrimiento cercano del ecosistema Xiaomi.",
            ecosystemWarning = "Rompe: conexión rápida automática con tablets, bocinas o PCs Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aicr",
            name = "Galería IA (AICR)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Motor IA para borrador mágico, recorte de sujetos y expansión en Galería.",
            ecosystemWarning = "Rompe: Borrador IA y edición inteligente dentro de la Galería de Xiaomi."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aiservice",
            name = "Xiaomi AI Service",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Servicios auxiliares de HyperAI en segundo plano.",
            ecosystemWarning = "Rompe: funciones nativas de HyperAI (subtítulos/resúmenes IA de Xiaomi)."
        ),
        DebloatEntry(
            packageName = "com.mi.healthglobal",
            name = "Mi Fitness (Salud Global)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "App de seguimiento físico y relojes/pulseras Xiaomi.",
            ecosystemWarning = "Rompe: vinculación y datos de Xiaomi Band / Xiaomi Watch."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.discover",
            name = "Actualizador de Apps Sistema",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Descarga actualizaciones de POCO Launcher, Galería y Seguridad.",
            ecosystemWarning = "Rompe: 'Actualizador de aplicaciones del sistema' en Ajustes (mejor congélalo en Apps)."
        ),
        DebloatEntry(
            packageName = "com.miui.cleaner",
            name = "Limpiador Xiaomi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Módulo limpiador de caché integrado en la app Seguridad.",
            ecosystemWarning = "Rompe: el botón 'Limpiador' dentro de Seguridad (no afecta el resto de Seguridad)."
        ),
        DebloatEntry(
            packageName = "com.google.android.aicore",
            name = "Google AICore (Gemini Nano)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Motor local de modelos Gemini Nano de Google en segundo plano.",
            ecosystemWarning = "Rompe: funciones IA sin conexión en apps de Google (no afecta la app normal de Gemini web)."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.midrop",
            name = "ShareMe (Mi Drop)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "App de envío de archivos por Wi-Fi Direct de Xiaomi.",
            ecosystemWarning = "Rompe: solo ShareMe (Quick Share de Google y Bluetooth siguen intactos)."
        ),
        DebloatEntry(
            packageName = "com.duokan.phone.remotecontroller",
            name = "Mi Remote (Infrarrojo IR)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Control remoto para TV/aire acondicionado por el emisor IR.",
            ecosystemWarning = "Rompe: el control remoto nativo por infrarrojo (puedes usar otra app IR)."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.scanner",
            name = "Escáner Xiaomi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "App independiente para escanear QR y documentos.",
            ecosystemWarning = "Rompe: la app Escáner y el acceso directo de escaneo (la cámara sigue leyendo QR)."
        ),
        DebloatEntry(
            packageName = "com.miui.compass",
            name = "Brújula Xiaomi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "App de brújula y nivelador preinstalada.",
            ecosystemWarning = "Rompe: solo la app de Brújula (Google Maps y el sensor magnético siguen normales)."
        ),
        DebloatEntry(
            packageName = "com.miui.phrase",
            name = "Frases Frecuentes Xiaomi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Accesos rápidos de texto al seleccionar campos de escritura.",
            ecosystemWarning = "Rompe: solo la función 'Frases frecuentes' del menú emergente al escribir."
        ),
        DebloatEntry(
            packageName = "com.miui.cloudbackup",
            name = "Copia en la Nube Xiaomi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Respaldos automáticos de fotos/ajustes en Xiaomi Cloud.",
            ecosystemWarning = "Rompe: backups automáticos en Xiaomi Cloud (NO afecta Google Fotos ni Google Drive)."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.wellbeing",
            name = "Bienestar Digital",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Rastrea tiempo de uso de cada app en segundo plano.",
            ecosystemWarning = "Rompe: 'Bienestar digital y controles parentales' en Ajustes."
        ),
        DebloatEntry(
            packageName = "com.google.android.projection.gearhead",
            name = "Android Auto",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Conecta el celular con la pantalla multimedia de un automóvil.",
            ecosystemWarning = "Rompe: proyección en pantalla de autos con Android Auto."
        ),
        DebloatEntry(
            packageName = "com.google.android.videos",
            name = "Google TV",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "App de películas y control remoto de Google TV.",
            ecosystemWarning = "Rompe: solo la app Google TV (YouTube y Chromecast siguen normales)."
        ),
        DebloatEntry(
            packageName = "com.google.android.play.games",
            name = "Google Play Juegos",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Perfil, logros y guardado en la nube de Play Games.",
            ecosystemWarning = "Rompe: inicio de sesión automático y partidas en la nube de juegos que usan Play Games."
        ),
        DebloatEntry(
            packageName = "com.google.android.marvin.talkback",
            name = "TalkBack (Accesibilidad)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Lector de pantalla por voz de Google para accesibilidad.",
            ecosystemWarning = "Rompe: TalkBack y menús de accesibilidad hablada."
        ),
        DebloatEntry(
            packageName = "com.android.bips",
            name = "Servicio de Impresión Wi-Fi",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Descubre impresoras en tu red Wi-Fi local.",
            ecosystemWarning = "Rompe: imprimir directamente por Wi-Fi desde Android."
        ),
        DebloatEntry(
            packageName = "com.android.wallpaper.livepicker",
            name = "Selector de Fondos Animados",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Permite aplicar fondos de pantalla animados 3D de terceros.",
            ecosystemWarning = "Rompe: establecer fondos animados (Live Wallpapers); los fondos normales siguen igual."
        ),

        // ==================== RED · LOCKED ANTI-BOOTLOOP (9 PACKAGES) ====================
        DebloatEntry(
            packageName = "com.xiaomi.joyose",
            name = "Joyose (Game Turbo & Térmicas)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Coordina perfiles de Game Turbo, FPSGO, MAGT y protección térmica de 44 °C.",
            ecosystemWarning = "BLOQUEADO: Quitarlo rompe Game Turbo y puede sobrecalentar la batería."
        ),
        DebloatEntry(
            packageName = "com.miui.powerkeeper",
            name = "PowerKeeper (Energía y 120 Hz)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Controla tasa adaptativa 60–120 Hz, restricciones por app y energía.",
            ecosystemWarning = "BLOQUEADO: Quitarlo rompe los 120 Hz dinámicos y causa drenaje anormal."
        ),
        DebloatEntry(
            packageName = "com.miui.powerinsight",
            name = "PowerInsight (Batería HyperOS 4)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Módulo privilegiado del menú de Batería en HyperOS 4.",
            ecosystemWarning = "BLOQUEADO: Necesario para gráficas y salud de batería."
        ),
        DebloatEntry(
            packageName = "com.miui.securitycenter",
            name = "Security Center",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Núcleo de permisos, bloqueo de apps, Game Turbo y batería.",
            ecosystemWarning = "BLOQUEADO: Eliminarlo provoca bootloop seguro en HyperOS."
        ),
        DebloatEntry(
            packageName = "com.miui.guardprovider",
            name = "GuardProvider",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Verificación de paquetes integrada en Seguridad.",
            ecosystemWarning = "BLOQUEADO: Quitarlo provoca cierres al instalar o actualizar apps."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.finddevice",
            name = "Find Device Framework",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Framework de seguridad de cuenta Xiaomi en arranque.",
            ecosystemWarning = "BLOQUEADO: Eliminarlo garantiza bootloop inmediato."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.account",
            name = "Cuenta Xiaomi (Mi Account)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Autenticación de cuenta Xiaomi, seguridad y ajustes de sistema.",
            ecosystemWarning = "BLOQUEADO: Quitarlo rompe Seguridad, Mi Account y puede impedir iniciar sesión tras OTA."
        ),
        DebloatEntry(
            packageName = "com.mi.android.globallauncher",
            name = "POCO / HyperOS Launcher",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Escritorio principal, gestos de navegación y apps recientes.",
            ecosystemWarning = "BLOQUEADO: Eliminarlo deja pantalla negra y rompe gestos del sistema."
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
