<div align="center">

<img src="docs/banner.svg" alt="HyperSuck Banner" width="100%" />

<br /><br />

[![Download Latest Version](https://img.shields.io/badge/DOWNLOAD_APK-RELEASES-00C896?style=for-the-badge&logo=android&logoColor=white)](https://github.com/megabyte11/HyperSuck/releases/latest)
[![Requires Shizuku](https://img.shields.io/badge/NO_ROOT-SHIZUKU-3B82F6?style=for-the-badge&logo=shield&logoColor=white)](https://shizuku.rikka.app/)
[![GitHub Release](https://img.shields.io/github/v/release/megabyte11/HyperSuck?include_prereleases&style=for-the-badge&label=VERSION&color=7C4DFF)](https://github.com/megabyte11/HyperSuck/releases)
[![CI Build](https://img.shields.io/github/actions/workflow/status/megabyte11/HyperSuck/build-apk.yml?style=for-the-badge&label=BUILD&logo=githubactions&logoColor=white)](https://github.com/megabyte11/HyperSuck/actions)

<br />

![Tested on POCO X7 Pro 12GB](https://img.shields.io/badge/Tested_on-POCO_X7_Pro_(12_GB_RAM)-10B981?style=flat-square&logo=xiaomi&logoColor=white)
![HyperOS 4](https://img.shields.io/badge/HyperOS-4.0_%7C_Android_17-0EA5E9?style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![APK Size](https://img.shields.io/badge/APK_Release-~3_MB-F59E0B?style=flat-square)

<br />

**Optimize battery, smoothness, privacy, and gaming on HyperOS without Root, without placebos, and without background processes draining your battery.**

[✨ What it does](#-what-does-hypersuck-do) •
[🧩 Modules](#-app-modules) •
[📱 Tested device](#-tested-on-real-hardware) •
[🚀 Installation](#-quick-installation-guide) •
[❓ FAQ](#-frequently-asked-questions)

</div>

---

## ✨ What does HyperSuck do?

HyperOS comes loaded with passive BLE scanning, background telemetry, preinstalled apps that wake up on their own, and hidden features that waste battery and RAM. **HyperSuck** gives you real control over all of that from a clean, transparent dark UI designed for just a few taps:

| Feature | What it means for you |
| :--- | :--- |
| 🔓 **No Root or Bootloader unlock** | Works 100% via **Shizuku** (wireless debugging), keeping your warranty and banking apps intact. |
| 🔋 **0% background usage** | Apply your tweaks on demand and **stop Shizuku immediately afterward**. HyperSuck leaves no hidden services draining battery. |
| 🧪 **Zero placebos** | Includes only tweaks verified directly on HyperOS 4 / Android 17. No made-up or obsolete Android 9 parameters. |
| 🛡️ **Anti-Bootloop & Critical App Shield** | Blocks removal of vital packages (`Joyose`, `PowerKeeper`, `SecurityCenter`, `FindDevice`) and automatically protects your messaging, banking, and alarm apps. |
| ↩️ **100% Reversible (JSON Backup)** | Before your first optimization, it automatically saves a snapshot of your original values so you can revert everything in 1 tap. |
| ℹ️ **Full transparency** | Every quick profile has a **"See what changes"** button and every tweak includes an **`(i)`** button explaining what it does and how it affects your phone. |

---

## 📱 Tested on real hardware

> [!TIP]
> **Primary test device:** **POCO X7 Pro — 12 GB RAM** (`rodin` · MediaTek Dimensity 8400-Ultra · HyperOS 4.0.2.0 / Android 17).
>
> Compatible with other **Xiaomi, Redmi, and POCO** phones running **HyperOS** (Android 10–17). Hardware-specific modules (such as the dedicated MediaTek driver in *Gaming Lab*) are detected automatically based on your device.

---

## 🧩 App modules

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>📊 1. Home &amp; Live Auditor</h3>
      <ul>
        <li>Dynamic hardware readout (SoC, GPU, flash storage), temperature (Battery / CPU), <strong>Predictive Thermal Headroom (30 s)</strong>, physical RAM + ZRAM, and active services.</li>
        <li><strong>Wakeup, Sync &amp; Job Auditor</strong> to instantly spot which apps wake the CPU the most since boot.</li>
        <li><strong>Quick Profiles:</strong> <em>Post-Reboot</em> (includes profilers and <code>logcat -G 64K</code>), <em>Master Battery + Smoothness Plan</em>, and <em>Privacy Only</em>.</li>
        <li>Automatic backup, <strong>1-tap Full Restore</strong> (Settings + Apps to Free), and lightweight update check via GitHub Releases (0% background).</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🧹 2. Smart Debloat (Traffic Light — 140+ packages)</h3>
      <ul>
        <li>🟢 <strong>Green (Safe):</strong> 55+ telemetry, system ad, and bloatware modules with no side effects.</li>
        <li>🟡 <strong>Yellow (Ecosystem):</strong> 70+ optional packages flagged with the exact warning before removing them.</li>
        <li>🔴 <strong>Red (Protected + Expert Unlock):</strong> anti-bootloop lock for critical packages with a red expert confirmation dialog if you still choose to remove one.</li>
        <li>🗑️ <strong>1-tap Trash</strong> + quick search to filter and restore any app instantly (including protected modules).</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>⚡ 3. Tweaks (73 Real Controls + Warnings)</h3>
      <ul>
        <li>Sticky shutdown of <strong>Android 17 AdServices / Privacy Sandbox</strong> (12 overrides), <strong>Phantom Processes</strong>, internal profilers (<code>jank_monitor</code>, <code>latency_tracker</code>, <code>lock_profiling</code>, <code>looper/binder stats</code>), timezone/Autofill telemetry, and the <code>logcat -G 64K</code> buffer.</li>
        <li>Uninstall-free containment of <code>PowerInsight</code> (#2 wakeups), 7 hidden HyperOS daemons, and <code>xmsf</code> (optional), plus <strong>19 BLE/HFP controls</strong>, background GPS (30 min), Wi-Fi suspend, native Hz selector (including <strong>90 Hz</strong>), and Bluetooth AOT.</li>
        <li>Every switch clearly shows its state (<code>Optimized</code> / <code>Stock</code>), and tweaks with side effects display a direct visible warning.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>❄️ 4. App Containment + Hibernation</h3>
      <ul>
        <li>4 clear levels: <strong>Free</strong>, <strong>Asleep</strong>, <strong>Frozen</strong> (<code>appops</code> + <strong>Xiaomi Auto-Start <code>10008</code></strong> + <strong>kernel firewall <code>cmd netpolicy</code></strong>), and <strong>Hibernate</strong> (<code>cmd app_hibernation</code>).</li>
        <li>Instant search, automatic active keyboard/SMS detection, and an <strong>editable per-app shield (270+ recognized apps)</strong> to protect or unprotect banking, messaging, VPN, game, and key apps in 1 tap.</li>
        <li>RAM lock cleaner (<code>locked_apps</code>) and direct shortcut to Xiaomi's native Battery screen.</li>
        <li>Direct button to <strong>disconnect Shizuku</strong> when you're done.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎮 5. Gaming Lab (No Game Launcher)</h3>
      <ul>
        <li>Automatic <code>ro.gfx.driver.0</code> detection + single-step injection into <strong>Graphics driver + <code>perf_proc_game_List</code> + <code>turbo_sched_core_app_list</code></strong> (stripping preinstalled bloatware).</li>
        <li><strong>Google ANGLE</strong> selector (OpenGL → Vulkan), native <code>Native·60</code> / <code>Native·90</code> presets + optional downscale, and per-game AOT <code>speed</code> compilation.</li>
        <li>Optional <strong>Fixed Performance Mode</strong> toggle (cooler only) and live inspector for <strong>Joyose / FPSGO / MAGT / TurboSched v2</strong>.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>💾 6. Storage (UFS 4.0, ART &amp; Maintenance)</h3>
      <ul>
        <li>Deep post-update cleanup: <code>pm art cleanup</code> + real <code>fstrim</code> for UFS storage.</li>
        <li>Selective ART compiler (<code>speed-profile</code> / <code>speed</code>) to speed up launches of your favorite apps.</li>
        <li><strong>Memory Extension</strong> check (avoids unnecessary UFS wear) and ghost user <code>999</code> detection.</li>
        <li>Built-in <strong>Zero Myths Policy</strong> section.</li>
      </ul>
    </td>
  </tr>
</table>

---

## 🚀 Quick installation guide

> [!NOTE]
> The whole process takes under **3 minutes** and requires no PC or USB cable.

1. **Install [Shizuku](https://shizuku.rikka.app/download/)** on your phone (from the Play Store or its official GitHub).
2. **Start Shizuku via Wireless Debugging:**
   - Enable *Developer options* → *Wireless debugging* and follow the 2 steps inside the Shizuku app until it shows **"Shizuku is running"**.
   - *(On Xiaomi/POCO, also enable **"USB debugging (Security settings)"** if the system asks for it).*
3. **Download and install HyperSuck:**
   - Go to the [**Releases**](https://github.com/megabyte11/HyperSuck/releases/latest) tab and download **`HyperSuck-vX.X.X.apk`** (~3 MB).
4. **Connect, optimize, and close Shizuku:**
   - Open HyperSuck, tap **Connect Shizuku**, grant permission, review the changes you want to apply, and you're done. If you prefer, you can disconnect Shizuku right afterward.

---

## ❓ Frequently asked questions

<details>
<summary><strong>Do I need Root or an unlocked Bootloader?</strong></summary>
<br />
No. HyperSuck runs 100% without root using temporary shell permissions through Shizuku. It does not modify the system partition or break Play Integrity / banking apps.
</details>

<details>
<summary><strong>Can I cause a bootloop or damage my phone?</strong></summary>
<br />
By design, HyperSuck blocks uninstalling critical HyperOS packages (<code>Joyose</code>, <code>PowerKeeper</code>, <code>PowerInsight</code>, <code>SecurityCenter</code>, <code>GuardProvider</code>, <code>FindDevice</code>) and clearly separates Xiaomi ecosystem components in yellow. It also never tampers with CPU safety thermal limits.
</details>

<details>
<summary><strong>Do I have to keep Shizuku running in the background all day?</strong></summary>
<br />
No. System tweaks, debloat, and app containment persist without keeping Shizuku running. You can disconnect it as soon as you finish optimizing.
</details>

<details>
<summary><strong>How do I revert changes if I don't like something?</strong></summary>
<br />
Before applying your first tweak, HyperSuck automatically saves your original values to a <strong>JSON Backup</strong>. From the <strong>Home</strong> tab you can tap <em>Revert</em> at any time, and in <strong>Debloat</strong> you have a trash bin to restore apps in 1 tap.
</details>

<details>
<summary><strong>How do I update to a new version without losing my backup?</strong></summary>
<br />
All official releases on <a href="https://github.com/megabyte11/HyperSuck/releases">Releases</a> use a permanent signing key: simply download the new APK and install it over your current version.
</details>

---

## 🛠️ Build from source

```bash
git clone https://github.com/megabyte11/HyperSuck.git
cd HyperSuck
gradle :app:assembleRelease
```

---

<div align="center">

<sub>Built with Kotlin &amp; Jetpack Compose · Tested on <strong>POCO X7 Pro (12 GB RAM)</strong></sub>

</div>
