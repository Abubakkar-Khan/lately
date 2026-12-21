# Lately

> A little space for your big feelings.

Lately is a private Android app for noticing how you feel and where your time and energy go. You check in with a mood, give each part of your life a fill level, write a little, and watch **Blossom**, a small cat-faced flower with a lion's-mane ring of petals, react. Everything stays on the phone. There is no account, no network and no tracking.

Made by **Abubakkar Khan**, **Areeb Khan** and **Abdul Wasay**.

Built with Kotlin, Jetpack Compose and Room. Reminders use AlarmManager.

## Table of contents

1. [Features at a glance](#1-features-at-a-glance)
2. [Install and run](#2-install-and-run)
3. [How the app is built](#3-how-the-app-is-built)
4. [Navigation and screens](#4-navigation-and-screens)
5. [Data model and storage](#5-data-model-and-storage)
6. [Blossom, the companion](#6-blossom-the-companion)
7. [The check-in](#7-the-check-in)
8. [Lately: insights, mood calendar and keepsakes](#8-lately-insights-mood-calendar-and-keepsakes)
9. [Journal](#9-journal)
10. [Settings and customization](#10-settings-and-customization)
11. [Reminders](#11-reminders)
12. [Privacy and your data](#12-privacy-and-your-data)
13. [Design system and motion](#13-design-system-and-motion)
14. [Accessibility](#14-accessibility)
15. [Project layout](#15-project-layout)
16. [Build, test and diagrams](#16-build-test-and-diagrams)
17. [Status and known limits](#17-status-and-known-limits)
18. [Credits](#18-credits)
19. [What's new in 2.0](#whats-new-in-20)
20. [Dew, quests, the shop and play](#dew-quests-the-shop-and-play)

---

## 1. Features at a glance

| Area | What it does |
|---|---|
| **Today** | A calm sky scene (it can be switched off), Blossom with a warm line, one button to check in, your Dew balance, your level and three daily quests, four little daily activities, three mini-games, and your week at a glance. |
| **Check in** | Pick one of 10 moods with a strength (Gentle, Medium, Strong) and optional context. A mood alone is a complete check-in. Optionally drag a petal per life area to fill it (1 to 5), then add a note. |
| **Lately** | Week, Month, Year or Custom ranges, mood summary, per-area charts with gentle comparisons, your own aims per area, notes, a mood-calendar teaser and **keepsakes**. |
| **Mood calendar** | Every day as a little face. Month view with a day sheet, and a Year view with 12 mini months. |
| **Journal** | Write with or without a prompt (prompts adapt to your mood). Drafts autosave as you type. |
| **You** | Look and Blossom (21 themes plus Auto and your own, a color wheel, petal colors, shapes, fills, hats, two characters, five button styles, five fonts), the Blossom shop, check-in questions, reminders, your areas, privacy and data (export, backup, restore), accessibility and about. |
| **Blossom** | Mirrors your mood. It blinks, yawns, twitches its ears, looks where you tap, purrs when held, sleeps late at night, stretches when you pull the page down, gets dizzy if you shake the phone. |

Swipe left and right between **Today, Lately, Journal and You**, or tap the bar. The round **+** starts a check-in or a journal entry.

## 2. Install and run

1. Build: `./gradlew assembleDebug` (the first build downloads Gradle 8.9 and the dependencies).
2. The APK is `app/build/outputs/apk/debug/app-debug.apk`. Copy it to an Android 8.0 (API 26) or newer phone and open it.
3. On first launch you pick a name, your areas, a look, a reminder (optional) and read a short privacy note. There is no sign-in.

Requirements: JDK 17, Android SDK 35.

## 3. How the app is built

The app has four layers. UI never talks to the database directly; it goes through a ViewModel and the repository. Pure rules (ranges, calendar, moods, milestones) live in a domain layer with no Android dependencies, so they are unit-tested.

![Architecture](docs/diagrams/architecture.png)

| Layer | Package | Responsibility |
|---|---|---|
| UI | `ui/*` | Compose screens, the flower, themes, motion |
| ViewModels | `ui/*/…ViewModel.kt` | Turn flows from the repository into screen state; hold no Android views |
| Domain | `domain/` | `Insights`, `Mood`, `BlossomSays`, `Milestones`, `NameValidator`, area presets |
| Data | `data/`, `reminder/` | Room entities and DAOs, `LatelyRepository`, alarm-based reminders |

State flows one way: Room emits `Flow`s, the repository exposes them, ViewModels combine them with `stateIn(WhileSubscribed)`, screens `collectAsState`. Writes are `suspend` functions on the repository.

## 4. Navigation and screens

![Navigation](docs/diagrams/navigation.png)

* **Pager.** Today, Lately, Journal and You are pages of one `HorizontalPager`. All four stay composed after launch (the neighbours first, the rest a moment later), so swiping is smooth, scroll positions are kept and Blossom blooms only once per launch. The tab bar's highlight follows your finger, because it reads the pager's offset while placing, not during composition.
* **Pages over the tabs.** Check-in, Mood calendar, Journal edit and Journal view open full-screen over the tabs. They are kept as a small stack of strings (`Route.encode/decode`), saved across rotation. Each entry has a `#n` suffix so a second copy of the same page gets its own ViewModel.
* **Back.** Overlays handle Back themselves. On a tab, Back returns to Today first. Hidden pages never answer Back (`LocalTabActive`).
* **Session.** `Session.Loading / SignedOut / Ready(user)` decides between a blank frame, onboarding and the app. The last theme is cached in SharedPreferences so light themes do not flash dark at launch.

## 5. Data model and storage

![Data model](docs/diagrams/data-model.png)

| Table | Notes |
|---|---|
| `users` | One row: the local profile and **every** setting (theme, accent, text scale, reduce motion, haptics, private notifications, reminder, face kind and style, petal shape and fill, accessory, face color). |
| `life_areas` | Name, drawn icon key, color, order and an optional `goal` (0 means no aim). |
| `daily_checkins` | One per day (unique date): note, optional mood, strength 1 to 3, context keys. Saving again the same day replaces it. |
| `area_checkins` | The 1 to 5 score of an area on a day. Deleting an area or a check-in cascades. |
| `journal_entries` | Body, optional prompt and mood, `isDraft`. |

Photos and Memories were removed. The upgrade deletes the old table and any leftover photo folder.

![Migrations](docs/diagrams/migrations.png)

The database is version 5. Every step only adds columns or drops a table, so existing data is kept. Room exports its schema to `app/schemas/`, and each hand-written migration was compared with the generated `CREATE TABLE`. If Room ever rejects the file, the database is recreated instead of crashing.

## 6. Blossom, the companion

Blossom is drawn entirely in code (`ui/components/LatelyFlower.kt`, `FaceDrawing.kt`).

**Structure.** One large mane petal per life area, small decorative tufts between them, and a face in the middle. A petal never changes size; how much time an area got fills it from the bottom. The empty part is a tinted vessel with an outline, so a half-full petal still looks finished.

**Customization** (all free, all optional):

| Option | Choices |
|---|---|
| Face | Flower (plain smile) or Cat (small round ears, tiny nose, "w" mouth) |
| Eyes | Classic, Sparkle, Dots, Chill |
| Face color | 10 colors |
| Petal shape | Soft, Leaf, Heart, Mane, Daisy |
| Petal fill | Soft curve, Liquid flow, Bands |
| Extras | None, Sprout, Bow, Crown, Glasses, Shades, Sparkles |

**Emotions.** Every mood is a `FaceExpression` of seven numbers (eye openness, mouth curve, grin, cheeks, brows, happy eyes, ears). Moving between moods blends the numbers with a soft spring, so the face morphs rather than jumps.

| Mood | Eyes | Mouth | Ears |
|---|---|---|---|
| Happy | open, bright | wide smile | perked |
| Calm | soft lids | gentle smile | relaxed |
| Excited | wide, upturned | big grin | alert |
| Sad | open, brows up | small downturn | drooped |
| Tired | nearly closed | flat | flat back |
| Anxious | wide, brows up | slight downturn | alert |
| Frustrated | narrowed, brows down | downturn | pinned |
| Focused | steady | flat | alert |
| Grateful | happy arcs | smile | relaxed |
| Not sure | open | flat | neutral |

With no mood picked, the face comes from the average fill level and never frowns.

**Liveliness.** Ears twitch, it blinks, yawns every so often, looks toward where you tap, purrs while you hold its face (with a soft haptic if haptics are on), sleeps with drifting "z" late at night, and bobs with the breath. Dots drift around it. Pulling the Today page past the top stretches it, shaking the phone makes it dizzy (spiral eyes), and saving a check-in makes it hop.

**Pet Blossom.** Hold its face for about two seconds and it purrs; once a day that also earns a little Dew.

**Performance.** The petal shapes are built once per size (`drawWithCache`). Everything that moves is read at draw time from animated values, so per-frame work is only transforms and a few paths, with no recomposition.

![How Blossom is drawn](docs/diagrams/blossom-frame.png)

## 7. The check-in

![Check-in sequence](docs/diagrams/checkin-sequence.png)

1. **Mood** (optional). Ten drawn faces. Holding one pops it like a sticker. Picking one reveals strength and context chips. Blossom's face changes as you tap. **Save now** finishes right here.
2. **Areas** (optional). One page per area with one big petal: drag it to fill it, or tap 1 to 5. The petal glides to the nearest step.
3. **Note** (optional, 500 characters).
4. **Saved.** Confetti in your petal colors, a milestone line when it applies, and Blossom hops on Today. The hundredth check-in is a small surprise: Blossom puts on a crown.

A check-in is one transaction (`replaceCheckIn`): the old day, if any, is deleted and the new one inserted together.

## 8. Lately: insights, mood calendar and keepsakes

**Ranges.** `Insights.range` gives Week (7 days), Month (30 days), Year (12 months) or a custom range from a date picker. Charts group the range into **buckets**: days up to a month, weeks up to about four months, then months. `Insights.buckets` always tiles the range with no gaps (covered by unit tests).

**Comparisons.** The same number of days directly before the range is loaded too. Insights are descriptive: the area with the biggest share, the quietest one, and the biggest change ("On the rise", "Shifting"). Nothing is scored or diagnosed.

**Aims.** Tap a petal or an area to open its sheet, which shows the chart, a plain summary and an optional aim (1 to 5). The aim appears as a dashed line, with a note such as "Right around your aim of 3".

**Mood calendar.** A dedicated page opened from Lately:

* **Month:** a grid where each checked-in day is a little face in the mood's color (or a tinted day for a check-in without a mood), today ringed, and a "mostly calm this month" summary. Tap a day for its sheet: mood, strength, context, area scores and note.
* **Year:** twelve mini months of colored dots. Tap one to open that month.

**Keepsakes.** Warm notes for showing up, worked out from totals only (nothing extra is stored): first check-in, a week, a month, a hundred, first words, ten pages, five moods, all ten moods. They are collected, never ranked, and there are no streaks.

**Blossom says.** `BlossomSays` picks one line for Today from the mood, the time of day and the week's balance, for example "That sounds heavy. I'm right here, no need to fix it."

## 9. Journal

* A list of entries and drafts, newest first.
* A composer that **autosaves 700 ms after you stop typing**. A new entry stays a draft until Save; leaving with text keeps the draft, leaving empty removes it.
* **Prompts** are shown as cards. If you tag a mood, prompts written for that mood come first (`promptsFor(mood)`).
* A detail page with Edit and Delete (confirmed).

## 10. Settings and customization

All profile settings live on the `users` row and are saved by one function. Small cosmetic settings (sky, styles, fonts, custom colors, reminders, unlocks, questions) live in `AppPrefs`, a SharedPreferences store that Compose can observe, so adding one never needs a database migration.

![Settings save](docs/diagrams/settings-save.png)

> Earlier, each tap in Look and Blossom fired several writes at once, and each read the old row before writing, so changes could overwrite each other. Now a whole look is one write, and `updateUser` runs behind a `Mutex`.

| Page | Contents |
|---|---|
| Look and Blossom | Live preview, character (Cat, Flower, Mochi), eyes, face color (including any color), petal shape, fill and colors (including one-color shades), hats, **21 themes** plus Auto and your own, accent colors (including any color), button style (Flat, Chunky, Outline, Soft depth, Liquid glass), font, and a switch for the sky |
| Blossom shop | Dew balance, every locked item with its price, buy dialog, "Show levels and Dew" and "Unlock everything" switches |
| Check-in questions | Turn Blossom's questions on or off and add your own |
| Reminders | Many reminders (daily or every N hours, on chosen days), voices, sounds, snooze, quiet hours, skip if already checked in, private notifications |
| Your areas | Add (name, icon, color from the wheel), change an area's color, or remove; up to 10 |
| Privacy and data | Export as JSON, back up everything, restore from a backup, clear check-ins, clear journal, start over |
| Accessibility | Text size, motion (Calm, Normal, Extra poppy), reduce motion, haptics |
| About | Version, who made it, a short "not a medical tool" note |

**Colors are never duplicated.** Areas, custom themes, accents and mood colors are checked against each other with a color-distance rule (`ColorRules`). A color that is too close to another is blocked, and the dialog says why. Custom themes must also have readable text and a visible accent, and petals are nudged lighter or darker so they never sink into the background.

## 11. Reminders

Reminders are alarms, not background jobs. Each enabled reminder gets one `AlarmManager` alarm for its next time, and every time one fires the next is set. A reminder can be daily at a time, or every N hours between two times, on the days you choose. Exact alarms are used when the phone allows them, otherwise the system may deliver a few minutes late (the page offers a shortcut to allow exact times). Alarms are set again after a reboot, a time change or an update.

A notification has "Check in" and "Snooze" buttons. Four voices (Cheerful, Calm, Sassy, Poetic) write the text, and four generated tones plus the phone default or silence are the sounds. Quiet hours skip reminders, and "skip if I already checked in" skips a day that is done. **Wellbeing breaks** are reminders with your own words (Close your eyes, Breathe, Drink water, Stretch, Look away, Posture check, Gratitude, Short walk, or anything you write). Each reminder, check-in or wellbeing, has a style: a **notification**, a **full-screen** takeover (Blossom in the middle of the whole screen over the lock screen, with Snooze and "I'm done"), or a **loud alarm** (full screen, the alarm volume pushed to maximum, a repeating beep pattern and vibration until you press a button; it stops itself after five minutes and ignores quiet hours). Full-screen reminders use a full-screen notification intent; on Android 14 and later the page offers a shortcut if the permission is off. Previews of both are on the Reminders page. **When the app is closed:** each reminder is a system alarm, so it fires with the app closed, in Doze, and after a reboot (alarms are set again on boot, on a time change and after an update). **Loud alarms** use the system alarm clock (`setAlarmClock`), so they ring on the minute without any special permission and always take over the screen, locked or asleep. **Full-screen reminders** take over the screen only while you are using the phone; with the screen off they stay a quiet notification and never wake you. "Display over other apps" lets them open full screen even while another app is open. The Reminders page checks notifications, exact alarms, full-screen, display over other apps, battery restrictions and (on Xiaomi, Oppo, Vivo and Huawei) autostart, shows only what is blocking, and opens the right Settings page. **Private notifications** say only "Lately / Something is waiting for you" and hide their content on the lock screen. Start over cancels every reminder.

## 12. Privacy and your data

* Nothing is sent anywhere. The app has no internet permission and no analytics.
* Export writes a readable JSON file to a location you choose (check-ins with moods, scores and notes, plus journal entries and area aims).
* Clear and Start over delete data for good, after a confirmation.
* Insights describe patterns in what you shared. They are never diagnostic, and the About page says so.

## 13. Design system and motion

* **Styles.** Flat is the default: solid colors and spacing. You can switch to Chunky (a solid lip under each control), Outline (clear borders, fills unchanged), Soft depth (gentle shadows) or Liquid glass (frosted, see-through surfaces over a slowly drifting colorful glow). Pressing a control squashes and stretches it.
* **Themes.** 21 palettes (including Neon, Coffee, Pop art, Noir, Spider-verse, Paper, Pastel and High contrast), Auto (follows the phone) and your own. Area colors are re-toned per theme (`AreaTone`) so petals sit right on dark and light backgrounds.
* **Type.** Nunito, bundled. **Icons and faces** are drawn in code; there is no emoji and no icon font.
* **Motion tokens** live in `ui/theme/Motion.kt`: slow-out entrances, quicker slow-in exits, a soft spring for sizes and positions, a jelly spring for presses and levels, a gentle "fill" spring for petals. Reveals stagger at most four items.
* **Principles used on Blossom:** squash and stretch (poke, hop), anticipation (the dip before the hop), follow-through (levels settle), overlapping action (petals sway out of phase), arcs (petals unfurl on a rotation), slow in and out, secondary action (ears, blinks, drifting eyes).
* **Sky scene.** Colors by time of day (dawn, day, dusk, night) pulled toward the page color so it stays soft in every theme; a small sun or moon, clouds, and weather by mood: rain when sad or tired, twinkles when happy, wind when tense, stars at night. It sits at the top and is never behind Blossom.
* **Sound.** Optional reminder tones and short game effects, all generated tones in `res/raw`. Games have their own sound switch. Haptics are optional and off by default.

## 14. Accessibility

* Touch targets are at least 48 dp.
* Text size multiplies the system font scale; layouts that must stay compact (the tab bar) cap their growth.
* Reduce motion (in the app, or the system animation scale at 0) turns off sway, sparkles, sky motion and the shake effect.
* Selection never relies on color alone: selected moods also grow, chips change fill and text, calendar days have text descriptions.
* Screen-reader labels and states on every control; charts and the flower announce their values.
* Contrast: text on surfaces meets WCAG AA in the shipped themes. Colored text uses ink, not the area color, so yellow on white is avoided.

## 15. Project layout

```
app/src/main/java/com/lately/app
  data/       Room entities, DAOs, repository, AppPrefs (settings store), GameEngine
  domain/     Insights, Mood, Game (XP, levels, streaks, quests, shop prices), ColorRules, check-in questions, BlossomSays, Milestones
  reminder/   Reminder model and store, alarms, receiver and notifications
  widget/     Home-screen mood widget
  ui/
    theme/        palettes, custom themes, petal schemes, UI styles and fonts, motion, shapes, flower look
    components/   flower, faces, mood blobs, Dew coin, color wheel, sky and glass backdrop, glyphs, buttons, fields
    onboarding/   welcome (a seed drops and blooms), name, areas, look, reminder, privacy
    today/        Today, game card, Little things, Play (mini-games)
    checkin/ journal/ lately/ profile/ navigation/
app/schemas/       exported Room schemas (v3 to v5)
docs/diagrams/     PlantUML sources and rendered images
```

## 16. Build, test and diagrams

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

Unit tests cover name validation, range arithmetic, bucket tiling, bucket averages and the keepsake rules.

The diagrams are PlantUML. Sources are in `docs/diagrams/*.puml` and share `_skin.iuml`. To re-render after an edit:

```
java -jar plantuml.jar -tpng -charset UTF-8 docs/diagrams/*.puml
```

They use PlantUML's built-in layout, so Graphviz is not needed.

## 17. Status and known limits

* The app builds, lints without errors and 38 unit tests pass (insights, names, keepsakes, game rules, colors, reminder times, questions).
* It has **not yet been run on a physical device or emulator**. Visuals, animation smoothness, reminders and exact alarms, the widget, backup and restore, and the optimized (R8) release build have only been checked by building them and reading the code.
* The release APK is signed with the debug key so it installs for testing. Use your own key before publishing.
* Not built: breathing exercise, app lock, photos, cloud sync.
* The shake detector uses the accelerometer only while Today is visible.

## What's new in 2.0

* **Smoother motion.** One continuous clock drives the liquid, sway, sky and XP bar, so nothing jumps or restarts. Hidden tabs stop animating. Release builds use R8.
* **Mood blobs.** Moods are liquid vessels that fill, wobble and squash. A redone Excited has star-glint eyes, a bounce and sparks.
* **Look.** 21 themes (plus Auto and your own), a color wheel, custom themes with contrast checks, petal color schemes (one color, Neon, Coffee, Pop art, Noir, Spider-verse and more), more petal shapes, fills and hats, button styles (flat, chunky, outline, soft depth, liquid glass), gradients, fonts and a sky on/off switch. Colors must be distinct: areas and custom themes block colors that are too close.
* **Reminders.** Many reminders, daily or every N hours, per weekday, with voices, sounds, snooze, quiet hours, skip-if-done, exact alarms and boot rescheduling.
* **Game layer.** Levels, forgiving streaks (one missed day a week is forgiven), three daily quests, Dew and the Blossom shop. Everything can be switched off or unlocked in one tap.
* **Check-in questions.** Mood-aware defaults plus your own.
* **Backup and restore.** One JSON file with data, settings, reminders and unlocks.
* **Widget.** Your own Blossom on the home screen, drawn with today's petal levels and mood, a greeting, your level and streak, and all ten moods as little faces. Tap a face to check in; it follows light and dark mode and redraws after every check-in.
* **Mochi.** A second character: a round bunny-kitten with floppy ears and whiskers (60 Dew in the shop).
* **Little things.** Four tiny daily activities on Today that earn Dew: a daily gift, petting Blossom, one good thing (saved to the journal) and a bubble-pop game.
* **Dew coin.** Dew has its own coin (a gold coin with a drop cut out). Your balance shows on Today and in the shop, and buying opens a dialog with the price, your balance before and after, and a small celebration.
* **Motion intensity.** Calm, Normal or Extra poppy, in Accessibility.
* **App icon.** The mascot: seven colored petals around a smiling face, on a transparent background, with a themed monochrome version.
* **Full-screen reminders and loud alarms.** Wellbeing breaks with your own words, shown over the whole phone with Blossom in the middle.
* **Mini-games.** Petal catch, Mood memory and Zen doodle (see below).
* **Liquid glass.** A frosted-glass button and card style with a drifting glow behind the pages.
* **Spin removed.** The old Spin button is gone.

Small cosmetic settings live in `AppPrefs` (SharedPreferences), not Room, so no database migration was needed.
## Dew, quests, the shop and play

The game layer is gentle on purpose. Nothing is taken away, a missed day is forgiven once a week, and every part can be switched off.

* **XP and levels.** XP comes from what you already do: a check-in (20, plus 5 for a mood, 5 for a note, 3 per area), a finished journal entry (15), keepsakes (30) and claimed quests. Each level has a title (Seed, Sprout, Bud, Little bloom and on).
* **Streak.** Days in a row with a check-in. One missed day in any week is forgiven.
* **Quests.** Three a day: "Say hello" plus two that change daily. Claim them for Dew.
* **Dew.** XP minus what you have spent, with its own coin. The balance shows on Today and in the shop.
* **Shop.** Premium shapes, fills, hats, petal colors, themes, styles, fonts and Mochi cost Dew. Buying shows the price, your balance and what is left, then a celebration. "Unlock everything" opens all of it.
* **Little things** (once a day each): a daily gift (5 to 15 Dew), petting Blossom for two seconds (5), one good thing saved to the journal (8), popping eight bubbles (6).
* **Play** (Dew once a day each, unlimited for fun). Every game has sound effects (a switch in its top bar, on by default), particle bursts and squash-and-stretch motion. No lives, no failing, no rushing timers:
  * **Petal catch.** Slide a smiling bowl under 20 fluttering petals over drifting clouds and hills. Catches burst into sparkles, the bowl squashes and grins, and the sound climbs in pitch with your combo. Golden petals are worth three, glow and shake the screen. 2 Dew plus 1 per 3 points, up to 10.
  * **Mood memory.** Match six pairs of mood faces. Cards drop in with a bounce, flip with a click, shake on a miss and burst into sparkles on a match. A streak raises the chime pitch. 10 Dew for 8 or fewer tries, down to 4.
  * **Zen doodle.** A doodle pad. Eight brushes (pen, marker, neon, rainbow, sparkle, sand rake, stamps, eraser), mirror and 4, 6 or 8-way mandala symmetry, five papers (paper, sand, night, dots, sunset), the ten mood colors plus any color from the wheel, four sizes, undo and redo. Every stroke plays a soft note from a pentatonic scale based on where you draw, so it sounds like a quiet instrument. A daily prompt ("Draw how today feels") gives you something to draw. Save to Photos (Android 10 and later) or share the picture. Ten marks earn 6 Dew.

## 18. Credits

* Made by **Abubakkar Khan**, **Areeb Khan** and **Abdul Wasay**.
* Nunito by Vernon Adams, Cyreal and Jacques Le Bailly, SIL Open Font License 1.1 (https://github.com/googlefonts/nunito).
* Diagrams made with [PlantUML](https://plantuml.com).
