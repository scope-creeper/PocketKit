# PocketKit

A lightweight, native Android utility app built with **Kotlin** and **Jetpack Compose (Material 3)** — 15 everyday tools in one clean offline-first app.

## Included Tools

### Converters & Time
- **Unit Converter** — Length, mass/weight, temperature, volume, area, speed, data storage, and time/duration with full equivalents breakdown.
- **Currency Converter** — 24 major currencies with live ECB exchange rates (`api.frankfurter.app`) and built-in offline fallback rates.
- **Days Between Dates** — Calendar date span (days, weeks, years/months/days, weekdays vs. weekends) plus add/subtract days.
- **Time Converter** — World timezone converter, live Unix epoch timestamp converter, and world clock snapshot.

### Sensors & Hardware
- **Compass** — Smooth animated heading dial with cardinal directions and magnetic field strength (µT) interference detection.
- **Lat / Long GPS** — Live decimal & DMS coordinates, altitude, accuracy, speed, one-tap copy, and Open in Maps.
- **Decibel Meter** — Live microphone dB SPL arc gauge, level history chart, and Min/Avg/Max stats.
- **Bubble Level** — 2D accelerometer spirit level with pitch & roll angles.
- **Flashlight** — Instant torch toggle with SOS Morse beacon.

### Developer, Color & Everyday
- **Color Previewer** — Live swatch, HEX/RGB/HSL/Compose Color values, sliders, random generator, and WCAG contrast check.
- **Hex · Binary · Text** — Live synchronized UTF-8 Text, Hexadecimal, 8-bit Binary, Decimal bytes, and Base64 converter.
- **Tip & Split Calculator** — Bill splitter with presets, slider, and round-up toggle.
- **Password Generator** — `SecureRandom` password generator with entropy strength meter.
- **Percentage & Discount** — Discount savings, `X% of Y`, and percentage change.
- **Text & Word Counter** — Word, character, sentence, paragraph, reading time stats, and case transforms.

## Building

Requires JDK 17+ and Android SDK 35 (`minSdk 26`, `targetSdk 35`).

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is output to `app/build/outputs/apk/debug/app-debug.apk`.
