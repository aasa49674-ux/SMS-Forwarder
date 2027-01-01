# SMS Auto Forwarder (Android)

A small native Android project. The user explicitly configures two allowed sender numbers and one destination. When enabled, incoming SMS from either exact sender number is forwarded as a new SMS to the destination. Other senders are ignored. A persistent notification indicates that forwarding is enabled.

## Build

Requirements: Android Studio (or Android SDK + Gradle), JDK 17+, Android SDK Platform 35, and Android Gradle Plugin 8.7.3.

1. Open this folder in Android Studio.
2. Allow Gradle sync and install the requested SDK components.
3. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The debug APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`.

## Use

1. Install the APK and open the app.
2. Enter both allowed sender numbers and the destination, preferably all in international format (for example `+491701234567`).
3. Tap **Save and enable forwarding** and grant both SMS permissions.
4. Keep the persistent notification visible while forwarding is active. Tap **Stop forwarding** to disable it.

## Notes / limitations

- This app handles SMS only, not RCS, WhatsApp, or other messaging apps.
- It uses exact digit-string matching after removing spaces and punctuation. Enter sender numbers consistently in international format; carrier formatting differences may prevent a match.
- Forwarding incurs normal outgoing SMS charges and may expose message contents to the destination. Use only with the informed authorization of the people and accounts involved.
- Android vendors may impose battery/background restrictions. Exempt the app from battery optimization if the device stops its service.
- Android 8+ may restrict boot-time foreground-service startup on some devices. If it does not resume after reboot, open the app and enable it again.
- Google Play restricts SMS permissions; distribution may require a qualifying default-SMS/core-function policy exception. Sideloading does not remove Android runtime permission requirements.
- This project is provided as source and has not been tested on a physical device.
