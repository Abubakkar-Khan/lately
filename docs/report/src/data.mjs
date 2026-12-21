// Pulls facts straight from the repository so the report cannot drift from the code.
import fs from 'node:fs';
import path from 'node:path';

export const ROOT = path.resolve(import.meta.dirname, '..', '..', '..');
const SRC = path.join(ROOT, 'app', 'src');

function walk(dir, ext, out = []) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p, ext, out);
    else if (e.name.endsWith(ext)) out.push(p);
  }
  return out;
}
const lines = (p) => fs.readFileSync(p, 'utf8').split(/\r?\n/).length;

const PURPOSE = {
  'LatelyApplication.kt': 'Application class: builds database, repository, prefs, game engine; reschedules reminders.',
  'MainActivity.kt': 'Single activity: edge-to-edge, theme from session, hosts LatelyNavHost.',
  'AppPrefs.kt': 'Observable SharedPreferences store for cosmetic and game settings.',
  'GameEngine.kt': 'Joins pure game rules to the database and prefs: XP, Dew, quests, unlocks, activities.',
  'Daos.kt': 'Room DAOs and projection classes (DaySummary, DayAreaScore, DayMood).',
  'LatelyDatabase.kt': 'Room database v5, migrations 2 to 5, safe open with rebuild fallback.',
  'Entities.kt': 'Five Room entities: users, life_areas, daily_checkins, area_checkins, journal_entries.',
  'LatelyRepository.kt': 'Single data gateway: flows, transactions, export, backup, restore, reset.',
  'AreaPresets.kt': 'Suggested life areas, colour palette, icon choices, 10-area cap.',
  'BlossomSays.kt': 'Warm one-liners from mood, time of day and weekly balance.',
  'CheckInQuestions.kt': 'Default, mood-aware and custom end-of-check-in questions.',
  'ColorRules.kt': 'Redmean colour distance; keeps areas, themes and moods distinct.',
  'Dates.kt': 'Small date helpers.',
  'Game.kt': 'XP, levels, forgiving streaks, daily quests and the Shop price table.',
  'Insights.kt': 'Ranges, buckets, averages, comparisons, calendar cells, top moods.',
  'Milestones.kt': 'Keepsakes and milestone lines, worked out from totals only.',
  'Mood.kt': 'Ten moods, FaceExpression, Strength, MoodContext, journal prompts.',
  'NameValidator.kt': 'Name rules: 1 to 24 characters, limited punctuation.',
  'Models.kt': 'Session, AreaDraft, PetalData, ranges, buckets, calendar and day models.',
  'ReminderAlarms.kt': 'AlarmManager scheduling, receiver, notifications and channels.',
  'Reminders.kt': 'Reminder model, voices, sounds, store, legacy scheduler shim.',
  'CheckInFlowScreen.kt': 'Check-in overlay: mood, areas, note, saved screen, confetti.',
  'CheckInViewModel.kt': 'Check-in state machine and save.',
  'PetalFillPicker.kt': 'Drag or tap a petal to score an area 1 to 5.',
  'AddAreaForm.kt': 'Form to add an area: name, icon, colour with clash check.',
  'AreaDetailSheet.kt': 'Bottom sheet: area chart, summary and aim.',
  'Basics.kt': 'Buttons, cards, section labels, switches, text fields.',
  'ColorWheel.kt': 'HSV colour wheel with brightness slider.',
  'DaySheet.kt': 'Bottom sheet showing everything recorded on one day.',
  'Dew.kt': 'Dew coin and amount chips.',
  'FaceDrawing.kt': 'Canvas drawing of cat, flower and Mochi faces from a FaceExpression.',
  'Fields.kt': 'Setting rows, chips, pills and input fields.',
  'GlassBackdrop.kt': 'Drifting colour glow behind Liquid glass surfaces.',
  'Glyphs.kt': 'About 30 drawn icons and the blob badge.',
  'Interactions.kt': 'bouncy press feedback, reveal stagger, tick haptics.',
  'LatelyFlower.kt': 'Blossom: petals, tufts, fills, accessories, liveliness, gestures.',
  'MoodBlob.kt': 'Liquid mood badges with fill, wobble and squash.',
  'RangeBarChart.kt': 'Bar chart with optional dashed aim line.',
  'SegmentedPills.kt': 'Sliding segmented control.',
  'Shake.kt': 'Accelerometer shake detector (Today tab only).',
  'SkyScene.kt': 'Time-of-day and mood-aware sky behind Blossom.',
  'JournalScreens.kt': 'Journal list, composer and detail pages.',
  'JournalViewModels.kt': 'Journal list and composer ViewModels, 700 ms autosave.',
  'LatelyInsightsScreen.kt': 'Lately tab: range pills, flower, insights, moods, calendar teaser, keepsakes, areas, notes.',
  'LatelyViewModel.kt': 'Combines range data into one UI state.',
  'MoodCalendarScreen.kt': 'Month grid and year view of mood faces.',
  'MoodCalendarViewModel.kt': 'Month and year state for the calendar.',
  'BottomNavBar.kt': 'Floating five-slot bar with jelly highlight and raised plus.',
  'LatelyNavHost.kt': 'Session switch, pager, overlay stack, Back handling.',
  'QuickCreateSheet.kt': 'The plus sheet: Check in or Write.',
  'Screen.kt': 'MainTab enum, Route encoding, LocalTabActive.',
  'OnboardingScreens.kt': 'Six-step first-run flow.',
  'LookEditor.kt': 'Look and Blossom editor: character, shape, fill, colours, themes, styles, fonts.',
  'ProfileScreen.kt': 'You hub and the Look, Areas, Privacy, Accessibility and About pages.',
  'ProfileViewModel.kt': 'Profile and settings actions: look, areas, export, backup, restore, start over.',
  'QuestionsScreen.kt': 'Turn Blossom questions on or off and add your own.',
  'RemindersScreen.kt': 'Reminder list, editor, voice, sound, snooze, quiet hours.',
  'ShopScreen.kt': 'Dew balance, locked items by section, buy dialog, options.',
  'ThemeBuilder.kt': 'Custom theme builder with contrast and distinctness checks.',
  'Color.kt': 'LatelyPalette, 20 named palettes, accents, face colours, custom palettes.',
  'FlowerLook.kt': 'FlowerLook model and enums: kind, shape, fill, face, accessory, colour.',
  'Motion.kt': 'Motion tokens: easings, durations, springs, intensity.',
  'PetalSchemes.kt': 'Petal colour schemes: Natural, One colour, Neon, Coffee, Pop art and more.',
  'Shapes.kt': 'Card, sheet, button and field shapes; blobPath generator.',
  'Theme.kt': 'LatelyTheme: palette, UI style, font, scale and motion locals.',
  'Type.kt': 'Nunito type scale.',
  'UiStyle.kt': 'Flat, Chunky, Outline, Soft depth, Liquid glass surfaces; font choices.',
  'GameCard.kt': 'Level badge, streak, XP bar, quests with Claim, level-up dialog.',
  'LittleThings.kt': 'Four daily activities: gift, pet, one good thing, bubbles.',
  'PlayGames.kt': 'Petal catch, Mood memory and Zen garden.',
  'TodayScreen.kt': 'Today tab: sky, Blossom, check-in button, game cards, week strip.',
  'TodayViewModel.kt': 'Today state: petals, mood, line, week dots.',
  'QuickMoodWidget.kt': 'Home-screen widget: ten mood pills that save a check-in.',
};

