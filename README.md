# WA Recorder Prototype for HONOR X9b 5G, MagicOS 9

This is a **manual-start microphone recorder** plus a **best-effort WhatsApp call notification detector**, not a fully automatic recorder or a guaranteed internal two-way call recorder. The user reported that speakerphone + stock screen recording captured both voices, but this does not guarantee microphone recordings will behave the same way.

## Build
1. Open this folder as a project in Android Studio, with Android SDK 35 and JDK 17 configured.
2. Let Android Studio sync Gradle. The build requires internet access for dependencies.
3. Build > Build APK(s). Then install the debug APK from `app/build/outputs/apk/debug/app-debug.apk`.
4. Launch app. Tap permissions and approve microphone and notification permissions. Enable notification access for detection.
5. Place a consented WhatsApp test call on speakerphone. Tap Start recording in app; tap Stop and save after call.
6. Files are at Android/data/com.example.waautorecorder/files/Recordings. Device file-manager access may be restricted.

## Limitations
- Android blocks creating microphone foreground services from many background states. Therefore calls are **not automatically recorded** in this prototype. Detection only raises a notification to open the UI.
- The notification detector uses English-language clues. It may miss calls, catch missed-call notifications or display duplicates. Incoming vs outgoing is not classified.
- Android cannot promise capture of WhatsApp internal call audio through the public AudioPlaybackCapture API. Speakerphone microphone recording may pick up both voices; test on device.
- Record only with everyone's consent; the persistent visible notification offers Stop.
- No root, no upload, no tracking, no hidden recording.
- This source has not been compiled or tested on the actual HONOR X9b device.

## Build APK on GitHub (no Android Studio necessary)
1. Create an empty GitHub repository and upload the CONTENTS of this project folder to the repository root, including `.github/workflows/build-apk.yml`.
2. Go to the repository's Actions tab, choose "Build installable APK" and select Run workflow, or push changes to main.
3. Open the completed workflow run and download the `WA-Recorder-debug-APK` artifact. Unzip it to obtain `app-debug.apk`.
4. Install the APK on your phone after reviewing Android's install confirmation.

This build generates a debug-signed test APK, **not a production release**. No keystore secret is needed. If GitHub Actions reports a compilation error, review the log; the source was not verified by an Android build in this environment.
