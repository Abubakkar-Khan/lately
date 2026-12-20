# Lately

A little space for your big feelings. Lately is a private Android app for noticing how you feel and where your time and energy go. Everything stays on the phone. No account, no network.

Kotlin, Jetpack Compose, Room, WorkManager.

## What's in it

- **Today.** Blossom, your companion flower, wears your mood. One button to check in, and the week at a glance.
- **Check in.** Pick a mood (10 words, a strength of Gentle, Medium or Strong, optional context). A mood alone is a complete check-in. Optionally drag a petal to fill it for each part of life, then add a note.
- **Your areas.** One petal per area. Start from suggestions or add your own, with a name and a drawn icon. Petals never change size; color fills them to show how much time an area got.
- **Journal.** Write with or without a prompt. Entries autosave as drafts while you type.
- **Memories.** A photo and a few words. Photos are picked with the Android photo picker and copied into private app storage.
- **Lately.** Week, month, year or a custom range, with moods, per-area charts, notes, and gentle comparisons with the previous period. Opens from Today or You.
- **You.** Look and Blossom (themes Black, Dusk and Light; petal shape, face, color and extras), reminders (presets or an exact time, optional private notifications), areas, privacy and data (export as JSON, clear any part, start over), accessibility (text size, reduce motion, haptics) and about.

## Design notes

- Flat: solid colors, no shadows, no outlines, no gloss. Depth comes from color blocks and spacing. Pressing a control shrinks it a touch.
- No emoji. Every icon and face is drawn in code (`ui/components/Glyphs.kt`, `FaceDrawing.kt`).
- Area colors are re-toned per theme (`AreaTone` in `ui/theme/Color.kt`).
- All motion values live in `ui/theme/Motion.kt`: slow-out entrances, quicker exits, soft springs. Animations are skipped when the system animation scale is 0 or Reduce motion is on.
- Tabs stay composed after first use, so switching is a fade, scroll positions are kept, and Blossom blooms once per launch.
- Blossom's shapes are built once per size and animated only through draw-time values, so ten petals stay smooth.
- Font: Nunito, bundled in `res/font`.
- Haptics and sound are off by default.

## Layout

```
app/src/main/java/com/lately/app
  data/       Room entities, DAOs, repository, photo store
  domain/     Insights (ranges, buckets, comparisons), moods, prompts, validation, models
  reminder/   WorkManager daily reminder
  ui/
    theme/        palettes, area tones, type, motion, shapes, flower look
    components/   flower, faces, glyphs, buttons, fields, chart, sheets
    onboarding/   welcome, name, areas, look, reminder, privacy
    today/ checkin/ journal/ memories/ lately/ profile/ navigation/
app/schemas/  exported Room schemas (the database is version 3, with a real 2 to 3 migration)
```

## Build

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

JDK 17, Android SDK 35.

## Credits

- Nunito by Vernon Adams, Cyreal and Jacques Le Bailly, SIL Open Font License 1.1 (https://github.com/googlefonts/nunito).
