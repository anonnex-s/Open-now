# Open Now Controls — Android UI prototype

An Android touch-control editor prototype for a 32-bit Redmi A2+ class device.
The screen previews draggable controls, label/key customization, sizing,
opacity, and an FPS demo badge.

## Important limitations

- This is a UI prototype. It does not overlay GeForce NOW or send inputs to
  another app. Android does not let a regular app inject arbitrary game
  touch/keyboard input into another app without an appropriate supported
  input/accessibility mechanism.
- The FPS label is sample UI only; it does not read GeForce NOW's actual stream
  frame rate.
- The preview background is illustrative and does not copy GeForce NOW assets
  or screens.

## Build

Open this directory in Android Studio and run the `app` configuration. The
project uses Java, has no external runtime dependencies, and supports Android
6.0+ (API 23+). An Android SDK is required to build/install the APK.
