# Pixel Calculator

A retro digital / pixel-grid calculator for Android inspired by classic LCD handheld calculators.

## Features

- **Custom 5×7 Pixel-Grid Font**: Every digit, symbol, and label is rendered on a crisp, non-anti-aliased pixel grid (`PixelFont` & `PixelTextView`).
- **Basic & Scientific Modes**: Toggle between `MODE: BASIC` and `MODE: SCI` (`SIN`, `COS`, `TAN`, `SQRT`, `LN`, `LOG`, `X^2`, `X^Y`) with `DEG` / `RAD` support.
- **Themes & Follow the Sun**: Switch between `LIGHT`, `DARK`, and `SUN` (automatically switches to Light during the day and Dark at night).
- **10-Stage Green Tint & Contrast**: Fine-tune the olive-green LCD tint (`1/10` to `10/10`) and LCD ink contrast (`1/10` to `10/10`) using `-` / `+` buttons or the 10-stage bar.
- **History & Backspace**: View past calculations in `HISTORY` (tap any entry to reuse its result) and delete single digits with `←`.
- **Persistent Settings**: Theme, tint, contrast, angle unit, and mode are saved automatically.

## Screenshots

| Light Mode | Dark Mode | Scientific Mode | Settings |
| :---: | :---: | :---: | :---: |
| ![Light Mode](img.png)) | ![Dark Mode](screenshots/dark.png) | ![Scientific Mode](screenshots/scientific.png) | ![Settings](screenshots/settings.png) |

## Building

1. Open the project in **Android Studio**.
2. Sync Gradle and run the `app` configuration, or build from the terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```
