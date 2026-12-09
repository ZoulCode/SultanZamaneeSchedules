# Sultan Zamanee Schedules

Native Android app (Kotlin, Jetpack Compose, Material 3, Room, AlarmManager).

## Build the APK in the cloud (no Android Studio)
1. Create a new GitHub repository and upload every file in this folder (keep the `.github` folder).
2. Open the **Actions** tab -> **Build Android APK** -> **Run workflow** (it also runs on every push).
3. When the run is green, open it and download the **SultanZamaneeSchedules-debug-apk** artifact (a zip containing the .apk).
   A smaller minified **release** APK is attached too when its step succeeds.
4. Unzip, copy the APK to your phone and install it (allow "install unknown apps").

## Logo
`App-Logo.jpg` is stored as `app/src/main/res/drawable/app_logo.jpg` (Android resource names must be lowercase with no hyphens).
It is the launcher icon, the splash screen and the header logo.
