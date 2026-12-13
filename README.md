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
      <h3>📊 1. Inicio y Monitor en Vivo</h3>
      <ul>
        <li>Lectura real de temperatura (Batería / CPU), <strong>Margen Térmico Predictivo (30 s)</strong>, RAM física + ZRAM, servicios activos y latencia UFS.</li>
        <li><strong>Monitor de Sesión en Vivo</strong> con gráfica de tendencia (RAM libre, Batería °C y Servicios) con auto-auditoría ligera cada 8 s solo con la app en pantalla.</li>
        <li><strong>Perfiles Rápidos:</strong> <em>Post-Reinicio</em>, <em>Plan Maestro Batería + Fluidez</em> y <em>Solo Privacidad</em> (siempre con vista previa antes de aplicar y sin tocar toggles opcionales sensibles).</li>
        <li>Respaldo automático y restauración en 1 toque.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🧹 2. Debloat Inteligente (Semáforo)</h3>
      <ul>
        <li>🟢 <strong>Verde (Seguro):</strong> telemetría, publicidad del sistema y bloatware sin efectos secundarios.</li>
        <li>🟡 <strong>Amarillo (Ecosistema):</strong> marcado claramente para eliminar <em>solo si NO usas</em> tablet/PC/reloj Xiaomi, Cast o funciones IA de Galería.</li>
        <li>🔴 <strong>Rojo (Protegido):</strong> candado anti-bootloop para paquetes críticos del sistema.</li>
        <li>🗑️ <strong>Papelera de 1 toque</strong> para restaurar cualquier app y soporte automático para restricciones de Android 17.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>⚡ 3. Ajustes (42 Controles con Advertencias)</h3>
      <ul>
        <li>Apagado sticky de <strong>Android 17 AdServices / Privacy Sandbox / Cobalt</strong> (8 overrides inmunes a Google Phenotype) y <strong>Phantom Processes</strong> real.</li>
        <li>Contención sin desinstalar de los 2 mayores despertadores de CPU (<code>xmsf</code> y <code>PowerInsight</code>) + <strong>18 escaneos BLE</strong>, GPS en 2.º plano (30 min), Wi-Fi suspend y respuesta táctil a 250 ms.</li>
        <li>Cada ajuste con efectos secundarios muestra una <strong>advertencia visible directa</strong> (y toggles como <em>Window Blurs</em>, <em>Circle to Search</em> o <em>Android System Intelligence</em> quedan opcionales fuera del Plan Maestro).</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>❄️ 4. Contención de Apps + Cortafuegos Kernel</h3>
      <ul>
        <li>Congela apps drenadoras con <code>appops</code> + <code>stay_stopped</code> + <code>bucket restricted</code> + <strong>cortafuegos de red en 2.º plano del kernel (<code>cmd netpolicy</code>)</strong>.</li>
        <li>Escudo inteligente que excluye mensajería, bancos, alarmas, VPN, navegadores y utilidades nativas Xiaomi (Grabador de pantalla, Notas, Calculadora, etc.).</li>
        <li>Limpiador de candados de RAM (<code>locked_apps</code>) y acceso directo a la pantalla nativa de Batería de Xiaomi.</li>
        <li>Botón directo para <strong>desconectar Shizuku</strong> al terminar.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎮 5. Gaming Lab (MediaTek &amp; Joyose)</h3>
      <ul>
        <li>Activa el <strong>MediaTek Game Driver</strong> dedicado por juego o para todos tus juegos/emuladores en un toque.</li>
        <li>Selector de <strong>Google ANGLE</strong> (OpenGL → Vulkan) por aplicación.</li>
        <li>Perfiles opcionales de resolución/FPS vía <code>cmd game</code> (mantiene 100% resolución nativa por defecto).</li>
        <li>Inspector en vivo de <strong>Joyose / FPSGO / MAGT / TurboSched</strong>.</li>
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
