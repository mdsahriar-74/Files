# Files — Liquid Glass File Manager for Android

**Files** একটি আধুনিক, মিনিমাল Android ফাইল এক্সপ্লোরার — তৈরি **Kotlin + Jetpack Compose** দিয়ে, আর ইউআই হলো কাস্টম **Liquid Glass** ডিজাইন সিস্টেম।

![Platform](https://img.shields.io/badge/platform-Android-3DDC84)
![Language](https://img.shields.io/badge/language-Kotlin-7F52FF)
![UI](https://img.shields.io/badge/UI-Liquid%20Glass-7CC5FF)

## ✨ Features

- 🫧 **Liquid Glass UI** — translucent glass cards, gradient hairline borders, specular highlights এবং ambient glow background
- 📂 **Folder browsing** — Storage Access Framework (SAF) দিয়ে সেফ ফোল্ডার অ্যাক্সেস, পারমিশন persist হয়
- 🔎 **Instant search** — ফাইল ও ফোল্ডারে real-time search
- 🧮 **Smart sorting** — Name / Date / Size
- 🧭 **Breadcrumb navigation** — ফোল্ডার পাথ দেখা ও এক ট্যাপে উপরের যেকোনো লেভেলে যাওয়া
- 🎨 **File-type icons & tints** — image, audio, video, PDF, archive, code অনুযায়ী আলাদা আইকন ও রঙ
- 🚀 **Open files** — compatible অ্যাপ দিয়ে যেকোনো ফাইল খোলা
- 🌗 **Edge-to-edge dark theme**

## 🛠 Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose (BOM 2024.06.00, Material 3) |
| Storage | Storage Access Framework + DocumentFile |
| Build | Gradle 8.7, AGP 8.5.2, JDK 17 |
| CI/CD | GitHub Actions (APK auto-build + release on tag) |

## 📁 Project Structure

```
app/src/main/java/com/mdsahriar/files/
├── MainActivity.kt
├── data/
│   └── FilesRepository.kt        # File listing + sorting (SAF)
├── ui/
│   ├── components/FileIcons.kt   # Icon/tint mapping by file type
│   ├── glass/GlassComponents.kt  # Liquid Glass design system
│   ├── screens/FilesApp.kt       # Main browser screen
│   └── theme/                    # Color, Typography, Theme
└── util/Format.kt                # Size/date formatting
```

## 🤖 Building the APK (GitHub Actions)

প্রতিটি `main` / `liquid-glass-app` ব্রাঞ্চে push-এ workflow স্বয়ংক্রিয়ভাবে debug APK বানায়:

1. রিপোর **Actions** ট্যাবে যান
2. সর্বশেষ **Build APK** run খুলুন
3. নিচের **Artifacts** সেকশন থেকে `Files-debug-APK` ডাউনলোড করুন

`v*` ট্যাগ push করলে (যেমন `v1.0.0`) APK automatic **GitHub Release** এ প্রকাশিত হবে।

### Local build

```bash
gradle assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

## 📱 Usage

1. অ্যাপ খুলুন → **Open folder picker** চাপুন
2. Android সিস্টেম পিকার থেকে যেকোনো ফোল্ডার সিলেক্ট করুন (যেমন Download, Pictures)
3. ফাইল ও ফোল্ডার ব্রাউজ করুন, সার্চ করুন, সর্ট করুন — সবই Liquid Glass ইউআই-তে

## 📄 License

MIT © [mdsahriar-74](https://github.com/mdsahriar-74)
