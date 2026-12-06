# RMD Game Booster v1.0

Android project for TECNO Spark 10 Pro / Android 13, no root. Uses Shizuku to request shell-level execution of Android's built-in Game Mode command.

## Build APK
1. Install Android Studio on a computer.
2. Open this project folder.
3. Allow Gradle sync and install Android SDK 35 if prompted.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).
5. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

You can also push this project to a GitHub repository. The included GitHub Actions workflow builds a debug APK on every push.

## On the phone
1. Install and start Shizuku using its official setup instructions.
2. Install RMD Game Booster.
3. Open RMD, tap CONNECT / REQUEST SHIZUKU and grant access.
4. Select a detected game, then choose Performance or Standard.

## Important limitations
- Android Game Mode availability and supported modes vary by device, firmware, and game.
- The app only lists apps tagged by Android as games (CATEGORY_GAME).
- This does not overclock hardware, change Wi-Fi routing, guarantee lower ping, or guarantee higher FPS.
- Standard mode requests Android's standard game mode; it is not a full reset of every device setting.
