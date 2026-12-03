# Files 📁✨

A modern **Android file manager** with a **Liquid Glass UI**, built with Kotlin + Jetpack Compose.

## ✨ Features

- 🧊 **Liquid Glass design** — frosted translucent surfaces, animated liquid gradient background, glass toolbars & cards
- 📂 **Browse internal storage** — folders first, instant search, list/grid layouts
- 👆 **Long-press multi-select** — batch share & delete
- 🗑️ Delete, ✏️ rename, ➕ create folders
- 🔗 **Open & share** any file (FileProvider + system chooser)
- 📊 Live storage usage chip
- 🔒 100% offline & private — no analytics, no tracking

## 🛠 Tech Stack

| Layer | Tech |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Architecture | Single-activity MVVM (StateFlow) |
| Permissions | MANAGE_EXTERNAL_STORAGE (API 30+) / legacy runtime permissions |
| CI | GitHub Actions (JDK 17 + Gradle 8.9) |

## 📦 Build the APK

### GitHub Actions (automatic)
Every push to `main` builds a debug APK:

1. Open the **Actions** tab → **Build APK**
2. Wait for the run to finish
3. Download the **Files-debug-APK** artifact → unzip → `app-debug.apk`

### Manual trigger
**Actions** tab → **Build APK** → **Run workflow**.

### Local build
```bash
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
Requires JDK 17 and Gradle 8.9+ (AGP 8.7.3).

## ⚠️ Note on "All files access"

Android requires explicit user consent for broad file access. On first launch the app asks for **All files access** (API 30+) or storage permissions (older devices). Nothing is uploaded anywhere — everything stays on your phone.
