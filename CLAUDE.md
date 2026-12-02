# CLAUDE.md — KajKhuji Pure Kotlin Android App

See [PROJECT_RULES.md](PROJECT_RULES.md) for full architecture and security rules.
Modules: `:shared` (Pure Kotlin KMP Core) and `:androidApp` (Jetpack Compose Material 3 Android App).
Verify builds with `./gradlew :shared:jvmTest :androidApp:compileDebugKotlin :androidApp:testDebugUnitTest`.
