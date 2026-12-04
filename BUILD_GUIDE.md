# BUILD GUIDE — POCKET-MEDIA

## Prerequisites
- **Android Studio:** Android Studio Ladybug (2024.2.1) or Ladybug Feature Drop (2024.2.2+)
- **JDK:** OpenJDK 17 or higher
- **Android SDK:** Compile SDK 37, Min SDK 26, Target SDK 35
- **Gradle:** Gradle 8.11+ / Gradle Wrapper `gradlew`

---

## Building from Command Line

### 1. Synchronize & Compile
```bash
./gradlew compileDebugKotlin
```

### 2. Run Unit Tests
```bash
./gradlew test
```

### 3. Assemble Debug APK
```bash
./gradlew assembleDebug
```
The generated APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

### 4. Assemble Release APK
```bash
./gradlew assembleRelease
```
The generated release APK will be located at:
`app/build/outputs/apk/release/app-release-unsigned.apk`
