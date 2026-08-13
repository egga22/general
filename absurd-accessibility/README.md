# Absurd Accessibility

An Android accessibility playground for intentionally ridiculous alternative interaction modes.

## Mode 1: Boxes

Boxes turns every tap into recursive precision selection:

1. The screen is divided into an X × Y grid (2 × 2 by default).
2. Tap the cell containing your target.
3. That region is enlarged to fill the screen and divided again.
4. Repeat until the configured precision is reached (1 pixel at maximum intensity).
5. The accessibility service dispatches the final tap to the underlying app.

Swipes are replayed to the underlying app so scrolling remains possible. A permanent **Pause Boxes** pill provides an escape hatch.

### Requirements

- Android 11 / API 30 or newer
- One-time enabling of the **Absurd Accessibility** accessibility service
- No ADB, Shizuku, root, or custom ROM required for Boxes

### Current configuration

- Grid columns: 2–6
- Grid rows: 2–6
- Final precision: 1 / 2 / 4 / 8 / 16 px
- Zoom selected region on/off
- Box labels on/off
- Precision readout on/off

## Build

```bash
gradle :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