export function inventory() {
  const base = path.join(SRC, 'main', 'java', 'com', 'lately', 'app');
  const files = walk(base, '.kt').map((p) => {
    const rel = path.relative(base, p).replace(/\\/g, '/');
    const name = path.basename(p);
    return { rel, name, lines: lines(p), purpose: PURPOSE[name] || '' };
  });
  files.sort((a, b) => a.rel.localeCompare(b.rel));
  return files;
}

export function testInventory() {
  const dir = path.join(SRC, 'test');
  return walk(dir, '.kt').map((p) => {
    const txt = fs.readFileSync(p, 'utf8');
    const names = [...txt.matchAll(/@Test\s+fun\s+(\w+)|@Test\s*\r?\n\s*fun\s+(\w+)/g)].map((m) => m[1] || m[2]);
    const all = [...txt.matchAll(/fun\s+(\w+)\s*\(\)/g)].map((m) => m[1]);
    return { name: path.basename(p), names: names.length ? names : all, lines: lines(p) };
  });
}

// Palettes parsed from Color.kt (with .copy() inheritance).
export function palettes() {
  const txt = fs.readFileSync(path.join(SRC, 'main', 'java', 'com', 'lately', 'app', 'ui', 'theme', 'Color.kt'), 'utf8');
  const out = {};
  const re = /val (\w+)Palette = (LatelyPalette\(|(\w+)Palette\.copy\()([\s\S]*?)\n\)/g;
  let m;
  while ((m = re.exec(txt))) {
    const [, name, , parent, body] = m;
    const o = parent ? { ...out[parent.toLowerCase()] } : {};
    for (const f of ['bg', 'surface', 'surfaceHigh', 'ink', 'inkSoft', 'line', 'accent', 'onAccent']) {
      const mm = new RegExp('\\b' + f + ' = Color\\(0xFF([0-9A-Fa-f]{6})\\)').exec(body);
      if (mm) o[f] = '#' + mm[1].toUpperCase();
    }
    o.dark = parent ? out[parent.toLowerCase()].dark : /isDark = true/.test(body);
    out[name.toLowerCase()] = o;
  }
  return out;
}

export const THEME_OPTIONS = [
  ['black', 'Black'], ['amoled', 'AMOLED'], ['dusk', 'Dusk'], ['ocean', 'Ocean'], ['forest', 'Forest'], ['berry', 'Berry'],
  ['coffee', 'Coffee'], ['sunset', 'Sunset'], ['glass', 'Glass'], ['neon', 'Neon'], ['spider', 'Spider'], ['noir', 'Noir'],
  ['contrast', 'High contrast'], ['light', 'Light'], ['sand', 'Sand'], ['sky', 'Sky'], ['mint', 'Mint'], ['paper', 'Paper'],
  ['pastel', 'Pastel'], ['pop', 'Pop art'],
];

export function stats() {
  const inv = inventory();
  const tests = testInventory();
  return {
    files: inv.length,
    loc: inv.reduce((a, f) => a + f.lines, 0),
    testFiles: tests.length,
    tests: tests.reduce((a, t) => a + t.names.length, 0),
  };
}
