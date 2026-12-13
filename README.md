<div align="center">

<img src="docs/banner.svg" alt="HyperSuck Banner" width="100%" />

<br /><br />

[![Descargar Última Versión](https://img.shields.io/badge/DESCARGAR_APK-RELEASES-00C896?style=for-the-badge&logo=android&logoColor=white)](https://github.com/megabyte11/HyperSuck/releases/latest)
[![Requiere Shizuku](https://img.shields.io/badge/SIN_ROOT-SHIZUKU-3B82F6?style=for-the-badge&logo=shield&logoColor=white)](https://shizuku.rikka.app/)
[![GitHub Release](https://img.shields.io/github/v/release/megabyte11/HyperSuck?include_prereleases&style=for-the-badge&label=VERSI%C3%93N&color=7C4DFF)](https://github.com/megabyte11/HyperSuck/releases)
[![Compilación CI](https://img.shields.io/github/actions/workflow/status/megabyte11/HyperSuck/build-apk.yml?style=for-the-badge&label=BUILD&logo=githubactions&logoColor=white)](https://github.com/megabyte11/HyperSuck/actions)

<br />

![Probado en POCO X7 Pro 12GB](https://img.shields.io/badge/Probado_en-POCO_X7_Pro_(12_GB_RAM)-10B981?style=flat-square&logo=xiaomi&logoColor=white)
![HyperOS 4](https://img.shields.io/badge/HyperOS-4.0_%7C_Android_17-0EA5E9?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Peso APK](https://img.shields.io/badge/APK_Release-~3_MB-F59E0B?style=flat-square)

<br />

**Optimiza batería, fluidez, privacidad y juegos en HyperOS sin Root, sin placebos y sin procesos consumiendo batería en segundo plano.**

[✨ Qué hace](#-qué-hace-hypersuck) •
[🧩 Módulos](#-módulos-de-la-aplicación) •
[📱 Dispositivo probado](#-probado-en-hardware-real) •
[🚀 Instalación](#-guía-de-instalación-rápida) •
[❓ FAQ](#-preguntas-frecuentes)

</div>

---

## ✨ ¿Qué hace HyperSuck?

HyperOS viene cargado de escaneos BLE pasivos, telemetría en segundo plano, apps preinstaladas que se despiertan solas y funciones ocultas que desperdician batería y RAM. **HyperSuck** te da control real sobre todo eso desde una interfaz oscura limpia, transparente y pensada para usarse en pocos toques:

| Característica | Qué significa para ti |
| :--- | :--- |
| 🔓 **Sin Root ni desbloquear Bootloader** | Funciona 100% mediante **Shizuku** (depuración inalámbrica), manteniendo tu garantía y tus apps bancarias intactas. |
| 🔋 **0% en segundo plano** | Aplicas tus ajustes bajo demanda y puedes **apagar Shizuku inmediatamente después**. HyperSuck no deja servicios ocultos drenando batería. |
| 🧪 **Cero placebos** | Solo incluye ajustes verificados directamente en HyperOS 4 / Android 17. Nada de parámetros inventados o obsoletos de Android 9. |
| 🛡️ **Escudo Anti-Bootloop y Apps Críticas** | Bloquea la eliminación de paquetes vitales (`Joyose`, `PowerKeeper`, `SecurityCenter`, `FindDevice`) y protege automáticamente tus apps de mensajería, bancos y alarmas. |
| ↩️ **100% Reversible (Backup JSON)** | Antes de tu primera optimización crea una copia automática de tus valores originales para revertir todo en 1 toque. |
| ℹ️ **Transparencia total** | Cada perfil rápido tiene botón **"Ver qué cambia"** y cada ajuste incluye su botón **`(i)`** explicando qué hace y cómo afecta al teléfono. |

---

## 📱 Probado en hardware real

> [!TIP]
> **Dispositivo principal de pruebas:** **POCO X7 Pro — 12 GB RAM** (`rodin` · MediaTek Dimensity 8400-Ultra · HyperOS 4.0.2.0 / Android 17).
>
> Compatible con otros teléfonos **Xiaomi, Redmi y POCO** con **HyperOS** (Android 10–17). Los módulos específicos de hardware (como el driver dedicado de MediaTek en *Gaming Lab*) se detectan automáticamente según tu dispositivo.

---

## 🧩 Módulos de la aplicación

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>📊 1. Inicio y Auditor en Vivo</h3>
      <ul>
        <li>Lectura dinámica de hardware (SoC, GPU, almacenamiento flash), temperatura (Batería / CPU), <strong>Margen Térmico Predictivo (30 s)</strong>, RAM física + ZRAM y servicios activos.</li>
        <li><strong>Auditor de Wakeups, Syncs y Jobs</strong> para identificar al instante qué apps despiertan más el CPU desde el arranque.</li>
        <li><strong>Perfiles Rápidos:</strong> <em>Post-Reinicio</em> (incluye profilers y <code>logcat -G 64K</code>), <em>Plan Maestro Batería + Fluidez</em> y <em>Solo Privacidad</em>.</li>
        <li>Respaldo automático, <strong>Restauración Total en 1 toque</strong> (Ajustes + Apps a Libre) y aviso ligero de actualizaciones desde GitHub Releases (0% segundo plano).</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🧹 2. Debloat Inteligente (Semáforo — +140 paquetes)</h3>
      <ul>
        <li>🟢 <strong>Verde (Seguro):</strong> +55 módulos de telemetría, publicidad del sistema y bloatware sin efectos secundarios.</li>
        <li>🟡 <strong>Amarillo (Ecosistema):</strong> +70 paquetes opcionales marcados con advertencia exacta antes de quitarlos.</li>
        <li>🔴 <strong>Rojo (Protegido + Desbloqueo Experto):</strong> candado anti-bootloop para paquetes críticos con diálogo rojo de confirmación experta si decides quitar alguno.</li>
        <li>🗑️ <strong>Papelera de 1 toque</strong> + buscador rápido para filtrar y restaurar cualquier app al instante (incluyendo módulos protegidos).</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>⚡ 3. Ajustes (73 Controles Reales + Advertencias)</h3>
      <ul>
        <li>Apagado sticky de <strong>Android 17 AdServices / Privacy Sandbox</strong> (12 overrides), <strong>Phantom Processes</strong>, profilers internos (<code>jank_monitor</code>, <code>latency_tracker</code>, <code>lock_profiling</code>, <code>looper/binder stats</code>), telemetría de zona horaria/Autofill y búfer <code>logcat -G 64K</code>.</li>
        <li>Contención sin desinstalar de <code>PowerInsight</code> (#2 wakeups), 7 demonios ocultos de HyperOS y <code>xmsf</code> (opcional), más <strong>19 controles BLE/HFP</strong>, GPS en 2.º plano (30 min), Wi-Fi suspend, selector nativo de Hz (incluye <strong>90 Hz</strong>) y Bluetooth AOT.</li>
        <li>Cada switch indica claramente su estado (<code>Optimizado</code> / <code>Stock</code>) y los ajustes con efectos secundarios muestran una advertencia visible directa.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>❄️ 4. Contención de Apps + Hibernación</h3>
      <ul>
        <li>4 niveles claros: <strong>Libre</strong>, <strong>Dormida</strong>, <strong>Congelada</strong> (<code>appops</code> + <strong>Auto-Inicio Xiaomi <code>10008</code></strong> + <strong>cortafuegos kernel <code>cmd netpolicy</code></strong>) e <strong>Hibernar</strong> (<code>cmd app_hibernation</code>).</li>
        <li>Buscador instantáneo, detección automática de teclado/SMS activos y <strong>escudo editable por app (+270 apps reconocidas)</strong> para proteger o desproteger bancos, mensajería, VPN, juegos y apps clave en 1 toque.</li>
        <li>Limpiador de candados de RAM (<code>locked_apps</code>) y acceso directo a la pantalla nativa de Batería de Xiaomi.</li>
        <li>Botón directo para <strong>desconectar Shizuku</strong> al terminar.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎮 5. Gaming Lab (Sin Game Launcher)</h3>
      <ul>
        <li>Detección automática de <code>ro.gfx.driver.0</code> + inyección única en <strong>Driver gráfico + <code>perf_proc_game_List</code> + <code>turbo_sched_core_app_list</code></strong> (limpiando bloatware preinstalado).</li>
        <li>Selector de <strong>Google ANGLE</strong> (OpenGL → Vulkan), presets nativos <code>Nativo·60</code> / <code>Nativo·90</code> + downscale opcional y compilación AOT <code>speed</code> por juego.</li>
        <li>Toggle opcional <strong>Modo Rendimiento Fijo</strong> solo con cooler e inspector en vivo de <strong>Joyose / FPSGO / MAGT / TurboSched v2</strong>.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>💾 6. Disco (UFS 4.0, ART y Mantenimiento)</h3>
      <ul>
        <li>Limpieza profunda post-actualización: <code>pm art cleanup</code> + <code>fstrim</code> real para almacenamiento UFS.</li>
        <li>Compilador ART selectivo (<code>speed-profile</code> / <code>speed</code>) para acelerar el arranque de tus apps favoritas.</li>
        <li>Verificación de <strong>Extensión de Memoria</strong> (evita desgaste innecesario del UFS) y detección de usuario fantasma <code>999</code>.</li>
        <li>Sección integrada de <strong>Política Cero Mitos</strong>.</li>
      </ul>
    </td>
  </tr>
</table>

---

## 🚀 Guía de instalación rápida

> [!NOTE]
> Todo el proceso tarda menos de **3 minutos** y no requiere PC ni cable USB.

1. **Instala [Shizuku](https://shizuku.rikka.app/download/)** en tu teléfono (desde Play Store o su GitHub oficial).
2. **Inicia Shizuku por Depuración Inalámbrica:**
   - Activa *Opciones de desarrollador* → *Depuración inalámbrica* y sigue los 2 pasos dentro de la app Shizuku hasta que muestre **"Shizuku está en ejecución"**.
   - *(En Xiaomi/POCO activa también **"Depuración USB (Ajustes de seguridad)"** si el sistema lo solicita).*
3. **Descarga e instala HyperSuck:**
   - Ve a la pestaña [**Releases**](https://github.com/megabyte11/HyperSuck/releases/latest) y descarga **`HyperSuck-vX.X.X.apk`** (~3 MB).
4. **Conecta, optimiza y cierra Shizuku:**
   - Abre HyperSuck, toca **Conectar Shizuku**, concede el permiso, revisa los cambios que quieras aplicar y listo. Si lo prefieres, puedes desconectar Shizuku al terminar.

---

## ❓ Preguntas frecuentes

<details>
<summary><strong>¿Necesito Root o desbloquear el Bootloader?</strong></summary>
<br />
No. HyperSuck funciona 100% sin root usando permisos temporales de shell mediante Shizuku. No modifica la partición del sistema ni rompe Play Integrity / apps bancarias.
</details>

<details>
<summary><strong>¿Puedo causar un bootloop o dañar mi teléfono?</strong></summary>
<br />
HyperSuck bloquea por diseño la desinstalación de paquetes críticos de HyperOS (<code>Joyose</code>, <code>PowerKeeper</code>, <code>PowerInsight</code>, <code>SecurityCenter</code>, <code>GuardProvider</code>, <code>FindDevice</code>) y separa claramente los elementos del ecosistema Xiaomi en amarillo. Además, no manipula límites térmicos de seguridad del procesador.
</details>

<details>
<summary><strong>¿Tengo que dejar Shizuku abierto en segundo plano todo el día?</strong></summary>
<br />
No. Los ajustes del sistema, el debloat y la contención de apps persisten sin necesidad de mantener Shizuku corriendo. Puedes desconectarlo en cuanto termines de optimizar.
</details>

<details>
<summary><strong>¿Cómo revierto los cambios si algo no me convence?</strong></summary>
<br />
Antes de aplicar tu primer ajuste, HyperSuck guarda automáticamente tus valores originales en un <strong>Backup JSON</strong>. Desde la pestaña <strong>Inicio</strong> puedes tocar <em>Revertir</em> en cualquier momento, y en <strong>Debloat</strong> tienes una papelera para restaurar apps con 1 toque.
</details>

<details>
<summary><strong>¿Cómo actualizo a una nueva versión sin perder mi respaldo?</strong></summary>
<br />
Todos los lanzamientos oficiales en <a href="https://github.com/megabyte11/HyperSuck/releases">Releases</a> llevan firma permanente: simplemente descarga el nuevo APK e instálalo encima de tu versión actual.
</details>

---

## 🛠️ Compilar desde el código fuente

```bash
git clone https://github.com/megabyte11/HyperSuck.git
cd HyperSuck
gradle :app:assembleRelease
```

---

<div align="center">

<sub>Hecho con Kotlin &amp; Jetpack Compose · Probado en <strong>POCO X7 Pro (12 GB RAM)</strong></sub>

</div>
