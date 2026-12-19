# OmniVoice AI — Java 17 Android project

This is a native Android starter project using Java 17, Gradle 8.9 and Android Gradle Plugin 8.7.3.

## Build an APK with GitHub
1. Create a **new, empty GitHub repository**.
2. Upload the contents of this ZIP so that `settings.gradle`, `build.gradle`, `app/` and `.github/` are directly in the repository root.
3. Open **Actions** and run **Build Android APK** (or push to `main`).
4. Open the completed workflow run, find **Artifacts**, and download `OmniVoiceAI-debug-apk`.
5. Extract the artifact ZIP to find `app-debug.apk`.

## API keys
Open the app, tap Settings, and enter your own Gemini or OpenAI API key. This starter app stores keys in the app's private preferences on the device. Do not put keys in GitHub, publish them in source code, or share an APK containing your personal key. For a public production app, route requests through a secure backend rather than embedding provider credentials in a mobile app.

## Notes
- This is a basic text-chat starter, not a finished voice assistant.
- API usage may incur charges and is subject to provider account limits.
- The Gemini model name or provider API may change; update the endpoint/model if required.
