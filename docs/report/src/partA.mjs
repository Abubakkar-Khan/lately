import { stats, palettes, THEME_OPTIONS } from './data.mjs';
import { MOODS, moodBlob, flower, AREAS } from './wire.mjs';

export function partA(d) {
  const st = stats();

  // ===================== 1 =====================
  d.ch('Executive summary');
  d.lead('Lately is a private, offline Android app for noticing how you feel and where your time and energy go. A person checks in with a mood, fills a petal for each part of life, writes a little, and watches a small cat-faced flower named <b>Blossom</b> react. There is no account, no network and no tracking.');
  d.p('This report documents the whole product: what it does, how every screen looks and behaves, how the code is organised, how data is stored and moved, and what is known to be unfinished. Each claim is taken from the repository at <code>app/src/main</code>, <code>app/schemas</code> and the project README. Where something could not be verified (for example behaviour on a physical device), the report says so.');
  d.add(`<div class="kpis">
    <div class="kpi"><b>${st.files}</b><span>Kotlin source files</span></div>
    <div class="kpi"><b>${st.loc.toLocaleString('en')}</b><span>Lines of Kotlin</span></div>
    <div class="kpi"><b>${st.tests}</b><span>Unit tests</span></div>
    <div class="kpi"><b>v5</b><span>Room schema</span></div>
    <div class="kpi"><b>10</b><span>Moods</span></div>
    <div class="kpi"><b>20</b><span>Theme palettes</span></div>
    <div class="kpi"><b>4</b><span>Tabs + 4 overlays</span></div>
    <div class="kpi"><b>0</b><span>Network permissions</span></div></div>`);
  d.h3('What the app does');
  d.ul([
    '<b>Today.</b> A calm sky, Blossom with a warm line of text, one button to check in, a Dew balance, a level, three daily quests, four little activities, three mini-games and the week at a glance.',
    '<b>Check in.</b> Choose one of ten moods with a strength and optional context. A mood alone is a complete check-in. Optionally fill one petal per life area (1 to 5) and add a note.',
    '<b>Lately.</b> Week, Month, Year or Custom ranges with area charts, gentle comparisons, personal aims, a mood calendar and collectible keepsakes.',
    '<b>Journal.</b> Free writing with prompts that adapt to the chosen mood, with drafts autosaved 700 ms after typing stops.',
    '<b>You.</b> Look and Blossom (themes, shapes, hats, characters, button styles, fonts), a shop, reminders, areas, privacy and data tools, accessibility and an About page.',
    '<b>Around the app.</b> A ten-mood home-screen widget and configurable reminder notifications.',
  ]);
  d.h3('How it is built');
  d.p('Lately is a single-activity Kotlin app using Jetpack Compose for every pixel, including the drawn icons, faces and flower. State flows one way: Room emits <code>Flow</code>s, a single repository exposes them, ViewModels combine them with <code>stateIn(WhileSubscribed)</code>, and screens collect them. Pure rules live in an Android-free domain package so they can be unit-tested.');
  d.box('Reading guide', '<p>Chapters 3 to 9 describe the system (technology, architecture, data, domain, game layer, design system, navigation). <b>Chapter 10 documents every screen</b> with a wireframe, numbered callouts, behaviour and source references. Chapters 11 to 16 cover Blossom, system integration, privacy, accessibility, quality and recommendations. The appendices list every source file, every test and a glossary.</p>');
  d.box('About the wireframes', '<p>The app has not yet been run on a physical device or emulator (see section 15.4), so no screenshots exist. All screen illustrations in this report are <b>wireframes drawn from the source</b>: real palette values, real ten-mood face parameters, real copy and real layout order. They show structure and behaviour faithfully but are not pixel-exact captures.</p>', 'warn');

  // ===================== 2 =====================
  d.ch('Product overview');
  d.sec('Vision');
  d.p('<i>"A little space for your big feelings."</i> Lately is built for people who want to notice patterns in their own days without being scored, diagnosed or nudged into streak anxiety. It treats feelings and time as things to observe, not to optimise.');
  d.sec('Design principles');
  d.table(['Principle', 'How the product applies it'], [
    ['Private by design', 'No account, no network permission, no analytics. Export, backup, restore, clear and start-over are all in the app and use Android file pickers.'],
    ['Descriptive, never diagnostic', 'Insights say "Most of your time" or "Shifting", never "good" or "bad". The About page states that Lately is not a medical tool.'],
    ['Gentle by default', 'A mood alone is a complete check-in. Streaks forgive one missed day a week. Nothing is ever taken away. The mini-games say "No losing".'],
    ['Warm, short copy', 'Blossom speaks in one-liners that vary by mood and time of day. Reminder voices (Cheerful, Calm, Sassy, Poetic) are user-chosen.'],
    ['Alive but calm', 'Blossom blinks, yawns, purrs, sleeps, gets dizzy. Motion has three intensities and a Reduce motion switch that also follows the system setting.'],
    ['Yours to shape', '20 themes plus Auto and custom, a colour wheel, 8 petal shapes, 6 fills, 10 hats and extras, 3 characters, 5 button styles, 5 fonts.'],
  ]);
  d.sec('Who it is for');
  d.p('Individuals who want a lightweight daily reflection habit on their own phone, including people who are wary of cloud journaling apps. The About page and the onboarding privacy step state the boundaries plainly: the app describes patterns in what the person shares and is not a medical tool.');
  d.sec('Feature matrix');
  d.table(['Area', 'Capabilities', 'Key sources'], [
    ['Today', 'Sky scene (optional), Blossom, mood line, Blossom says, check-in button, Dew chip, game card, Little things, Play, week strip, area sheet, pull-to-stretch, shake-to-dizzy, pet to purr', '<code>ui/today/*</code>'],
    ['Check-in', '10 moods, strength 1 to 3, 6 contexts, petal per area, note up to 500 characters, rotating question, confetti, milestone line, crown at 100', '<code>ui/checkin/*</code>'],
    ['Lately', 'Week / Month / Year / Custom, flower for range, insights, top moods, mood-calendar teaser, keepsakes, by-area mini bars, notes, area sheet with aim', '<code>ui/lately/*</code>'],
    ['Mood calendar', 'Month grid of faces, Year of 12 mini months, day sheet', '<code>MoodCalendarScreen.kt</code>'],
    ['Journal', 'List with drafts, composer with autosave, prompts by mood, detail with edit and confirmed delete', '<code>ui/journal/*</code>'],
    ['You', 'Look and Blossom, Check-in questions, Blossom shop, Reminders, Your areas, Privacy and data, Accessibility, About', '<code>ui/profile/*</code>'],
    ['Game layer', 'XP, levels with 12 titles, forgiving streak, 3 daily quests, Dew, shop with 43 priced items', '<code>domain/Game.kt</code>, <code>data/GameEngine.kt</code>'],
    ['Reminders', 'Many reminders, daily or every N hours, per weekday, 4 voices, 4 tones + default + silent, snooze, quiet hours, skip-if-done, private text, boot reschedule', '<code>reminder/*</code>'],
    ['Widget', 'Ten mood pills; saves a mood-only check-in or opens the app if today is done', '<code>widget/QuickMoodWidget.kt</code>'],
  ]);
  d.sec('Not in scope');
  d.p('From the README: breathing exercises, app lock, photos and cloud sync are <b>not built</b>. Photos and Memories existed in an early build and were deliberately removed in database v4; the upgrade deletes the old table and any leftover photo folder.');
  d.fig('mind', 'Product map: what lives where.', 'short');

  // ===================== 3 =====================
  d.ch('Technology and build');
  d.sec('Platform and toolchain');
  d.table(['Item', 'Value', 'Source'], [
    ['Application id / namespace', '<code>com.lately.app</code>', 'app/build.gradle.kts'],
    ['Version', '2.0 (versionCode 2)', 'app/build.gradle.kts'],
    ['minSdk / targetSdk / compileSdk', '26 (Android 8.0) / 35 / 35', 'app/build.gradle.kts'],
    ['Language / JVM target', 'Kotlin 2.0.20 / Java 17', 'libs.versions.toml'],
    ['Android Gradle Plugin / Gradle', '8.5.2 / 8.9 (downloaded by the wrapper)', 'libs.versions.toml, README'],
    ['UI toolkit', 'Jetpack Compose, Compose BOM 2024.09.00, Material 3', 'libs.versions.toml'],
    ['Persistence', 'Room 2.6.1 with KSP 2.0.20-1.0.25, schema export to <code>app/schemas</code>', 'build.gradle.kts'],
    ['Async', 'Kotlin coroutines 1.8.1 and Flow', 'libs.versions.toml'],
    ['Navigation', 'Compose Navigation 2.8.0 is declared; the app uses its own pager + overlay stack (Chapter 9)', 'LatelyNavHost.kt'],
    ['Background work', 'WorkManager 2.9.1 is declared; it is only used to cancel the legacy daily-reminder job. Reminders use AlarmManager.', 'LatelyApplication.kt'],
    ['Font', 'Nunito variable font bundled in <code>res/font</code> (SIL OFL 1.1)', 'res/font/nunito.ttf'],
    ['Release build', 'R8 minify + resource shrinking on; signed with the debug key for testing', 'build.gradle.kts'],
  ]);
  d.sec('Libraries in use');
  d.table(['Library', 'Role in Lately'], [
    ['androidx.core:core-ktx, lifecycle-runtime-ktx, lifecycle-viewmodel-compose', 'Kotlin extensions, lifecycle-aware collection, ViewModels in composables'],
    ['androidx.activity:activity-compose', 'Single ComponentActivity, edge-to-edge, <code>BackHandler</code>, file-picker contracts'],
    ['androidx.compose.ui / graphics / material3 / material-icons-extended', 'Layout, Canvas drawing, bottom sheets, date range picker, dialogs'],
    ['androidx.room (runtime, ktx, compiler via KSP)', 'Local SQL database with Flow queries and transactions'],
    ['kotlinx-coroutines-android / -test', 'Structured concurrency; test dispatchers'],
    ['junit 4.13.2 (+ androidx.test, espresso, compose ui-test declared)', 'Unit tests are active; instrumented test dependencies are declared but there are no instrumented tests in the repository'],
  ]);
  d.sec('Permissions and manifest');
  d.table(['Entry', 'Why'], [
    ['<code>POST_NOTIFICATIONS</code>', 'Show reminder notifications on Android 13 and newer (requested from the Reminders page).'],
    ['<code>SCHEDULE_EXACT_ALARM</code>', 'Let reminders fire at exact times; the Reminders page links to the system setting when it is off.'],
    ['<code>RECEIVE_BOOT_COMPLETED</code>', 'Set alarms again after a reboot.'],
    ['No <code>INTERNET</code> permission', 'The app cannot make network calls.'],
    ['<code>MainActivity</code> (exported, launcher)', 'Only activity. <code>windowSoftInputMode=adjustResize</code>.'],
    ['<code>QuickMoodWidget</code> (receiver, not exported)', 'Home-screen widget provider.'],
    ['<code>ReminderReceiver</code> (receiver, not exported)', 'Alarm firing plus BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET and TIMEZONE_CHANGED.'],
  ]);
  d.sec('Repository layout');
  d.code(`app/src/main/java/com/lately/app
  data/       Room entities, DAOs, repository, AppPrefs (settings store), GameEngine
  domain/     Insights, Mood, Game, ColorRules, check-in questions, BlossomSays, Milestones
  reminder/   Reminder model and store, alarms, receiver and notifications
  widget/     Home-screen mood widget
  ui/
    theme/        palettes, custom themes, petal schemes, UI styles and fonts, motion, shapes
    components/   flower, faces, mood blobs, Dew coin, colour wheel, sky, glass backdrop, glyphs
    onboarding/   welcome, name, areas, look, reminder, privacy
    today/        Today, game card, Little things, Play (mini-games)
    checkin/ journal/ lately/ profile/ navigation/
app/schemas/       exported Room schemas (v3 to v5)
app/src/test/      7 unit-test files
docs/diagrams/     PlantUML sources and images (from the README)
docs/report/       this report (HTML + Mermaid -> PDF build)`);
  d.sec('Build, test, lint');
  d.code(`./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest
./gradlew lintDebug`);
  d.p('Requirements: JDK 17, Android SDK 35. Install by copying the APK to an Android 8.0 or newer phone.');

  // ===================== 4 =====================
  d.ch('System architecture');
  d.sec('System context');
  d.p('Lately is a closed system. The only things it talks to are Android platform services, and the only data that leaves the app is a file the person explicitly creates through the system file picker.');
  d.fig('context', 'System context. Dashed line: the app never connects to the internet.', 'mid');
  d.sec('Layered architecture');
  d.p('The app has four layers plus a thin platform-integration ring. UI never talks to the database; it goes through a ViewModel and the repository. The domain package has no Android dependencies, so ranges, calendar cells, mood maths, keepsakes and game rules are pure functions under unit test.');
  d.fig('layers', 'Layers and their allowed dependencies.', 'tall');
  d.table(['Layer', 'Package', 'Responsibility'], [
    ['UI', '<code>ui/*</code>', 'Compose screens, the flower, themes, motion. Holds only presentation state.'],
    ['ViewModels', '<code>ui/*/*ViewModel.kt</code>', 'Turn repository flows into one UI state per screen. No Android views.'],
    ['Domain', '<code>domain/</code>', '<code>Insights</code>, <code>Mood</code>, <code>BlossomSays</code>, <code>Milestones</code>, <code>Game</code>, <code>ColorRules</code>, <code>NameValidator</code>, area presets.'],
    ['Data', '<code>data/</code>', 'Room entities and DAOs, <code>LatelyRepository</code>, <code>AppPrefs</code>, <code>GameEngine</code>.'],
    ['Platform', '<code>reminder/</code>, <code>widget/</code>', 'AlarmManager scheduling, notification channels, home-screen widget.'],
  ]);
  d.sec('Unidirectional data flow');
  d.p('Reads are reactive: Room re-emits whenever a table changes, so every screen that shows a petal, a calendar face or a game balance updates after any write, without manual refresh. Writes are <code>suspend</code> functions on the repository.');
  d.fig('dataflow', 'Read path (solid) and write path (dashed).', 'short');
  d.sec('Package dependencies');
  d.fig('packages', 'Package-level dependency map. Arrows point from user to dependency.', 'mid');
  d.sec('Core types');
  d.fig('classes', 'Key classes and their relationships (simplified).', 'tall');
  d.sec('Application start-up');
  d.p('<code>LatelyApplication</code> builds the object graph by hand (no DI framework): preferences, database, repository, game engine. Work that is not needed for the first frame runs on an IO coroutine. <code>MainActivity</code> reads the last theme from a small SharedPreferences cache so Light-theme users never see a dark frame while the profile row loads.');
  d.fig('startup', 'Process and activity start-up.', 'tall');
  d.sec('Session state');
  d.p('<code>Session</code> is a sealed interface: <code>Loading</code>, <code>SignedOut</code> and <code>Ready(user)</code>. It is derived from the single <code>users</code> row, and <code>LatelyNavHost</code> cross-fades between a blank frame, onboarding and the main app.');
  d.fig('session', 'Session state machine.', 'short');
  d.sec('Concurrency and consistency');
  d.ul([
    '<b>One write at a time for settings.</b> <code>updateUser</code> reads the profile row, applies a change function and writes it back inside a <code>Mutex</code>. Earlier versions fired several writes per tap that could overwrite each other; now a whole look is one write.',
    '<b>Atomic check-ins.</b> <code>replaceCheckIn</code> is a <code>@Transaction</code>: delete today\'s row (area scores cascade), insert the new row, insert the scores.',
    '<b>Atomic profile creation and reset.</b> <code>createProfile</code>, <code>resetEverything</code> and <code>restoreBackup</code> each run in <code>database.withTransaction</code>.',
    '<b>Hot state is cached.</b> ViewModels use <code>stateIn(WhileSubscribed)</code> so collectors share one upstream and stop it when no screen is visible.',
    '<b>Safe open.</b> If Room rejects the database file, it is deleted and recreated instead of crash-looping.',
  ]);
  d.sec('Key design decisions');
  d.table(['Decision', 'Reasoning', 'Trade-off'], [
    ['Cosmetic settings in <code>AppPrefs</code>, not Room', 'Adding a setting never needs a migration; Compose observes values directly.', 'Not relational; backed up as a flat map.'],
    ['Profile + most settings on one <code>users</code> row', 'One atomic write per change; simple Flow.', 'Wide table (17 columns).'],
    ['Pager instead of NavHost for tabs', 'All four tabs stay composed, so swipes are smooth and scroll positions persist.', 'More memory; hidden tabs must stop animating and ignore Back (<code>LocalTabActive</code>).'],
    ['Routes as strings with <code>#n</code> suffix', 'Survive rotation via <code>rememberSaveable</code>; repeated pages get their own ViewModel key.', 'Hand-rolled encode/decode.'],
    ['Everything drawn in code', 'Theme-aware, scalable, no asset pipeline; Blossom can morph between expressions.', 'More drawing code to maintain (about 2,000 lines in faces, flower, glyphs).'],
    ['Alarms instead of WorkManager for reminders', 'Reminders need to fire at exact local times.', 'Must handle reboot and clock changes (done in the receiver).'],
    ['XP derived from history', 'Nothing can be lost or double-counted; levels are recomputed from data.', 'Quest and activity XP are stored separately in prefs.'],
    ['Hand-wired dependencies', 'Tiny graph (four objects); no framework cost.', 'Factories in <code>LatelyNavHost</code> must be kept in sync.'],
  ]);

  // ===================== 5 =====================
  d.ch('Data layer');
  d.sec('Entity relationship model');
  d.p('The database is <code>lately_database.db</code>, Room version 5, with five tables. Deleting a life area or a check-in cascades to the scores that reference it.');
  d.fig('er', 'Entity relationship diagram (Room schema v5).', 'tall');
  d.sec('Data dictionary');
  d.h4('users: the local profile and every profile setting (one row, id = 1)');
  d.table(['Column', 'Type / default', 'Meaning'], [
    ['id', 'Long PK = 1', 'Always one row.'],
    ['name', 'String', 'Display name, normalised, 1 to 24 characters.'],
    ['isOnboarded', 'Boolean', 'False until onboarding completes; drives <code>Session</code>.'],
    ['reminderPeriod / reminderTime', 'String NONE | MORNING | AFTERNOON | EVENING | CUSTOM / HH:mm', 'Legacy single-reminder choice (maps to the "main" reminder).'],
    ['themeMode', 'String DARK', 'Palette key, <code>AUTO</code> or <code>C:...</code> custom theme key.'],
    ['textScale', 'Float 1.0', 'Multiplier on system font scale: 1, 1.15, 1.3, 1.5.'],
    ['reduceMotion / haptics / privateNotifications', 'Boolean 0', 'Accessibility and privacy switches.'],
    ['petalShape / fillStyle / faceStyle', 'String ROUND / SOFT / CLASSIC', 'Flower look: petal outline, fill style, eye style.'],
    ['faceKind / accessory / faceColor', 'String CAT / NONE / BUTTER', 'Character, hat or extra, face colour.'],
    ['accent', 'String AUTO', 'Accent colour or AUTO to follow the theme.'],
  ], 'plain');
  d.h4('life_areas: parts of life the person tracks');
  d.table(['Column', 'Type', 'Meaning'], [
    ['id', 'String PK', 'Preset key (work, health, ...) or UUID for custom areas.'],
    ['name / iconKey / hexColor', 'String', 'Label, drawn icon key, colour.'],
    ['displayOrder', 'Int', 'Petal order.'],
    ['goal', 'Int 0..5 (default 0)', 'Optional aim; 0 means none.'],
  ], 'plain');
  d.h4('daily_checkins: one per day');
  d.table(['Column', 'Type', 'Meaning'], [
    ['id', 'Long PK auto', ''],
    ['dateString', 'String, unique index', 'ISO date. Saving again the same day replaces the row.'],
    ['timestamp', 'Long', 'Epoch millis when saved.'],
    ['note', 'String', 'Up to 500 characters.'],
    ['mood / moodStrength / contexts', 'String? / Int 1..3 / CSV', 'Optional mood key, Gentle|Medium|Strong, context keys. Contexts are cleared if no mood.'],
  ], 'plain');
  d.h4('area_checkins and journal_entries');
  d.table(['Table', 'Columns', 'Notes'], [
    ['area_checkins', 'id, checkInId FK, areaId FK, score 1..5', 'Unique on (checkInId, areaId). Cascade on both foreign keys. Scores outside 1..5 are filtered before insert.'],
    ['journal_entries', 'id, dateString, createdAt, updatedAt, body, prompt?, mood?, isDraft', 'Index on createdAt. Drafts show in the list but not in counts, XP or exports.'],
  ], 'plain');
  d.sec('Data access');
  d.table(['DAO', 'Operations'], [
    ['UserDao', 'Observe user, get user, insert-or-update, delete all.'],
    ['LifeAreaDao', 'Observe/get all ordered, insert all, max order, set goal, set colour, delete one, delete all.'],
    ['CheckInDao', 'Get/observe by date, delete by date, range queries for scores, moods, check-ins and notes, day summaries, counts, first date, <code>replaceCheckIn</code> (@Transaction), delete all.'],
    ['JournalDao', 'Observe all (newest first), finished count, get/observe one, upsert, delete one, delete all.'],
  ], 'plain');
  d.sec('Repository API');
  d.table(['Group', 'Functions'], [
    ['Session and profile', '<code>sessionFlow</code>, <code>createProfile</code>, <code>updateUser</code> (Mutex)'],
    ['Areas', '<code>areasFlow</code>, <code>getAreas</code>, <code>addArea</code>, <code>removeArea</code>, <code>setAreaColor</code>, <code>setAreaGoal</code> (clamped 0..5)'],
    ['Check-ins', '<code>scoresBetween</code>, <code>moodsBetween</code>, <code>checkInOn</code>, <code>checkInsBetween</code>, <code>notesBetween</code>, <code>firstCheckInDate</code>, <code>getTodayScores</code>, <code>getTodayCheckIn</code>, <code>saveCheckIn</code>, <code>totalCheckIns</code>, <code>daySummaries</code>'],
    ['Journal', '<code>journalFlow</code>, <code>journalEntryFlow</code>, <code>getJournalEntry</code>, <code>saveJournalEntry</code>, <code>deleteJournalEntry</code>, <code>journalDates</code>'],
    ['Aggregates', '<code>countsFlow</code> (check-ins, journal, distinct moods)'],
    ['Data tools', '<code>clearCheckIns</code>, <code>clearJournal</code>, <code>resetEverything</code>, <code>exportJson</code>, <code>backupJson</code>, <code>restoreBackup</code>'],
  ], 'plain');
  d.sec('Schema evolution');
  d.p('Room exports its schema to <code>app/schemas</code> (versions 3, 4 and 5 are present). Every migration only adds columns or drops a table, so existing data is kept. Version 1 predates life areas and uses a destructive fallback.');
  d.fig('migrations', 'Migration path. The recovery branch avoids a crash loop if Room rejects the file.', 'short');
  d.sec('Settings stored outside Room (AppPrefs)');
  d.p('<code>AppPrefs</code> wraps the SharedPreferences file <code>lately_prefs</code> and mirrors it in a Compose <code>mutableStateMapOf</code>, so reading a value inside a composable recomposes it when it changes. Values are stored as strings.');
  d.table(['Key (examples)', 'Holds'], [
    ['<code>showSky</code>', 'Sky scene on/off.'],
    ['<code>motionIntensity</code>, UiStyle key, AppFont key', 'Motion intensity, button style, font.'],
    ['<code>customThemes</code>, <code>faceCustom</code>, mono colour', 'Custom themes and colours chosen with the wheel.'],
    ['<code>reminders</code>, <code>rem_voice</code>, <code>rem_sound</code>, <code>rem_snooze</code>, <code>rem_skip_done</code>, <code>rem_quiet_*</code>, <code>rem_private</code>', 'Reminder list (one per line, pipe-separated) and notification settings.'],
    ['<code>gameOn</code>, <code>unlockAll</code>, <code>unlocked</code>, <code>claimed</code>, <code>questXp</code>, <code>dewSpent</code>, <code>levelSeen</code>, <code>act:&lt;id&gt;</code>', 'Game layer state.'],
    ['<code>customQuestions</code>, <code>questionsOff</code>, <code>questionsOn</code>', 'Check-in questions.'],
    ['<code>remMigrated</code>', 'One-time migration of the old single reminder.'],
  ], 'plain');
  d.sec('Export, backup and restore');
  d.fig('backup', 'The three data tools on the Privacy and data page.', 'mid');
  d.p('Export is human-readable and omits drafts. Backup is complete (backupVersion 2) and includes prefs, so reminders, unlocks, styles and XP come back. Restore validates <code>app == "Lately"</code> and <code>backupVersion &gt;= 2</code> before touching anything, then replaces data in one transaction.');

  // ===================== 6 =====================
  d.ch('Domain logic');
  d.sec('Moods, strength and context');
  d.p('Ten feelings come from the product design. Each carries a colour and a <code>FaceExpression</code>: eight plain floats so two expressions can be blended while Blossom morphs from one mood to another. Mood colours are checked to be mutually distinct by a unit test.');
  d.add(`<table class="t"><thead><tr><th>Mood</th><th>Face</th><th>Colour</th><th>open</th><th>curve</th><th>grin</th><th>cheeks</th><th>brow</th><th>happy eyes</th><th>ears</th><th>sparkle</th></tr></thead><tbody>${MOODS.map((m) => `<tr><td>${m.label}</td><td>${moodBlob(m, 30)}</td><td><span class="sw" style="background:${m.hex}"></span><code>${m.hex}</code></td>${m.e.map((v) => `<td>${v}</td>`).join('')}</tr>`).join('')}</tbody></table>`);
  d.p('<b>Strength</b> is Gentle (1), Medium (2) or Strong (3). <b>Context</b> chips are Study, Friends, Rest, Work, Health and Something else, stored as comma-separated keys. With no mood picked, the face is derived from the average fill level and never frowns (<code>FaceExpression.fromAverage</code>).');
  d.sec('Ranges, buckets and comparisons');
  d.p('<code>Insights.range</code> yields Week (7 days), Month (30 days), Year (12 months) or a custom span. The same number of days directly before the range is also loaded so the screen can say what changed. Charts group the range into buckets so they stay readable.');
  d.fig('insights', 'How the Lately tab is computed from one range.', 'tall');
  d.fig('buckets', 'Bucket size follows range length. Tiling is unit-tested.', 'short');
  d.table(['Insight', 'Rule', 'Wording'], [
    ['Most of your time / Room for more', 'At least two rated areas and highest minus lowest average is 0.5 or more', '"X has had the biggest share." / "X has been quieter. Only if you want it to be."'],
    ['On the rise / Shifting', 'Largest change versus previous period with absolute difference 0.6 or more', '"X got more (less) of your time than the previous week."'],
    ['Aim note', 'Average compared with the optional aim of the area', 'For example "Right around your aim of 3".'],
  ], 'plain');
  d.sec('Keepsakes and milestone lines');
  d.p('Keepsakes are warm notes worked out from totals only, so nothing extra is stored. They are collected, never ranked, and there are no streaks on the Lately tab.');
  d.table(['Keepsake', 'Earned when', 'Note'], [
    ['First hello', '1 check-in', 'You checked in for the first time.'],
    ['A good week', '7 check-ins', 'Seven check-ins. Blossom noticed.'],
    ['A month of you', '30 check-ins', 'Thirty check-ins, one gentle day at a time.'],
    ['A hundred hellos', '100 check-ins', 'A hundred check-ins. That is a real habit of care.'],
    ['First words', '1 finished journal entry', 'You wrote your first entry.'],
    ['Ten pages', '10 journal entries', 'Ten entries in your own words.'],
    ['Many moods', '5 distinct moods', 'You have named five different feelings.'],
    ['Every mood', '10 distinct moods', 'All ten feelings, all welcome.'],
  ], 'plain');
  d.p('The moment of a check-in that lands exactly on 1, 7, 30 or 100 shows a line on the saved screen. At 100, Blossom puts on a crown.');
  d.sec('Blossom says');
  d.p('<code>BlossomSays</code> chooses one line for Today. Priority: (1) a mood-specific line, three variants per mood, rotated by day of year and six-hour block; (2) if checked in and an area was quiet this week, "X has been quiet this week. Only if you want to, a little time could help."; (3) if checked in and an area got a lot, "X has had a lot of you lately. Nice commitment."; (4) "That\'s today, done."; (5) a time-of-day greeting. Late at night (23:00 to 05:00) with no check-in, Blossom is asleep and says so.');
  d.sec('Colour distinctness');
  d.p('<code>ColorRules</code> applies the "redmean" colour distance (0 to 765). Two colours closer than <b>55</b> count as the same. It is used when adding or recolouring areas, building custom themes, and choosing accents and mood colours. <code>pickFree</code> returns a preferred colour that does not clash, otherwise walks the hue wheel at three saturations. The custom theme builder also demands text contrast of at least 4.5:1 and accent contrast of at least 3:1.');
  d.fig('addArea', 'Adding an area: name rules, duplicate check, colour clash check.', 'mid');
  d.sec('Names, questions and prompts');
  d.ul([
    '<b>NameValidator.</b> Trim and collapse spaces; reject empty, longer than 24 characters, or characters other than letters, digits, space and <code>\' - . &amp;</code> ("Use letters and numbers only.").',
    '<b>Check-in questions.</b> Eight warm defaults plus the person\'s own (up to 90 characters). Two extra questions are offered first after heavy moods (Sad, Anxious, Frustrated, Tired) and two after bright moods (Happy, Excited, Grateful). The question rotates by date; "Ask me another" steps to the next. Defaults can be switched off one by one, and the list is never empty.',
    '<b>Journal prompts.</b> Eight general prompts and two per mood. <code>promptsFor(mood)</code> puts the mood\'s prompts first, then the general ones.',
  ]);
  d.sec('Area presets');
  d.table(['Preset', 'Icon', 'Colour'], [
    ...[['Work', 'case', '#7DB4F5'], ['Health', 'pulse', '#A8D672'], ['Spirituality', 'sun', '#FFD166'], ['Relationships', 'heart', '#F28BA8'], ['Learning', 'book', '#B79CF2'], ['Rest', 'moon', '#6FD6C0'], ['Family', 'home', '#FF9E7A'], ['Fun', 'spark', '#F5A3E0']].map(([n, i, c]) => [n, i, `<span class="sw" style="background:${c}"></span><code>${c}</code>`]),
  ], 'plain');
  d.p('Onboarding preselects Work, Health, Relationships, Learning and Rest. A person can have at most <b>10</b> areas; custom areas take the next free colour from a ten-colour palette.');

  // ===================== 7 =====================
  d.ch('Game layer');
  d.lead('A gentle layer of levels, Dew, quests and a shop sits on top of the journal. It is optional (a switch in the shop hides the cards on Today), never takes anything away, and forgives missed days.');
  d.sec('XP, Dew and levels');
  d.table(['Source', 'XP'], [
    ['Each day with a check-in', '20'],
    ['  plus a mood / a note / each scored area', '+5 / +5 / +3 each'],
    ['Each finished journal entry', '15'],
    ['Each keepsake earned', '30'],
    ['Quest rewards, Little things, Play', 'Stored separately as <code>questXp</code>'],
  ], 'plain');
  d.p('Level is <code>1 + floor(sqrt(xp / 60))</code>; XP at the start of level L is <code>60 * (L-1)^2</code>. <b>Dew</b> is <code>max(0, totalXp - dewSpent)</code>, so spending never reduces level. Level titles: Seed, Sprout, Seedling, Bud, Little bloom, Blossom, Garden friend, Petal keeper, Sun chaser, Evergreen, Meadow, Wildflower, then "Wildflower 2" and so on.');
  const lv = Array.from({ length: 12 }, (_, i) => i + 1);
  d.table(['Level', 'XP needed', 'Level', 'XP needed', 'Level', 'XP needed'], [0, 1, 2, 3].map((r) => [1 + r * 3, 2 + r * 3, 3 + r * 3].flatMap((L) => [L, 60 * (L - 1) * (L - 1)])), 'plain');
  d.fig('xp', 'How XP, Dew, levels and the shop connect.', 'short');
  d.sec('Forgiving streaks');
  d.p('A streak counts days in a row, but one missed day in any rolling week is forgiven. A forgiven day keeps the streak alive without adding to the count. Today counts if checked in; otherwise the streak is still alive through yesterday. Unit tests cover straight runs, "still alive before today\'s check-in", one miss forgiven, two close misses breaking it, and best streak.');
  d.fig('streak', 'Streak algorithm (<code>Game.streakEndingAt</code>).', 'mid');
  d.sec('Daily quests');
  d.table(['Quest', 'Hint', 'Reward Dew', 'Done when'], [
    ['Say hello', 'Do today\'s check-in', '10', 'Today has a check-in (always shown)'],
    ['Name the feeling', 'Pick a mood', '8', 'Today\'s check-in has a mood'],
    ['Full flower', 'Score every area today', '12', 'All areas scored today'],
    ['A few words', 'Add a note or write in the journal', '10', 'Note present or a journal entry today'],
    ['Fresh page', 'Finish a journal entry', '12', 'A finished entry dated today'],
  ], 'plain');
  d.p('Each day shows "Say hello" plus two others chosen from the date, so the set changes daily and always contains three distinct quests. A finished quest is claimed with a button; claims are remembered per day.');
  d.sec('Little things and Play');
  d.table(['Activity', 'What happens', 'Dew (once per day)'], [
    ['Daily gift', 'Open a surprise; amount is fixed all day', '5 to 15'],
    ['Pet Blossom', 'Hold Blossom\'s face for about two seconds; it purrs', '5'],
    ['One good thing', 'Write one nice thing; saved to the journal with the prompt "One good thing"', '8'],
    ['Pop the bubbles', 'Pop eight bubbles', '6'],
    ['Petal catch', 'Slide to move a bowl under falling petals', '2 + one per 3 caught, max 10'],
    ['Mood memory', 'Six moods, twelve cards, match the faces', '10 (shrinks slightly with more tries)'],
    ['Zen garden', 'Plant five flowers and rake the sand', '6'],
  ], 'plain');
  d.p('Each reward is taken once per day. After that the game stays playable: "You already took today\'s Dew from this game. Play as much as you like."');
  d.sec('The Blossom shop');
  d.p('Everything not listed in <code>Shop.prices</code> is free. Items are identified as <code>section:KEY</code> (for example <code>accessory:CROWN</code>). Buying is a dialog showing price, balance before and after, then a celebration. Two switches: show or hide the game layer, and unlock everything.');
  d.table(['Section', 'Items and prices (Dew)'], [
    ['Characters', 'Mochi 60 (Cat and Flower free)'],
    ['Hats and extras', 'Bow 40, Glasses 40, Shades 60, Sparkles 70, Party hat 80, Headphones 90, Halo 90, Wizard hat 100, Crown 120 (Sprout free)'],
    ['Petal shapes', 'Daisy 40, Mane 50, Spoon 60, Blade 60, Cloud 80 (Soft, Leaf, Heart free)'],
    ['Petal fills', 'Gradient 60, Stripes 60, Bubbles 90 (Soft curve, Liquid flow, Bands free)'],
    ['Petal colours', 'Ocean 70, Candy 70, Coffee 80, Sunset 80, Noir 90, Neon 100, Pop art 100, Spider-verse 140'],
    ['Themes', 'Paper 60, Pastel 60, Coffee 80, Sunset 80, Noir 90, Glass 90, Neon 100, Pop art 100, Spider 140'],
    ['Button styles', 'Chunky 80, Outline 80, Soft depth 80, Liquid glass 100 (Flat free)'],
    ['Fonts', 'Clean 40, Classic 40, Typewriter 60, Handwritten 60 (Friendly free)'],
  ], 'plain');
  d.fig('buy', 'Buying an item.', 'mid');

  // ===================== 8 =====================
  d.ch('Design system');
  d.sec('Themes and palettes');
  d.p('A <code>LatelyPalette</code> has eight colours (bg, surface, surfaceHigh, ink, inkSoft, line, accent, onAccent), a dark flag, and two numbers (<code>petalSat</code>, <code>petalLight</code>) that re-tone area colours so petals sit right on that background. There are <b>20 named palettes</b> in the theme picker. With <b>Auto</b> (follows the phone) and <b>custom themes</b> built in the app, the README counts these as "21 themes plus your own".');
  const pal = palettes();
  d.add(`<div class="theme-grid">${THEME_OPTIONS.map(([k, n]) => { const p = pal[k]; if (!p) return ''; return `<div class="theme-tile" style="background:${p.bg};color:${p.ink}"><b>${n}</b><div class="bars"><i style="background:${p.surface}"></i><i style="background:${p.surfaceHigh}"></i><i style="background:${p.accent}"></i><i style="background:${p.inkSoft}"></i></div></div>`; }).join('')}</div>`);
  d.p('<small>Each tile shows background, surface, surface-high, accent and soft-ink colours as defined in <code>Color.kt</code>.</small>');
  d.fig('theme', 'How the active palette is resolved.', 'mid');
  d.table(['Accent', 'On dark', 'On light'], [
    ['Theme (AUTO)', 'palette accent', 'palette accent'],
    ['Lime', '<span class="sw" style="background:#D7F26E"></span>#D7F26E', '<span class="sw" style="background:#4F7A12"></span>#4F7A12'],
    ['Peach', '<span class="sw" style="background:#F2BFAE"></span>#F2BFAE', '<span class="sw" style="background:#B5532B"></span>#B5532B'],
    ['Sky', '<span class="sw" style="background:#7DC4F5"></span>#7DC4F5', '<span class="sw" style="background:#2F6FD0"></span>#2F6FD0'],
    ['Lavender', '<span class="sw" style="background:#C9B3FF"></span>#C9B3FF', '<span class="sw" style="background:#6B49C8"></span>#6B49C8'],
    ['Rose', '<span class="sw" style="background:#FF9EC0"></span>#FF9EC0', '<span class="sw" style="background:#C23B75"></span>#C23B75'],
    ['Mint', '<span class="sw" style="background:#8FE0BF"></span>#8FE0BF', '<span class="sw" style="background:#197A49"></span>#197A49'],
    ['Gold', '<span class="sw" style="background:#FFD166"></span>#FFD166', '<span class="sw" style="background:#9A6A00"></span>#9A6A00'],
  ], 'plain');
  d.sec('Typography');
  d.table(['Style', 'Weight', 'Size / line height', 'Used for'], [
    ['displayLarge', 'Black 900', '46 / 48 sp', 'Welcome wordmark'],
    ['displayMedium', 'Black 900', '34 / 38 sp', 'Page titles, greetings'],
    ['headlineMedium', 'ExtraBold 800', '26 / 31 sp', 'Check-in headings, dialogs'],
    ['headlineSmall', 'ExtraBold 800', '21 / 26 sp', 'Blossom\'s lines, sheet titles'],
    ['titleMedium', 'ExtraBold 800', '17 / 22 sp', 'Card titles, rows'],
    ['bodyLarge / bodyMedium', 'SemiBold 600', '16 / 23 and 14 / 20 sp', 'Body copy'],
    ['labelLarge / labelSmall', 'ExtraBold 800', '16 / 20 and 12 / 16 sp', 'Buttons, captions'],
  ], 'plain');
  d.p('Font choices (Friendly = Nunito, Clean = sans-serif, Classic = serif, Typewriter = monospace, Handwritten = cursive) change the family only. Text size multiplies the system font scale; the tab bar caps growth at 1.15.');
  d.sec('Shape language');
  d.p('Cards, buttons, fields and sheets use rounded rectangles whose corners are deliberately never quite equal (for example cards: 30 / 22 / 30 / 24 dp). Badges and week dots use <code>blobPath</code>, a smooth lopsided closed curve that can drift with a phase so it appears to breathe.');
  d.sec('UI styles');
  d.table(['Style', 'Look', 'Cost'], [
    ['Flat (default)', 'Solid colours and spacing', 'Free'],
    ['Chunky', 'A solid lip under each control', '80 Dew'],
    ['Outline', 'Clear borders, fills unchanged', '80 Dew'],
    ['Soft depth', 'Gentle shadows', '80 Dew'],
    ['Liquid glass', 'Frosted see-through surfaces over a slowly drifting colourful glow', '100 Dew'],
  ], 'plain');
  d.sec('Motion tokens');
  d.table(['Token', 'Definition', 'Used for'], [
    ['EaseOut / EaseIn / EaseInOut', 'Emphasised decelerate, accelerate, standard curves', 'Entrances, exits, colour'],
    ['Durations', 'Quick 200, Standard 340, Enter 460, Exit 200, Reveal 640, Bloom 1400 ms; stagger 70 ms, max 4 items', 'Reveals, bloom'],
    ['tactile()', 'Spring damping 0.6, stiffness 520', 'Presses'],
    ['soft()', 'Spring damping 0.78, stiffness 180', 'Sizes and positions'],
    ['jelly()', 'Spring damping 0.38, stiffness 140', 'Tab highlight, levels, toggles'],
    ['fill()', 'Spring damping 0.86, stiffness 120', 'Petal fill'],
    ['glide()', 'Spring damping 0.92, stiffness 170', 'Gentle moves'],
    ['Intensity', 'Calm, Normal, Extra poppy scale the damping', 'Accessibility page'],
  ], 'plain');
  d.p('Animation principles applied to Blossom: squash and stretch (poke, hop), anticipation (the dip before the hop), follow-through (levels settle), overlapping action (petals sway out of phase), arcs, slow in and out, and secondary action (ears, blinks, drifting eyes). Reveals stagger at most four items so long lists do not feel slow.');
  d.sec('Reusable components');
  d.table(['Component', 'File', 'Purpose'], [
    ['LatelyFlower', 'components/LatelyFlower.kt', 'The signature flower; petals per area, fills, face, accessories, gestures'],
    ['FaceDrawing', 'components/FaceDrawing.kt', 'Cat, flower and Mochi faces from a FaceExpression'],
    ['MoodBlob / MoodBadge', 'components/MoodBlob.kt', 'Liquid mood vessels; picker and badges'],
    ['SkyScene', 'components/SkyScene.kt', 'Dawn / day / dusk / night sky with weather by mood'],
    ['GlassBackdrop', 'components/GlassBackdrop.kt', 'Drifting glow for Liquid glass'],
    ['Glyphs / GlyphBlob / GlyphButton', 'components/Glyphs.kt', 'About 30 drawn icons; no icon font, no emoji'],
    ['LatelyButton, LatelyCard, SettingRow, LatelySwitch', 'components/Basics.kt, Fields.kt', 'Buttons (Primary, Soft), cards, rows, switches'],
    ['SegmentedPills, ChoicePill, AreaChip', 'components/SegmentedPills.kt, Fields.kt', 'Selection controls with sliding highlight'],
    ['ColorWheel / WheelDialog', 'components/ColorWheel.kt, AddAreaForm.kt', 'Pick any colour with a distinctness check'],
    ['DaySheet, AreaDetailSheet, AddAreaForm', 'components/', 'Bottom sheets and forms'],
    ['RangeBarChart', 'components/RangeBarChart.kt', 'Bar chart with dashed aim line'],
    ['Dew / DewChip / DewAmount', 'components/Dew.kt', 'Gold coin with a drop cut out'],
    ['bouncy, reveal, rememberTick', 'components/Interactions.kt', 'Press squash, staggered reveal, haptic tick'],
    ['ShakeEffect', 'components/Shake.kt', 'Accelerometer shake, only while Today is visible'],
  ], 'plain');
  d.sec('Iconography');
  d.p('Icons are drawn on a Canvas from stroke paths (today, lately, journal, me, plus, bell, palette, leaf, shield, eye, info, chevron, pencil, spark, trash, download, close, back, heart, case, pulse, moon, home, sun, book, check and others). A <code>GlyphBlob</code> places an icon inside a lopsided coloured blob; it is used for areas, rows and keepsakes. The launcher icon is a six-petal flower with a smiling centre on a transparent adaptive background, with a themed monochrome variant.');
}
