# Files — Liquid Glass Android File Manager

A modern Android file manager built with Kotlin + Jetpack Compose, featuring a
Liquid Glass UI: frosted translucent panels, drifting blurred color orbs,
specular highlights and smooth press animations.

## Features

- Liquid Glass design system (glass cards, animated ambient background)
- Browse internal storage, navigate folders, go up one level
- Instant search within the current folder
- Sort by name, size, or last modified
- File-type colored icons (image / video / audio / document / archive)
- Deep indigo night theme optimized for dark UI

## Tech stack

- Language: Kotlin 2.0
- UI: Jetpack Compose + Material 3
- Architecture: MVVM (ViewModel + StateFlow)
- Min SDK 26 (Android 8.0), Target SDK 34 (Android 14)

## Build the APK locally

Run `gradle assembleDebug` and find the APK at app/build/outputs/apk/debug/.

## Build via GitHub Actions (CI)

The ready-to-use workflow file is kept in this repo as
`build-apk-workflow.yml` (GitHub blocks this API path without an extra token
scope). To enable CI:

1. On GitHub, open Add file, Create new file, and name it `.github/workflows/build-apk.yml`
2. Copy the contents of `build-apk-workflow.yml` into it
3. Commit. Every push to main then builds debug and release APKs automatically.
4. Download APKs from the Actions run artifacts.

## Project structure

- app/src/main/java/com/sahriar/files/MainActivity.kt - single-activity Compose host
- app/src/main/java/com/sahriar/files/data/FileRepository.kt - file system access and sorting
- app/src/main/java/com/sahriar/files/domain/FileItem.kt - model and formatting helpers
- app/src/main/java/com/sahriar/files/ui/FilesViewModel.kt - browser state (MVVM)
- app/src/main/java/com/sahriar/files/ui/FilesBrowserScreen.kt - main screen UI
- app/src/main/java/com/sahriar/files/ui/theme/ - Liquid Glass palette, theme, typography
- app/src/main/java/com/sahriar/files/ui/components/ - GlassCard, background, file rows

## License

MIT
