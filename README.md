# Pixel Calculator

A retro pixel-grid calculator for Android, inspired by classic LCD handhelds and built to match the look of the [SmarterPhone](https://www.smarterphone.co/) launcher: a two-tone LCD screen, square pixels and big, simple keys.

<p align="center">
  <img src="screenshot/Screenshot_20261216_111824.png" alt="Pixel Calculator, light mode" width="240">
</p>

## About

[SmarterPhone](https://www.smarterphone.co/) is a free, retro minimalist launcher that turns any Android phone into a calm, "dumb phone" style home screen, without taking any of your apps away. Pixel Calculator is made in the same spirit: no clutter, no ads, just a calculator that looks like it belongs on a late-90s handheld.

It works as a standalone app on any Android phone, and sits naturally next to SmarterPhone's pixel icons, LCD tints and light/dark themes.

> This is a community project. It is not an official SmarterPhone product unless stated otherwise by its authors.

## Features

- **Custom 5×7 pixel-grid font**: every digit, symbol and label is drawn on a crisp, non-anti-aliased pixel grid (`PixelFont` and `PixelTextView`).
- **Basic and Scientific modes**: toggle between `MODE: BASIC` and `MODE: SCI` (`SIN`, `COS`, `TAN`, `SQRT`, `LN`, `LOG`, `X^2`, `X^Y`), with `DEG` / `RAD` support.
- **Themes and Follow the Sun**: choose `LIGHT`, `DARK` or `SUN`, which switches to Light during the day and Dark at night.
- **10-stage green tint and contrast**: fine-tune the olive-green LCD tint and the LCD ink contrast (`1/10` to `10/10`) with the `-` / `+` buttons or the 10-stage bar.
- **History and backspace**: browse past calculations in `HISTORY` (tap an entry to reuse its result) and delete single digits with `←`.
- **Persistent settings**: theme, tint, contrast, angle unit and mode are saved automatically.

## Screenshots

|                                       Light                                        |                                       Dark                                        |                                       Scientific                                        |                                     Settings                                     |
| :--------------------------------------------------------------------------------: | :-------------------------------------------------------------------------------: | :-------------------------------------------------------------------------------------: | :------------------------------------------------------------------------------: |
| <img src="screenshot/Screenshot_20261216_111824.png" alt="Light mode" width="180"> | <img src="screenshot/Screenshot_20261216_111922.png" alt="Dark mode" width="180"> | <img src="screenshot/Screenshot_20261216_112013.png" alt="Scientific mode" width="180"> | <img src="screenshot/Screenshot_20261216_112000.png" alt="Settings" width="180"> |

## Using it with SmarterPhone

1. Install [SmarterPhone](https://play.google.com/store/apps/details?id=co.smarterphone.launcher) from Google Play and set it as your home app.
2. Build and install Pixel Calculator (see below).
3. Add Pixel Calculator to your **essentials** so it opens in one tap, or leave it in the app list behind SmarterPhone's short pause.

Tip: set Pixel Calculator to `LIGHT`, `DARK` or `SUN` to match your launcher theme, and adjust the tint and contrast to match your LCD screen.

## Building

Requirements: [Android Studio](https://developer.android.com/studio) and a device or emulator running Android 8 or newer.

1. Clone the repo:

   ```bash
   git clone https://github.com/Babayoboy/Pixel-Calculator.git
   ```

2. Open the project in Android Studio.
3. Sync Gradle and run the `app` configuration, or build from the terminal:

   ```bash
   ./gradlew :app:assembleDebug
   ```

## Contributing

Issues and pull requests are welcome. Ideas that fit the project: more LCD tints, extra scientific functions, haptic feedback on keys, and widget support.

## Credits

- Look and feel inspired by classic LCD calculators and by the [SmarterPhone](https://www.smarterphone.co/) launcher.

## License

Released under the [MIT License](LICENSE).