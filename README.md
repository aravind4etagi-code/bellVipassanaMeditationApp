Bell Vipassana Meditate App - project ready for GitHub Codespaces (browser) build

How to use:
1. Push this repo to GitHub with the name 'bell-vipassana-meditate-app'.
2. Open the repo in GitHub Codespaces (browser).
3. In Codespaces terminal run: ./gradlew assembleDebug
4. Download APK from: app/build/outputs/apk/debug/app-debug.apk
5. Install on your Android device to test.

Notes:
- This project includes a sample short bell sound (bell.wav) in res/raw.
- The devcontainer is provided so Codespaces can install Android SDK. If Codespaces enforces a custom image policy, you can still run the gradle build in the terminal after installing sdkmanager packages manually.
