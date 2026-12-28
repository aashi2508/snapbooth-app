# Google AdMob Integration Guide — SNAPBOOTH 2.0 Android App

`assets/js/entitlements.js` is already configured with **Google Official Test Ad IDs** and `monetizationEnabled: false` so your initial Play Store review passes cleanly.

## Official Test IDs (Currently Configured)
- **App ID:** `ca-app-pub-3940256099942544~3347511713`
- **Banner Ad Unit:** `ca-app-pub-3940256099942544/6300978111`
- **Rewarded Video Ad Unit:** `ca-app-pub-3940256099942544/5224354917`

## How to Enable Live Ads Later
1. Create a **Google AdMob** account and add app `je.site.artiststudio.snapbooth`.
2. Create 1 **Banner** unit (for `explore.php` & `creations.php` only — **never** inside camera/editor) and 1 **Rewarded** unit (for optional seasonal packs).
3. Install plugin in `snapbooth-app`:
   ```bash
   npm install @capacitor-community/admob
   npx cap sync android
   ```
4. Add your real App ID inside `android/app/src/main/AndroidManifest.xml` under `<application>`:
   ```xml
   <meta-data
       android:name="com.google.android.gms.ads.APPLICATION_ID"
       android:value="ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY"/>
   ```
5. Replace the test IDs in `assets/js/entitlements.js` and flip `monetizationEnabled: true` & `ads.enabled: true`.
6. Update your **Google Play Data Safety** form to declare **AdMob / Advertising ID** before publishing the update.
