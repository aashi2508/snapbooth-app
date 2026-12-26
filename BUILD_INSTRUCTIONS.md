
# SNAPBOOTH — Proper Native Mobile App (Android + iOS)

This folder is a clean **Capacitor** mobile app project that wraps your live **SNAPBOOTH** platform (`https://artiststudio.site.je/`) into a real native **Android (`.apk` / `.aab`)** and **iOS** app — zero ads, zero watermark, full camera & photo upload permissions.

## Option A — Build `.apk` in the Cloud (NO Android Studio needed!)
1. Create a free GitHub repository (e.g. `snapbooth-app`).
2. Upload/push everything inside this `snapbooth-app/` folder to the `main` branch.
3. Open your repo → **Actions** tab → wait ~2 minutes for **Build SNAPBOOTH Android APK** to turn green ✅.
4. Click the run → download **`SNAPBOOTH-Android-APK`** → install **`app-debug.apk`** on any Android phone!

## Option B — Build Locally with Android Studio
1. Install **Android Studio** (includes Android SDK).
2. Open terminal inside `c:\Users\kumaw\Downloads\snapbooth-app\`:
   ```bash
   npm install
   npx cap add android
   npx cap sync android
   npx cap open android
   ```
3. In `android/app/src/main/AndroidManifest.xml`, confirm these permissions exist:
   ```xml
   <uses-permission android:name="android.permission.CAMERA" />
   <uses-permission android:name="android.permission.RECORD_AUDIO" />
   <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
   ```
4. In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Option C — iOS App (iPhone / App Store)
Requires a Mac with **Xcode**:
```bash
npm install
npx cap add ios
npx cap sync ios
npx cap open ios
```
Add `NSCameraUsageDescription` and `NSMicrophoneUsageDescription` in `ios/App/App/Info.plist`, then press **Run / Archive**.
