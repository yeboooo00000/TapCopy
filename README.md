# TapCopy Android starter — SUNMI L2s Pro

Native Kotlin starter project for testing text extraction on a SUNMI L2s Pro.

## Included
- Native Android app named TapCopy.
- Accessibility service that reads text exposed by the foreground app accessibility tree.
- Prototype trigger: quick Volume Down double-press.
- Selectable text panel with Copy All and Close.
- No persistent floating button and no network code.

## Important limitations
- This is not the requested invisible double-tap-anywhere implementation. A regular third-party Android app cannot globally observe arbitrary touches in other apps while passing all touches through unchanged. Accessibility touch-exploration gestures alter normal touch interaction, so they are not enabled.
- The Volume Down double-press is a temporary test trigger. SUNMI firmware or key handling may prevent it from working; it is not a verified hardware shortcut.
- Accessibility extraction only works for content exposed by the app. Image-only text, protected screens, and apps that hide accessibility content require an OCR implementation.
- Accessibility access is powerful. The service processes visible text locally; this starter sends no data over the network.

## Build locally
1. Open the repository in Android Studio.
2. Use JDK 17 and install Android SDK Platform 35.
3. Run Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install app/build/outputs/apk/debug/app-debug.apk on the SUNMI device.
5. Open TapCopy and enable its accessibility service in Android Settings.
6. Test the Volume Down double-press in a text-heavy app.

## GitHub Actions
The workflow in .github/workflows/android.yml builds a debug APK and uploads it as a downloadable workflow artifact.

## Next milestones
1. Verify SUNMI firmware key mappings and find a safe activation method.
2. Add OCR using MediaProjection with explicit user consent and on-device ML Kit text recognition.
3. Add precise word, line, and paragraph selection.
4. Test on the exact device firmware and produce a signed release APK.
