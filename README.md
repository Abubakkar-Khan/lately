# Lately

A small, private Android app for noticing where your time and energy go. You choose the parts of life that matter to you (work, health, faith, family, anything), score each one during a quick check-in, and watch a flower reflect it. Everything stays on the phone. No account, no network.

Kotlin, Jetpack Compose, Room, WorkManager.

## How it works

- **Your areas.** Start from suggestions (Work, Health, Spirituality, Relationships, Learning, Rest, Family, Fun) or add your own with a name and a drawn icon. Add or remove areas any time in You. Removing an area deletes its history.
- **Check in.** One step per area: score 1 to 5 for how much time and energy it got lately. Then an optional note. Re-checking the same day replaces that day's scores.
- **The flower.** One petal per area. Petals never change size. Nested contour lines (one per point of score) and a deeper fill show how much, and unscored petals are dashed. The face in the middle is drawn in code and never frowns.
- **Today.** Flower, week pulse, tap a petal for its last 7 days.
- **Lately.** Seven-day flower, two gentle observations, per-area mini charts, and your notes.
- **You.** Name, theme (Black, Dusk, Light), daily reminder, areas, clear check-ins, start over.

## Design notes

- No emoji. Every icon is a path drawn in `ui/components/Glyphs.kt`.
- Organic shapes: asymmetric corner radii for cards and buttons, living blobs from `ui/theme/Shapes.kt`.
- All motion values live in `ui/theme/Motion.kt`. Animations are skipped when the system animation scale is 0.
- Press feedback (`bouncy`), staggered reveals (`reveal`), flower bloom, idle sway and blink, sparkle burst on save.
- System fonts only.

## Layout

```
app/src/main/java/com/lately/app
  data/       Room entities, DAOs, repository
  domain/     Insights, name validation, area presets, models
  reminder/   WorkManager daily reminder
  ui/
    theme/        palettes, type, motion tokens, shapes
    components/   flower, glyphs, buttons, fields, charts, area sheet
    onboarding/   welcome, name, choose areas
    today/ lately/ checkin/ profile/ navigation/
```

## Build

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

JDK 17, Android SDK 35. The database is version 2. Upgrading from version 1 wipes local data on purpose.
