# OpenNOW Android — keyboard controls build

This repository contains the Android OpenNOW client for GeForce NOW, based on the
MIT-licensed [OpenCloudGaming/OpenNOW `android-native` branch](https://github.com/OpenCloudGaming/OpenNOW/tree/android-native).
The app's built-in keyboard/mouse touch overlay is enabled by default for new
installations. Existing saved layouts and input choices remain unchanged.

The stream editor lets you add keyboard or mouse buttons, choose the action for
each button, drag it to position, and customize its label, icon, shape, size,
and opacity. Buttons send input through OpenNOW's streaming client; they are not
a separate overlay app.

## Install

Download the APK from this repository's latest GitHub prerelease and install it
on the phone. The build includes the 32-bit ARM (`armeabi-v7a`) ABI needed by
the Redmi A2+.

Because Android only allows an app update when the signing certificate matches,
installing this community build over the Play Store/OpenNOW-signed app will not
work. Uninstall the existing OpenNOW app first, then install this APK. Uninstalling
removes that app's locally saved settings.

## Build

Open `android/` in Android Studio, or run:

```sh
cd android
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The GitHub Actions workflow runs the tests, builds the APK, and attaches it to
prereleases created from `v*` tags.

## License

OpenNOW source is provided under the MIT license. See [LICENSE](LICENSE).
