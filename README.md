# Lately

A little space for your big feelings. Lately is a private Android app for noticing how you feel and where your time and energy go. Everything stays on the phone. No account, no network.

Made by Abubakkar Khan, Areeb Khan and Abdul Wasay.

Kotlin, Jetpack Compose, Room, WorkManager.

## What's in it

Swipe left and right between four pages, or tap the bar: **Today**, **Lately**, **Journal**, **You**. The round "+" starts a check-in or a journal entry.

- **Blossom.** Your companion: a flower with a lion's-mane ring of petals. Its face is a small, simple cat by default, or a plain flower face if you prefer. Each life area is one mane petal, with small tufts between them. Petals never change size; color fills them to show how much time an area got, and they look good at any level.
  - It mirrors your mood: face, ears, brows and cheeks change with the mood you pick.
  - It is alive: ears twitch, whiskers wiggle, it blinks, yawns, looks where you tap, purrs when you hold its face, falls asleep late at night, and a soft mood glow and drifting sparkles surround it.
  - **Spin** turns only the mane, face stays put, and lands on one area with a kind nudge. No points, no rewards.
- **Today.** Blossom, a short warm line from Blossom, your mood, one button to check in, and the week at a glance.
- **Check in.** Pick a mood (10 words, strength Gentle, Medium or Strong, optional context). A mood alone is a complete check-in. Optionally drag a petal to fill it for each part of life, then add a note.
- **Lately.** Week, month, year or a custom range, moods, a month calendar of your days (tap a day to see it), per-area charts, notes, and gentle comparisons with the previous period. Set an optional aim for each area and see how you sit against it.
- **Journal.** Write with or without a prompt; prompts adapt to your mood. Entries autosave as drafts while you type.
- **You.** Look and Blossom (9 themes: Black, Dusk, Ocean, Forest, Berry, Light, Sand, Sky, Mint; 8 accent colors; face Flower or Cat; eye styles; 10 face colors; petal shapes Soft, Leaf, Heart, Mane, Daisy; petal fill Soft curve, Liquid flow or Bands; extras like crown, glasses, bow and sparkles), reminders (presets or an exact time, optional private notifications), your areas, privacy and data (export as JSON, clear check-ins or journal, start over), accessibility (text size, reduce motion, haptics) and about.

## Design notes

- Settings are saved one change at a time and the Look page updates on the tap itself, so quick taps never undo each other.
- Flat: solid colors, no shadows or gloss. Depth comes from color blocks and spacing. Pressing a control shrinks it a touch.
- No emoji. Every icon and face is drawn in code (`ui/components/Glyphs.kt`, `FaceDrawing.kt`).
- Area colors are re-toned per theme (`AreaTone` in `ui/theme/Color.kt`).
- All motion values live in `ui/theme/Motion.kt`. Animations are skipped when the system animation scale is 0 or Reduce motion is on.
- All pages stay composed, so swiping is smooth and each keeps its place. Blossom blooms once per launch.
- Blossom's shapes are built once per size and animated only through draw-time values, so ten petals stay smooth.
- Font: Nunito, bundled in `res/font`. Haptics and sound are off by default.

## Layout

```
app/src/main/java/com/lately/app
  data/       Room entities, DAOs, repository
  domain/     Insights (ranges, calendar, comparisons), moods, prompts, Blossom's lines, validation
  reminder/   WorkManager daily reminder
  ui/
    theme/        palettes, area tones, type, motion, shapes, flower look
    components/   flower, faces, glyphs, buttons, fields, charts, sheets
    onboarding/   welcome, name, areas, look, reminder, privacy
    today/ checkin/ journal/ lately/ profile/ navigation/
app/schemas/  exported Room schemas (database version 5, with real migrations from 2)
```

## Build

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

JDK 17, Android SDK 35.

## Install

1. Build it: `./gradlew assembleDebug` (the first build downloads Gradle 8.9 and the dependencies).
2. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. Copy it to an Android 8.0 (API 26) or newer phone and open it, allowing installs from your file manager if asked.
3. On first launch you pick a name, your areas and a look. There is no sign-in.

## Status

- Builds, lints clean, and the unit tests pass (date ranges, calendar, name rules).
- Not yet tested on a physical device or emulator, so visuals, animation smoothness and the database upgrade path have only been checked by reading the code and the generated Room schema.
- Not built: breathing exercise, app lock, photos (Memories was removed on purpose), cloud sync.
## Credits

- Made by Abubakkar Khan, Areeb Khan and Abdul Wasay.
- Nunito by Vernon Adams, Cyreal and Jacques Le Bailly, SIL Open Font License 1.1 (https://github.com/googlefonts/nunito).
