# HyperSuck — Optimizador Real para HyperOS 4 (Sin Root · Vía Shizuku)

**HyperSuck** es una aplicación nativa en **Kotlin + Jetpack Compose + Shizuku** construida desde auditorías forenses reales sobre **POCO X7 Pro (`rodin`) / Dimensity 8400-Ultra en HyperOS 4 (Android 17)**.

Sin root, sin placebos obsoletos y sin procesos en segundo plano: aplicas tus ajustes bajo demanda y puedes **apagar Shizuku inmediatamente después**.

## Módulos incluidos

1. **Inicio y Telemetría en Vivo:** Temperatura real (Batería/CPU), RAM física + ZRAM, conteo de servicios (`ServiceRecord`), latencia UFS 4.0, gráfica de tendencia en sesión, **Perfiles Rápidos Transparentes** (muestran exactamente qué cambian antes de aplicar) y **Backup/Restauración JSON**.
2. **Debloat Inteligente (UAD-NG):** Clasificado en **Verde (Seguro)**, **Amarillo (Solo si NO usas ecosistema Xiaomi)** y **Rojo (Candado anti-bootloop para `Joyose`, `PowerKeeper`, `PowerInsight`, `FindDevice`, `SecurityCenter`, `GuardProvider`)**, con Papelera de restauración en 1 toque y fallback automático `appops + stay_stopped` para Android 17.
3. **Energía, Radio y Telemetría:** 31+ ajustes verificados en HyperOS 4 (18 escaneos BLE/Offline Find/XiaoAi/Accesorios, Datos móviles siempre activos, Dual 5G, DNS Privado AdGuard/Cloudflare, Content Capture, Perfetto `traced`, animaciones rápidas nativas, auto-restricción Android 17 `device_config`).
4. **Contención de Apps (`stay_stopped`):** Restricción estricta (`appops` + `bucket` + `force-stop`), escudo automático para mensajería/bancos/alarmas, limpiador de candados RAM (`locked_apps`) y acceso directo a Batería de `PowerKeeper` para persistencia total sin mantener Shizuku abierto.
5. **Gaming Lab · MediaTek & Joyose:** Gestor del driver dedicado **`com.mediatek.mt6989.gamedriver`**, **Google ANGLE (OpenGL → Vulkan)**, perfiles opcionales `cmd game` (mantiene resolución nativa por defecto) e **Inspector en vivo de Joyose / FPSGO / MAGT 3.0 / TurboSched v2** — todo con botones `(i)` explicativos.
6. **UFS 4.0, ART y Mantenimiento Post-OTA:** `fstrim` + `pm art cleanup`, compilador ART selectivo (`speed-profile` / `speed`), chequeo de Extensión de Memoria, usuario fantasma `999` y sección **Política Cero Mitos**.

## Mascota personalizada

Reemplaza los 4 archivos placeholder en `app/src/main/res/drawable/` siguiendo [assets/mascot_guide/README.md](assets/mascot_guide/README.md):
- `mascot_icon.png`
- `mascot_shizuku_idle.png`
- `mascot_optimizing.png`
- `mascot_chill.png`

## Descargar APK

Cada push a `main` compila automáticamente el APK en **GitHub Actions** (`Actions → Build HyperSuck APK → Artifacts → HyperSuck-debug-apk`).
