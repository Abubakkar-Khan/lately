# Lately

A small, private Android app for noticing where your time and energy go. You choose the parts of life that matter to you (work, health, faith, family, anything), score each one during a quick check-in, and watch your flower, Blossom, reflect it. Everything stays on the phone. No account, no network.

Kotlin, Jetpack Compose, Room, WorkManager.

## How it works

- **Your areas.** Start from suggestions (Work, Health, Spirituality, Relationships, Learning, Rest, Family, Fun) or add your own with a name and a drawn icon. Add or remove areas any time in You. Removing an area deletes its history.
- **Check in.** One step per area: drag a big petal to fill it with how much time and energy it got (1 to 5), or tap a number. Then an optional note. Re-checking the same day replaces that day's scores.
- **Blossom.** One petal per area, and petals never change size. Colored liquid fills each petal to show how much, with faint marks at each step. The face gets sleepier or happier with the overall level and never frowns. Tap the face to poke it; tap a petal to open its history.
- **Today.** Blossom, the week as seven blobs, tap a petal for its last 7 days.
- **Lately.** Week, Month (30 days), Year (12 months) or a Custom date range. Observations compare with the previous period of the same length. Per-area mini charts with up or down hints, and your notes from that range.
- **You.** Name, theme (Black, Dusk, Light), daily reminder, areas, clear check-ins, start over.

## Design notes

- No emoji. Every icon is a path drawn in `ui/components/Glyphs.kt`.
- Area colors are re-toned per theme (`AreaTone` in `ui/theme/Color.kt`): softer and more muted on Dusk, brighter on Black, deeper on Light.
- Chunky, poppy surfaces: buttons, chips and badges sit on a darker lip and sink onto it when pressed.
- All motion values live in `ui/theme/Motion.kt`: slow-out entrances, quicker slow-in exits, soft springs for size and position, jelly springs for liquid and presses. Animations are skipped when the system animation scale is 0.
- The flower uses the classic animation principles: squash and stretch (poke, hop), anticipation (dip before the save hop), follow-through (liquid sloshes before settling), overlapping action (petals sway out of phase), arcs (petals unfurl on a rotation), slow in and out, and secondary action (blinks, drifting eyes).
- Font: Nunito, bundled in `res/font`.

## Layout

```
app/src/main/java/com/lately/app
  data/       Room entities, DAOs, repository
  domain/     Insights (ranges, buckets, comparisons), name validation, area presets, models
  reminder/   WorkManager daily reminder
  ui/
    theme/        palettes, area tones, type, motion tokens, shapes
    components/   flower, glyphs, chunky buttons, fields, range chart, segmented pills, area sheet
    onboarding/   welcome, name, choose areas
    today/ lately/ checkin/ profile/ navigation/
```

## Build

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

JDK 17, Android SDK 35. The database is version 2. Upgrading from version 1 wipes local data on purpose.

## Credits

- Nunito by Vernon Adams, Cyreal and Jacques Le Bailly, SIL Open Font License 1.1 (https://github.com/googlefonts/nunito).
