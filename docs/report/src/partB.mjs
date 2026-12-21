import S from './screens.mjs';
import { inventory, testInventory } from './data.mjs';
import { MOODS, flower, moodBlob, AREAS, mood } from './wire.mjs';

const callouts = (rows) => `<table class="t plain"><thead><tr><th style="width:22mm">Screen</th><th style="width:7mm">#</th><th style="width:34mm">Element</th><th>Behaviour</th></tr></thead><tbody>${rows.map(([s, n, e, b]) => `<tr><td>${s}</td><td><b style="color:#E8573D">${n}</b></td><td>${e}</td><td>${b}</td></tr>`).join('')}</tbody></table>`;
const SC = 0.62;
const SM = 0.5;

export function partB(d) {
  const CO = (rows) => d.add(callouts(rows));
  // ===================== 9 =====================
  d.ch('Navigation and app shell');
  d.lead('Four tabs live in one horizontal pager. Everything else (check-in, mood calendar, journal edit and view) opens full-screen over the tabs from a small, saveable stack.');
  d.fig('nav', 'Complete navigation map. Pink nodes are full-screen overlays; green nodes are tabs.', 'tall');
  d.sec('Pager and tabs');
  d.ul([
    '<b>All four tabs stay composed.</b> Neighbours are prepared first (<code>beyondViewportPageCount = 1</code>), then after 900 ms two, then after a further 700 ms all four. Launch stays quick, swiping is smooth, scroll positions persist and Blossom blooms only once per launch.',
    '<b>Pages shrink slightly as they slide away</b> (scale 1.0 to 0.95, no alpha, because a full-page fade needs an offscreen layer).',
    '<b>Hidden tabs do not animate or answer Back.</b> <code>LocalTabActive</code> is true only for the tab on screen.',
    '<b>Today also stays the home page.</b> On any other tab, Back animates the pager to Today first.',
  ]);
  d.sec('Bottom bar');
  d.p('A floating, rounded bar with five equal slots: Today, Lately, a raised <b>+</b>, Journal, You. The accent pill is placed from <code>pagerState.currentPage + currentPageOffsetFraction</code> while <i>placing</i>, not during composition, so swiping never recomposes the bar. The pill stretches like jelly between slots (scaleX up to 1.35). The chosen icon hops up and wobbles to a stop. The plus sits in a ring of page colour and spins a quarter turn when tapped. Text growth is capped at 1.15 so labels never clip.');
  d.sec('Overlay stack');
  d.p('Routes are encoded as strings (<code>checkin</code>, <code>mood-calendar</code>, <code>journal-edit:id</code>, <code>journal-view:id</code>) with a <code>#n</code> suffix so a second copy of the same page gets its own ViewModel. The stack survives rotation through <code>rememberSaveable</code>. Overlays enter with fade, an upward slide of one eighth and a scale from 0.94; they leave with a fade and downward slide.');
  d.fig('overlay', 'Back-button resolution.', 'short');
  d.table(['Route', 'Opened from', 'ViewModel (key)'], [
    ['<code>CheckIn</code>', 'Today button, plus sheet', '<code>CheckInViewModel</code> keyed by route string'],
    ['<code>MoodCalendar</code>', 'Lately tab card', '<code>MoodCalendarViewModel</code>'],
    ['<code>JournalEdit(id)</code> (0 = new)', 'Journal pencil, plus sheet, detail Edit', '<code>JournalComposerViewModel(id)</code> keyed'],
    ['<code>JournalView(id)</code>', 'Journal entry card', 'Shared <code>JournalViewModel</code>'],
  ], 'plain');
  d.p('When a check-in is saved and then closed, <code>saves</code> increments and the pager jumps to Today so the flower hops as the overlay slides away.');

  // ===================== 10 =====================
  d.ch('Screen-by-screen guide');
  d.p('Every screen, sheet and dialog in the app is listed below with the section where it is documented. Wireframes show the default Black theme. Red numbered markers connect the picture to the description.');
  d.sec('Screen inventory');
  d.table(['ID', 'Screen', 'Type', 'Reached from', 'Section'], [
    ['A1', 'Blank frame', 'Launch', 'Process start (Loading)', '10.2'],
    ['A2', 'Welcome, Name, Areas, Look, Reminder, Privacy', 'Onboarding (6)', 'First launch or after Start over', '10.2'],
    ['T1', 'Today', 'Tab', 'Tab bar, swipe', '10.3'],
    ['T2', 'Today: game card, Little things, Play, This week', 'Tab (scrolled)', 'Scroll Today', '10.3'],
    ['T3', 'Gift, One good thing, Bubbles, Level-up dialogs', 'Dialogs', 'Today cards', '10.3'],
    ['T4', 'Petal catch, Mood memory, Zen garden', 'Full-screen games', 'Play card', '10.3'],
    ['C1', 'Check-in: Mood, Strength and context, Areas, Note, Saved', 'Overlay', 'Today button, plus sheet', '10.4'],
    ['L1', 'Lately (insights)', 'Tab', 'Tab bar', '10.5'],
    ['L2', 'Area detail sheet, Custom range dialog', 'Sheet, dialog', 'Petal or area row; Custom pill', '10.5'],
    ['L3', 'Mood calendar: Month, Year; Day sheet', 'Overlay, sheet', 'Lately card', '10.6'],
    ['J1', 'Journal list (and empty state)', 'Tab', 'Tab bar', '10.7'],
    ['J2', 'Journal composer, Journal detail, Delete confirm', 'Overlay, dialog', 'Pencil, plus sheet, card', '10.7'],
    ['Y1', 'You hub', 'Tab', 'Tab bar', '10.8'],
    ['Y2', 'Look and Blossom, Theme builder', 'You page, dialog', 'You hub', '10.8'],
    ['Y3', 'Check-in questions', 'You page', 'You hub', '10.8'],
    ['Y4', 'Blossom shop, Buy dialog', 'You page, dialog', 'You hub', '10.8'],
    ['Y5', 'Reminders and Reminder editor', 'You page, dialog', 'You hub', '10.8'],
    ['Y6', 'Your areas (add form, colour wheel, remove confirm)', 'You page', 'You hub', '10.8'],
    ['Y7', 'Privacy and data (confirm dialogs)', 'You page', 'You hub', '10.8'],
    ['Y8', 'Accessibility', 'You page', 'You hub', '10.8'],
    ['Y9', 'About', 'You page', 'You hub', '10.8'],
    ['Q1', 'Quick create sheet', 'Sheet', 'Plus button', '10.9'],
    ['W1', 'Home-screen widget', 'App widget', 'Launcher', '10.10'],
    ['N1', 'Reminder notification', 'System notification', 'AlarmManager', '10.10'],
  ], 'plain');

  // ---- 10.2
  d.sec('Launch and onboarding');
  d.p('While the profile row loads, <code>LatelyNavHost</code> shows a blank frame in the cached theme colour so there is no flash. A person with no profile (or one whose <code>isOnboarded</code> is false) sees six steps with a pill progress indicator. The theme and Blossom\'s look apply <b>live</b> while choosing. Everything chosen can be changed later in You.');
  d.strip([[S.onbWelcome({ scale: 0.53 }), 'Welcome', 'a seed drops and blooms'], [S.onbName({ scale: 0.53 }), 'Name', 'validated'], [S.onbAreas({ scale: 0.53 }), 'Areas', 'petals preview']]);
  d.strip([[S.onbLook({ scale: 0.53 }), 'Look', 'live theme + Blossom'], [S.onbReminder({ scale: 0.53 }), 'Reminder', 'optional'], [S.onbPrivacy({ scale: 0.53 }), 'Privacy', '"Yours alone"']]);
  CO([
    ['Welcome', 1, 'Get started', 'Wordmark "Lately" and a seed-drop intro that blooms into Blossom. Moves to the name step.'],
    ['Name', 1, 'Name field', '"What should we call you?" Validated by <code>NameValidator</code>: empty gives "Add a name to continue.", over 24 gives "Keep it under 24 characters.", other symbols give "Use letters and numbers only." The error shows after the first attempt.'],
    ['Areas', 1, 'Area chips', 'Five areas preselected (Work, Health, Relationships, Learning, Rest). Other presets are Family, Fun and Spirituality. The small flower previews the petals.'],
    ['Areas', 2, 'Add your own', 'Opens <code>AddAreaForm</code>; names and colours must be unique. Up to 10 areas.'],
    ['Look', 1, 'Blossom preview', 'Updates instantly.'],
    ['Look', 2, 'Theme tiles', 'Choose Auto, a named theme or a custom theme; accent is also offered.'],
    ['Look', 3, 'Character and shape', 'Cat, Flower, Mochi (Mochi is a shop item), petal shape, eyes, face colour, hats.'],
    ['Reminder', 1, 'Period list', 'None, Morning (08:30), Afternoon (13:30), Evening (20:30) or Custom time. Creates the "main" reminder.'],
    ['Privacy', 1, 'Three promises', 'Stays on this phone; not a medical tool; export or delete any time.'],
    ['Privacy', 2, 'Start', '<code>createProfile(user, areas)</code> in one transaction, then the reminder is scheduled and the app opens on Today.'],
  ]);
  d.fig('onboarding', 'Onboarding flow.', 'short');
  d.add('<p class="src">Source: <code>ui/onboarding/OnboardingScreens.kt</code> (495 lines). Step state is saved with <code>rememberSaveable</code> so rotation does not lose progress.</p>');

  // ---- 10.3
  d.sec('Today');
  d.screen({
    title: 'Today (T1)',
    ph: S.today({ scale: SC }),
    desc: 'The home tab. A sky scene sits at the top; Blossom sits in front of it and reacts to the day. Pull the page past the top and Blossom stretches; shake the phone and it gets dizzy; hold its face for two seconds and it purrs.',
    legend: [
      '<b>Dew chip.</b> Shown when the game layer is on. Counts up when Dew changes.',
      '<b>Blossom.</b> One petal per life area, filled by that area\'s score today. Tap a petal to open its area sheet. Petal fill and face come from the check-in; with no check-in the face reflects the average and never frowns.',
      '<b>Mood badge and line.</b> "Feeling happy, medium" once a mood is saved.',
      '<b>Blossom says.</b> One short line from <code>BlossomSays</code>, cross-fading when it changes.',
      '<b>Check-in button.</b> Primary "Check in" (with plus) before today\'s check-in; Soft "Update today" afterwards.',
    ],
    meta: [['Source', '<code>ui/today/TodayScreen.kt</code>, <code>TodayViewModel.kt</code>'], ['Empty state', 'No areas: "Your flower is waiting. Add a part of life in You to grow your first petal."'], ['Greeting', 'Morning 05 to 11, Hey 12 to 16, Evening 17 to 21, Still up otherwise'], ['Sky', 'Optional (You, Look). Weather follows mood: rain when sad or tired, twinkles when happy, wind when tense, stars at night']],
  });
  d.screen({
    title: 'Today, scrolled: game card, Little things, Play, This week (T2)',
    ph: S.todayScroll({ scale: SC }),
    desc: 'Below the button, four cards. The three game cards are hidden when the game layer is switched off in the shop.',
    legend: [
      '<b>Game card.</b> Level badge, title (for example Seedling), XP, forgiving streak pill, XP bar to the next level, and three daily quests. A finished quest shows a green Claim button; claimed quests say "Claimed". A level-up dialog shows once per level.',
      '<b>Little things.</b> Daily gift, Pet Blossom, One good thing, Pop the bubbles. Done items show "Done".',
      '<b>Play.</b> Three mini-games with the Dew reward; "Played today" once taken.',
      '<b>This week.</b> Seven blobs, M to S. Checked-in days pop in with a stagger and are tinted by that day\'s average (alpha 0.4 to 1.0). The card opens Lately.',
    ],
    meta: [['Source', '<code>GameCard.kt</code>, <code>LittleThings.kt</code>, <code>PlayGames.kt</code>, <code>TodayScreen.kt</code>'], ['State', '<code>GameEngine.state</code> flow combines day summaries, journal dates, areas, counts and prefs']],
  });
  d.p('<b>Other Today states.</b> Late at night (23:00 to 05:00) with no check-in, Blossom sleeps with drifting "z" and says "Shh, Blossom is asleep. A tiny check-in, then rest?" The Little things open small dialogs, and a level-up shows a celebratory dialog.');
  d.strip([
    [S.todaySleepy({ scale: 0.5 }), 'Sleepy Blossom', 'late night, not checked in'],
    [S.littleGift({ scale: 0.5 }), 'Daily gift dialog', '5 to 15 Dew'],
    [S.goodThing({ scale: 0.5 }), 'One good thing', 'saved to the journal'],
    [S.levelUp({ scale: 0.5 }), 'Level-up dialog', 'once per level'],
  ]);
  d.h3('Mini-games (T4)');
  d.p('Three gentle games, each with a "No losing" tone. A reward is taken once per day; replays are free.');
  d.strip([[S.gamePetal({ scale: 0.53 }), 'Petal catch', 'slide the bowl'], [S.gameMemory({ scale: 0.53 }), 'Mood memory', '12 cards, 6 moods'], [S.gameZen({ scale: 0.53 }), 'Zen garden', 'plant 5, rake sand']]);
  CO([
    ['Petal catch', 1, 'Bowl', 'Follows the finger horizontally. Petals fall for a fixed time; reward is 2 Dew plus one per three caught, capped at 10. "Missing is fine."'],
    ['Mood memory', 1, 'Card grid', 'Cards flip with a 180 degree rotation. Matching pairs stay up. The reward shrinks only a little with more tries (Sharp eyes!).'],
    ['Zen garden', 1, 'Sand', 'Drag to rake lines, tap to plant five flowers coloured by the area palette. Reward 6 Dew.'],
  ]);

  // ---- 10.4
  d.sec('Check-in flow');
  d.p('A full-screen overlay with a progress bar and a Close button. Steps: Mood (0), one page per area (1 to N), Note (N+1), Saved (N+2). A mood alone is a complete check-in, so <b>Save now</b> is offered on the first step. If a check-in already exists today, it is loaded for editing and "Update today" replaces it.');
  d.fig('checkinState', 'Check-in step machine.', 'mid');
  d.strip([[S.ckMood({ scale: 0.53 }), '1. Mood', 'ten drawn faces'], [S.ckStrength({ scale: 0.53 }), '2. Strength, context', 'optional'], [S.ckArea({ scale: 0.53 }), '3. Area page', 'one per area']]);
  d.strip([[S.ckNote({ scale: 0.53 }), '4. Note', 'optional, 500 chars'], [S.ckDone({ scale: 0.53 }), '5. Saved', 'confetti + milestone']]);
  CO([
    ['Mood', 1, 'Blossom (left)', 'Face morphs between the ten expressions as moods are tapped (spring-blended).'],
    ['Mood', 2, 'Mood grid', 'Ten drawn liquid faces. Holding one pops it like a sticker. Tapping the picked mood again clears it.'],
    ['Strength', 1, 'Strength pills', 'Gentle, Medium, Strong (1 to 3), default Medium.'],
    ['Strength', 2, 'Context chips', 'Study, Friends, Rest, Work, Health, Something else. Multiple allowed. Cleared if the mood is cleared.'],
    ['Strength', 3, 'Save now / Next', 'Save now finishes right here. Next continues to areas.'],
    ['Area', 1, 'Petal picker', 'Drag vertically to fill the petal, or tap 1 to 5. The petal glides to the nearest step with the "fill" spring and a haptic tick if enabled.'],
    ['Area', 2, 'Score buttons', 'Labels: Hardly any, A little, Some, A lot, All in. Before a choice: "Drag the petal to fill it".'],
    ['Note', 1, 'Question', 'A mood-aware prompt from <code>CheckInQuestions.pick</code>.'],
    ['Note', 2, 'Text box', 'Up to 500 characters; counter shown. "Optional. Stays on this phone."'],
    ['Note', 3, 'Save check-in', 'Disabled and labelled "Saving" while the transaction runs.'],
    ['Saved', 1, 'Headline', 'Random from: Nailed it!, Saved!, Look at you!, Done and dusted!, Blossom approves!'],
    ['Saved', 2, 'Milestone line', 'Only on exactly 1, 7, 30 or 100 check-ins. At 100 Blossom wears a crown.'],
  ]);
  d.fig('checkinSeq', 'What happens from tap to a happier Blossom.', 'tall');
  d.fig('petalFill', 'Petal fill picker.', 'short');
  d.add('<p class="src">Source: <code>ui/checkin/CheckInFlowScreen.kt</code> (578 lines), <code>CheckInViewModel.kt</code>, <code>PetalFillPicker.kt</code>; saving via <code>LatelyRepository.saveCheckIn</code> and <code>CheckInDao.replaceCheckIn</code>.</p>');

  // ---- 10.5
  d.sec('Lately (insights)');
  d.screen({
    title: 'Lately tab (L1)',
    ph: S.lately({ scale: SC }),
    desc: 'The reflective view. Choose a range, see the flower for that range, and read a few descriptive observations. Nothing is scored or diagnosed.',
    legend: [
      '<b>Range pills.</b> Week, Month, Year, Custom. Custom opens a date range picker limited to days up to today, with the first check-in date as a hint.',
      '<b>Range flower.</b> Petals show each area\'s average over the range; face from the overall average.',
      '<b>Insight cards.</b> Up to three: Most of your time, Room for more, On the rise or Shifting.',
      '<b>Moods card.</b> Up to four most frequent moods with day counts.',
    ],
    meta: [['Header text', '"Mon 15 Dec to Sun 21 Dec, 5 check-ins"'], ['Empty state', '"Nothing here yet. Check-ins in this range will fill your flower."'], ['Source', '<code>LatelyInsightsScreen.kt</code>, <code>LatelyViewModel.kt</code>']],
  });
  d.screen({
    title: 'Lately, further down',
    ph: S.lately2({ scale: SC }),
    desc: 'Below the insights the tab offers a way into the calendar, collected keepsakes, per-area detail and recent notes.',
    legend: [
      '<b>Mood calendar teaser.</b> Seven faces of the last week and a chevron; opens the Mood calendar overlay.',
      '<b>Keepsakes.</b> Warm cards for milestones earned (first hello, a good week, ...). Never ranked.',
      '<b>By area.</b> One row per area with average and mini bars. Tap to open the area sheet.',
    ],
    meta: [['Notes', 'Up to 20 recent check-in notes in range, newest first, with date headings'], ['Chart buckets', 'Days up to 31, weeks up to 120 days, then months']],
  });
  d.screen({
    title: 'Area detail sheet (L2)',
    ph: S.areaSheet({ scale: SC }),
    desc: 'Opens from a petal (Today or Lately) or an area row. It shows a chart for the current range, a plain summary and an optional aim.',
    legend: [
      '<b>Chart.</b> One bar per bucket (days for a week). A dashed line marks the aim if set.',
      '<b>Aim selector.</b> 0 (none) or 1 to 5. Saved through <code>setAreaGoal</code> (clamped to 0..5). The summary becomes "Right around your aim of 3" and similar.',
    ],
    meta: [['Source', '<code>components/AreaDetailSheet.kt</code>, <code>RangeBarChart.kt</code>, <code>Insights.areaDetail / goalNote</code>']],
  });

  // ---- 10.6
  d.sec('Mood calendar');
  d.p('A dedicated overlay opened from Lately. The top bar has a back arrow and the title "Mood calendar". A Month / Year switch sits under the month name.');
  d.screen({
    title: 'Month view (L3)',
    ph: S.moodMonth({ scale: SC }),
    desc: 'A seven-column grid for the chosen month. Each checked-in day shows a little face in the mood\'s colour; a check-in without a mood shows a tinted day; today is ringed.',
    legend: ['<b>Month header.</b> Previous and next month buttons ("Previous month").', '<b>Day grid.</b> Tap any day to open its sheet. Day cells carry text descriptions for screen readers.', '<b>Summary.</b> For example "Mostly calm this month".'],
    meta: [['Hint text', '"Tap a day to see it. A face is the mood you picked; a colored day without one is a check-in."'], ['Source', '<code>MoodCalendarScreen.kt</code>, <code>MoodCalendarViewModel.kt</code>, <code>Insights.calendarDays</code>']],
  });
  d.strip([[S.moodYear({ scale: 0.55 }), 'Year view', '12 mini months; tap one to open it'], [S.daySheet({ scale: 0.55 }), 'Day sheet', 'mood, context, scores, note']]);
  CO([
    ['Year', 1, 'Mini months', 'Coloured dots in the mood colour, with previous and next year buttons.'],
    ['Day sheet', 1, 'Context chips', 'Shown only if the check-in has a mood.'],
    ['Day sheet', 2, 'Area scores', 'Each scored area with "N of 5". Without a mood and scores the sheet says "A quiet check-in."'],
    ['Day sheet', 3, 'Note', 'The check-in note, if any.'],
  ]);

  // ---- 10.7
  d.sec('Journal');
  d.screen({
    title: 'Journal list (J1)',
    ph: S.journalList({ scale: SC }),
    desc: 'Entries and drafts, newest first. Each card shows date and time, the mood badge, the prompt in italics if one was used and the first lines of text. Drafts are dashed and labelled "Draft".',
    legend: ['<b>Write button.</b> Opens the composer for a new entry (accessible name "Write a new entry").', '<b>Entry cards.</b> Tap to open the detail page.'],
    meta: [['Empty state', 'See next figure: "Nothing written yet. A few lines is plenty. Your words stay on this phone." with a "Write something" button'], ['Source', '<code>JournalScreens.kt</code>, <code>JournalViewModels.kt</code>']],
  });
  d.strip([[S.journalEmpty({ scale: 0.5 }), 'Empty state', ''], [S.journalCompose({ scale: 0.5 }), 'Composer', 'autosave + prompts'], [S.journalDetail({ scale: 0.5 }), 'Detail + delete', 'confirmed']]);
  CO([
    ['Composer', 1, 'Spark button', 'Toggles the "Need a nudge?" prompt cards (accessible name "Show writing prompts").'],
    ['Composer', 2, 'Prompt cards', 'Prompts for the chosen mood come first (<code>promptsFor(mood)</code>), then eight general ones.'],
    ['Composer', 3, 'Chosen prompt', 'A chip with a close button ("Remove prompt").'],
    ['Composer', 4, 'Mood tags', 'Optional. Tagging a mood reorders prompts.'],
  ]);
  d.ul([
    '<b>Autosave:</b> 700 ms after typing stops. A new entry stays a draft until Save; leaving with text keeps the draft, leaving empty removes it. Status line: "Saved automatically as you write." Placeholder: "Write whatever is here. No one is grading it."',
    '<b>Detail page:</b> Edit and Delete in the top bar. Delete asks "Delete this entry? It will be gone for good." with Cancel and Delete.',
    '<b>Counts:</b> only finished entries earn XP and appear in exports.',
  ]);

  // ---- 10.8
  d.sec('You: hub and settings pages');
  d.screen({
    title: 'You hub (Y1)',
    ph: S.you({ scale: SC }),
    desc: 'Eight rows. Selecting one slides in a page inside the tab (not a separate route); tapping the You tab again resets to the hub.',
    legend: ['<b>Row list.</b> Reminders shows a live summary, for example "Daily at 20:30". Each row has a drawn glyph blob in its own colour.'],
    meta: [['Header', '"You" and "Stored only on this phone"'], ['Source', '<code>ProfileScreen.kt</code> (597 lines), <code>ProfileViewModel.kt</code>']],
  });
  d.screen({
    title: 'Look and Blossom (Y2)',
    ph: S.look({ scale: SC }),
    desc: 'A live preview of Blossom and every appearance option. A whole look is saved as one write.',
    legend: [
      '<b>Live preview.</b> Shows the chosen character, hat, shape, fill and colours.',
      '<b>Character.</b> Cat, Flower or Mochi (a round bunny-kitten with floppy ears and whiskers).',
      '<b>Theme tiles.</b> 20 named themes plus Auto and "My themes" (custom). A shop-locked theme shows a price pill.',
      '<b>Button style.</b> Flat, Chunky, Outline, Soft depth, Liquid glass.',
    ],
    meta: [['Also here', 'Eyes (Classic, Sparkle, Dots, Chill), face colour (10 plus any), petal fill, petal colour schemes, accent colours (including any colour), hats, fonts, sky switch ("Sky behind Blossom")'], ['Theme builder', 'Dialog "Make your own theme" with Background, Text and Accent colour slots, a live preview and contrast checks'], ['Source', '<code>LookEditor.kt</code>, <code>ThemeBuilder.kt</code>']],
  });
  d.screen({
    title: 'Blossom shop (Y4)',
    ph: S.shop({ scale: SC }),
    desc: 'All locked items by section with prices. Owned or free items show an outline. Two switches control the game layer.',
    legend: ['<b>Balance card.</b> The Dew coin and the amount, for example "120 Dew".', '<b>Item tiles.</b> A small preview with the hat or shape applied, name and price. Tapping a locked tile opens the buy dialog.', '<b>Options.</b> "Show levels and Dew" and "Unlock everything".'],
    meta: [['Sections', 'Characters, Hats and extras, Petal shapes, Petal fills, Petal colors, Themes, Button styles, Fonts'], ['Source', '<code>ShopScreen.kt</code>, <code>GameEngine.buy</code>']],
  });
  d.strip([[S.buyDialog({ scale: 0.55 }), 'Buy dialog', 'price, balance before and after'], [S.questions({ scale: 0.55 }), 'Check-in questions (Y3)', 'toggle, add your own'], [S.areasForm({ scale: 0.55 }), 'Add an area (Y6)', 'icon, colour wheel']]);
  CO([
    ['Buy dialog', 1, 'Price row', 'Price, "You have" and the balance after buying.'],
    ['Buy dialog', 2, 'Unlock', 'Calls <code>buy(id, dew)</code>; success shows "Unlocked! X is yours. Find it in Look and Blossom."'],
    ['Questions', 1, 'Master switch', 'Turns Blossom\'s end-of-check-in question on or off.'],
    ['Questions', 2, 'Your questions', 'Added with the text box; trash to delete. Defaults can be toggled one by one.'],
    ['Add area', 1, 'Name', 'Placeholder "Name it, like Prayer or Gym". Duplicate: "You already have that one."'],
    ['Add area', 2, 'Icon', 'Nine choices: heart, pulse, book, case, leaf, moon, home, spark, sun.'],
    ['Add area', 3, 'Colour', 'Swatches plus a wheel. Too close to another colour: "Too close to a color you already use. Nudge the hue or brightness."; free: "Looks distinct. Nice."'],
  ]);
  d.screen({
    title: 'Reminders (Y5)',
    ph: S.reminders({ scale: SC }),
    desc: 'A list of reminders plus global notification settings.',
    legend: ['<b>Reminder cards.</b> Label, a plain sentence ("Every day at 20:30", "Every 3 hours, 09:00 to 18:00"), and an on/off switch. Tap to edit.', '<b>Voice.</b> Cheerful, Calm, Sassy, Poetic: how Blossom talks in the notification.', '<b>Sound.</b> Pop, Chime, Bubble, Sparkle (generated tones), Phone default, Silent. Tapping a sound previews it.'],
    meta: [['Empty state', '"No reminders yet. Pick a quick one below, or make your own." with Quick add shortcuts'], ['Source', '<code>RemindersScreen.kt</code> (342 lines)']],
  });
  d.screen({
    title: 'Reminders: rules and editor',
    ph: S.reminders2({ scale: SC }),
    desc: 'The lower part of the page holds behaviour rules; the editor is a dialog.',
    legend: ['<b>Quiet hours.</b> A start and end time (default 22:00 to 07:30); reminders inside are skipped.', '<b>Skip if already checked in.</b> No nudge on a day that is done (default on).', '<b>Private notifications.</b> Only "Lately / Something is waiting for you", hidden on the lock screen.', '<b>Allow exact times.</b> Shortcut to the system setting; without it reminders can be a few minutes late.', '<b>Editor.</b> Once a day or every N hours between a start and "Until" time, on chosen weekdays.'],
    meta: [['Notification permission', 'Requested from this page on Android 13 and newer'], ['Snooze', '5, 10, 15 or 30 minutes (default 15)']],
  });
  d.screen({
    title: 'Your areas (Y6)',
    ph: S.areas({ scale: SC }),
    desc: 'The list of life areas. Each is one petal. Removing an area deletes its petal and its past scores, after a confirmation.',
    legend: ['<b>Area rows.</b> Tap the badge to change its colour with the wheel; the trash button removes the area.', '<b>Add an area.</b> Expands the form shown above; hidden at the 10-area limit.'],
    meta: [['Remove dialog', '"Remove Rest? Its petal and its past scores will be deleted."'], ['Source', '<code>ProfileScreen.kt</code> AreasPage, <code>AddAreaForm.kt</code>']],
  });
  d.screen({
    title: 'Privacy and data (Y7)',
    ph: S.privacy({ scale: SC }),
    desc: 'The only page where data leaves or enters the app, always through a system file picker.',
    legend: ['<b>Promise card.</b> "Everything you write, score and save stays on this phone. There is no account, no sync and no tracking. Backups follow your Android settings."', '<b>Export / Back up / Restore.</b> Create-document and open-document pickers. Status text changes to "Saved." or "That did not work. Try again."', '<b>Clear check-ins / Clear journal.</b> Confirmed. Areas remain.', '<b>Start over.</b> "Delete everything" removes the profile, areas, check-ins, journal, reminders and app settings and returns to onboarding.'],
    meta: [['Files', '<code>lately-export-YYYY-MM-DD.json</code>, <code>lately-backup-YYYY-MM-DD.json</code>'], ['Source', '<code>ProfileScreen.kt</code> PrivacyPage']],
  });
  d.screen({
    title: 'Accessibility (Y8)',
    ph: S.access({ scale: SC }),
    desc: 'Text size, motion intensity and two switches. Changes apply immediately so the person can try them before leaving.',
    legend: ['<b>Text size.</b> Default, Large (1.15), Larger (1.3), Largest (1.5), multiplying the system font scale. A sample card previews it.', '<b>Motion.</b> Calm, Normal, Extra poppy: changes spring damping.', '<b>Reduce motion.</b> Turns off sway, sparkles, sky motion and the shake effect. Also follows the system animation scale.', '<b>Haptics.</b> Soft taps on presses and petal fills. Off by default.'],
    meta: [['Source', '<code>ProfileScreen.kt</code> AccessibilityPage']],
  });
  d.screen({
    title: 'About (Y9)',
    ph: S.about({ scale: SC }),
    desc: 'Version, the three authors and a short note on limits.',
    legend: ['<b>Authors.</b> Abubakkar Khan, Areeb Khan and Abdul Wasay, each as a coloured blob with an initial.', '<b>Good to know.</b> "Lately describes patterns in what you share. It is not a medical tool and it never judges. If things feel heavy, talking to someone you trust can help."'],
    meta: [['Version', 'Read from the package info at runtime ("Lately 2.0")'], ['Source', '<code>ProfileScreen.kt</code> AboutPage']],
  });

  // ---- 10.9
  d.sec('Quick create sheet');
  d.screen({
    title: 'Plus sheet (Q1)',
    ph: S.quick({ scale: SC }),
    desc: 'The round plus on the bar opens a bottom sheet titled "Start something". It is the same from every tab.',
    legend: ['<b>Check in.</b> "How you feel and where your time went." Opens the check-in overlay.', '<b>Write.</b> "A journal entry, with or without a prompt." Opens a new journal composer.'],
    meta: [['Source', '<code>QuickCreateSheet.kt</code>']],
  });

  // ---- 10.10
  d.sec('Widget and notification');
  d.p('Two surfaces outside the app. The widget saves a mood-only check-in without opening the app; the notification brings a person back at a time they chose.');
  d.strip([[S.widget({ scale: 0.6 }), 'Home-screen widget', 'ten mood pills'], [S.notif({ scale: 0.6 }), 'Reminder notifications', 'voice text and private text']]);
  CO([
    ['Widget', 1, 'Mood pills', 'Title "How are you feeling?", sub "Tap one. Blossom does the rest." Tapping a pill saves a mood-only check-in (strength Medium). If today already has a check-in the app opens instead, so nothing is overwritten. The title confirms: "Saved. Nice one." or "Already checked in today." It follows the phone\'s light or dark mode.'],
    ['Notification', 1, 'Voice text', 'One of four lines for the chosen voice, picked by day and hour. Actions: Check in and "Snooze N min".'],
    ['Notification', 2, 'Private text', 'Title "Lately", body "Something is waiting for you." and secret lock-screen visibility.'],
  ]);

  // ===================== 11 =====================
  d.ch('Blossom, the companion');
  d.lead('Blossom is drawn entirely in code (<code>LatelyFlower.kt</code>, 679 lines, and <code>FaceDrawing.kt</code>, 455 lines): a cat-faced flower with a lion\'s-mane ring of petals.');
  d.sec('Structure');
  d.p('One large mane petal per life area, small decorative tufts between them, and a face in the middle. A petal never changes size; how much time an area got fills it from the bottom. The empty part is a tinted vessel with an outline, so a half-full petal still looks finished.');
  d.raw(`<div style="display:flex;justify-content:space-around;align-items:center;padding:3mm 0">${[[[1, 1, 1, 1, 1], 'Empty'], [[2, 3, 1, 4, 2], 'Mixed week'], [[5, 5, 5, 5, 5], 'Full']].map(([s, t]) => `<div class="center">${flower({ petals: AREAS.map((a, i) => ({ c: a.c, s: s[i] })), size: 150, e: mood(t === 'Full' ? 'happy' : t === 'Empty' ? 'tired' : 'calm').e })}<div style="font:800 8pt Nunito;color:#5F5A66">${t}</div></div>`).join('')}</div>`, 'Blossom with five areas at different fill levels. Petals keep their size; only the fill changes.', 'short');
  d.sec('Customisation');
  d.table(['Option', 'Choices', 'Free / paid'], [
    ['Character', 'Cat (round ears, tiny nose, "w" mouth), Flower (plain smile), Mochi (round bunny-kitten, floppy ears, whiskers)', 'Mochi 60 Dew'],
    ['Eyes', 'Classic, Sparkle, Dots, Chill', 'Free'],
    ['Face colour', 'Butter, Peach, Coral, Berry, Lilac, Sky, Mint, Sage, Cream, Snow, or any colour from the wheel', 'Free'],
    ['Petal shape', 'Soft, Leaf, Heart, Mane, Daisy, Spoon, Blade, Cloud', 'First three free; others 40 to 80'],
    ['Petal fill', 'Soft curve, Liquid flow, Bands, Bubbles, Gradient, Stripes', 'First three free; others 60 to 90'],
    ['Hats and extras', 'None, Sprout, Bow, Crown, Glasses, Shades, Sparkles, Halo, Headphones, Wizard hat, Party hat', 'Sprout free; others 40 to 120'],
    ['Petal colours', 'Natural (area colours), One colour, Neon, Coffee, Pop art, Noir, Spider-verse, Sunset, Candy, Ocean', 'First two free; others 70 to 140'],
  ], 'plain');
  d.sec('Emotions');
  d.p('Every mood is a <code>FaceExpression</code> of eight numbers. Moving between moods blends the numbers with a soft spring, so the face morphs rather than jumps. Chapter 6 lists the values. The strip below renders each mood on the flower face using those exact values.');
  d.raw(`<div style="display:grid;grid-template-columns:repeat(5,1fr);gap:2mm">${MOODS.map((m) => `<div class="center">${flower({ petals: AREAS.map((a, i) => ({ c: a.c, s: [4, 3, 5, 2, 4][i] })), size: 100, e: m.e })}<div style="font:800 7.6pt Nunito;color:#1F1C22">${m.label}</div></div>`).join('')}</div>`, 'Blossom for each of the ten moods.', 'short');
  d.table(['Mood', 'Eyes', 'Mouth', 'Ears'], [
    ['Happy', 'open, bright', 'wide smile', 'perked'], ['Calm', 'soft lids', 'gentle smile', 'relaxed'], ['Excited', 'wide, star-glint', 'big grin', 'alert; body bounces and sparks'],
    ['Sad', 'open, brows up', 'small downturn', 'drooped'], ['Tired', 'nearly closed', 'flat', 'flat back'], ['Anxious', 'wide, brows up', 'slight downturn', 'alert'],
    ['Frustrated', 'narrowed, brows down', 'downturn', 'pinned'], ['Focused', 'steady', 'flat', 'alert'], ['Grateful', 'happy arcs', 'smile', 'relaxed'], ['Not sure', 'open', 'flat', 'neutral'],
  ], 'plain');
  d.sec('Liveliness');
  d.table(['Behaviour', 'Trigger', 'Notes'], [
    ['Ear twitch, blink, breathing bob', 'Idle', 'Petals sway out of phase; dots drift around it'],
    ['Yawn', 'Every so often', ''],
    ['Look toward the finger', 'Tap', 'Eyes follow where you tap'],
    ['Purr', 'Hold the face for about two seconds', 'Soft haptic if haptics are on; once a day it also earns 5 Dew'],
    ['Sleep with drifting z', '23:00 to 05:00 and no check-in', 'Expression becomes Tired'],
    ['Stretch', 'Pull Today past the top', 'Released with the jelly spring'],
    ['Dizzy (spiral eyes)', 'Shake the phone', 'Accelerometer only while Today is visible'],
    ['Hop', 'Check-in saved', 'Anticipation dip first'],
    ['Crown', 'Check-in number 100', 'A small surprise'],
  ], 'plain');
  d.sec('Rendering and performance');
  d.p('Petal shapes are built once per size (<code>drawWithCache</code>). Everything that moves is read at draw time from animated values, so per-frame work is only transforms and a few paths, with no recomposition. A single continuous clock drives the liquid, sway, sky and XP bar so nothing jumps or restarts, and hidden tabs stop animating.');
  d.fig('render', 'Blossom frame pipeline.', 'mid');

  // ===================== 12 =====================
  d.ch('System integration');
  d.sec('Reminder engine');
  d.p('Reminders are alarms, not background jobs. Each enabled reminder gets one <code>AlarmManager</code> alarm for its <i>next</i> time, and every time one fires the next is set <b>first</b>, so a skipped or failed notification can never break the chain. Exact alarms are used when the phone allows them (<code>setExactAndAllowWhileIdle</code>); otherwise <code>setAndAllowWhileIdle</code>.');
  d.table(['Field', 'Meaning'], [
    ['id, label', 'Stable id (the first migrated one is "main"), shown label.'],
    ['time', 'Time of the first (or only) firing of the day.'],
    ['days', 'ISO weekday numbers, 1 Monday to 7 Sunday. Empty never fires.'],
    ['everyHours / until', '0 means once a day; N means every N hours from <code>time</code> until <code>until</code> (stops if the sequence would wrap past midnight).'],
    ['enabled', 'Disabled reminders cancel their alarm.'],
  ], 'plain');
  d.p('<code>nextFire(from)</code> looks up to eight days ahead and returns the first allowed slot after <code>from</code>. Seven unit tests cover later today, passed-today, weekend-only, every-two-hours, rolling past <code>until</code>, empty days, and encode/decode.');
  d.fig('reminderSeq', 'Scheduling, firing, skipping, notifying and snoozing.', 'tall');
  d.fig('reminderState', 'Reminder lifecycle.', 'mid');
  d.sec('Voices, sounds and notification details');
  d.table(['Voice', 'Example title and text'], [
    ['Cheerful', '"Hey you!" / "Blossom is waving. Got a minute to check in?"'],
    ['Calm', '"A quiet moment" / "Whenever you\'re ready, check in with yourself."'],
    ['Sassy', '"Ahem." / "Blossom noticed you haven\'t checked in. Just saying."'],
    ['Poetic', '"The day is folding" / "What colour was it, really?"'],
  ], 'plain');
  d.ul([
    '<b>Channels.</b> One per sound: <code>lately_rem_chime</code> and so on. Silent uses IMPORTANCE_LOW with no sound; others use IMPORTANCE_DEFAULT with a generated WAV from <code>res/raw</code> referenced by id so R8 shrinking keeps them.',
    '<b>Actions.</b> "Check in" opens the app; "Snooze N min" cancels the notification and sets an alarm N minutes ahead.',
    '<b>Visibility.</b> Private notifications use <code>VISIBILITY_SECRET</code>; others <code>VISIBILITY_PRIVATE</code>.',
    '<b>Reschedule triggers.</b> BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET, TIMEZONE_CHANGED, and every app start.',
    '<b>Legacy.</b> The older single daily reminder (WorkManager) is cancelled at start; its value migrates once to the "main" reminder.',
  ]);
  d.sec('Home-screen widget');
  d.fig('widget', 'Widget interaction. It uses <code>goAsync()</code> so the database write can finish off the main thread.', 'mid');
  d.sec('Sensors, haptics and sound');
  d.ul([
    '<b>Shake.</b> The accelerometer is registered only while Today is the visible tab and motion is enabled.',
    '<b>Haptics.</b> Optional, off by default, delivered through <code>rememberTick()</code>.',
    '<b>Sound.</b> Only the optional reminder tones. No in-app audio.',
  ]);
  d.sec('Settings write path');
  d.fig('settingsSave', 'Why settings never overwrite each other.', 'mid');

  // ===================== 13 =====================
  d.ch('Privacy, security and permissions');
  d.sec('Where data lives');
  d.table(['Data', 'Stored in', 'Leaves the device?'], [
    ['Profile name and all profile settings', 'Room <code>users</code>', 'Only in exports or backups the person creates'],
    ['Areas, check-ins, scores, notes', 'Room', 'Same'],
    ['Journal entries and drafts', 'Room', 'Entries in export; entries and drafts in backup'],
    ['Reminders, game state, styles, custom themes and questions', 'SharedPreferences <code>lately_prefs</code>', 'Backup only'],
    ['Last theme (for flash-free launch)', 'SharedPreferences <code>lately</code>', 'No'],
  ], 'plain');
  d.sec('Controls');
  d.ul([
    'No <code>INTERNET</code> permission, no analytics SDK, no accounts.',
    'Receivers are not exported; the widget action also carries an immutable <code>PendingIntent</code> and a private data URI.',
    'File access uses Storage Access Framework create/open document, so no storage permission is requested.',
    'Destructive actions (clear check-ins, clear journal, start over, remove area, delete entry) always ask for confirmation.',
    'Private notifications hide content on the lock screen.',
    'Insights are descriptive; the About page says the app is not a medical tool.',
  ]);
  d.box('Consideration: Android Auto Backup', '<p>The manifest sets <code>allowBackup="true"</code>, and both <code>backup_rules.xml</code> (Android 11 and earlier) and <code>data_extraction_rules.xml</code> (Android 12+) include the database and shared preferences in cloud backup. On a phone with Google backup enabled, Android may therefore copy journal text to the user\'s Google account. The Privacy page does say "Backups follow your Android settings", but onboarding and the README say everything "stays on this phone". See Chapter 16 for options.</p>', 'warn');
  d.sec('Threat view (local app)');
  d.table(['Risk', 'Mitigation in the app', 'Residual'], [
    ['Someone glancing at the lock screen', 'Private notifications option', 'No in-app lock (listed as not built)'],
    ['Another app reading data', 'Private app storage; non-exported receivers', 'Rooted devices or device backup'],
    ['Corrupt database after a bad update', 'Migrations tested via exported schemas; recreate on rejection', 'Recreation loses data; recommend restoring from a backup'],
    ['Accidental overwrite from widget', 'Widget never overwrites an existing check-in', 'None'],
    ['Malformed restore file', 'Validated before any change; one transaction', 'Prefs map is merged, not cleared, before restore'],
  ], 'plain');

  // ===================== 14 =====================
  d.ch('Accessibility');
  d.table(['Area', 'What the project does'], [
    ['Touch targets', 'At least 48 dp.'],
    ['Text size', 'Four steps (1, 1.15, 1.3, 1.5) multiplying the system font scale; compact layouts such as the tab bar cap growth at 1.15.'],
    ['Reduced motion', 'In-app switch or system animation scale 0 turns off sway, sparkles, sky motion and shake; Motion intensity has Calm, Normal, Extra poppy.'],
    ['Not colour alone', 'Selected moods also grow, chips change fill and text, calendar days have text descriptions.'],
    ['Screen readers', 'Labels and state on controls (for example "Create new", tab selected state, "Previous month", "Close check-in"); charts and the flower announce their values.'],
    ['Contrast', 'Documented target is WCAG AA text on surfaces in shipped themes; coloured text uses ink rather than the area colour. Custom themes need 4.5:1 text and 3:1 accent; a High contrast theme exists.'],
    ['Haptics', 'Optional, off by default.'],
    ['Right-to-left', '<code>android:supportsRtl="true"</code> is set.'],
  ], 'plain');
  d.p('These items are taken from the README and the code. No assistive-technology testing on a device is recorded yet.');

  // ===================== 15 =====================
  d.ch('Quality and verification');
  d.sec('Unit tests');
  const tests = testInventory();
  d.p(`The repository contains <b>${tests.length}</b> test files with <b>${tests.reduce((a, t) => a + t.names.length, 0)}</b> unit tests. They target the pure domain code, which is why it was kept free of Android dependencies.`);
  d.table(['File', 'Tests', 'What is covered'], tests.map((t) => [t.name, String(t.names.length), t.names.map((n) => `<code>${n}</code>`).join(', ')]), 'plain');
  d.sec('Static checks and build status');
  d.p('Per the README, the app builds, lints without errors, and 38 unit tests pass. <b>TESTRESULT</b>');
  d.sec('Performance engineering');
  d.ul([
    'Release build uses R8 minification and resource shrinking.',
    'Tabs are pre-composed in stages (neighbours first) to keep launch quick.',
    'Tab highlight and petal motion read animated values at layout or draw time, never during composition.',
    'Blossom caches shapes per size with <code>drawWithCache</code>.',
    'A single continuous clock drives all ambient motion; hidden tabs stop.',
    'Repository reads share upstream work through <code>stateIn(WhileSubscribed)</code>.',
    'Overlays avoid full-page alpha, which would need an offscreen layer.',
  ]);
  d.sec('Known limits');
  d.ul([
    '<b>Not yet run on a physical device or emulator.</b> Visuals, animation smoothness, reminders and exact alarms, the widget, backup and restore, and the optimised (R8) release build have only been checked by building them and reading the code.',
    'The release APK is signed with the debug key so it installs for testing. A real key is needed before publishing.',
    'Not built: breathing exercise, app lock, photos, cloud sync.',
    'Instrumented (device) tests and Compose UI tests are declared as dependencies but none exist.',
    'No crash reporting by design; field issues will only reach the team through user reports.',
  ]);

  // ===================== 16 =====================
  d.ch('Observations and recommendations');
  d.p('These notes come from reading the repository for this report. They are suggestions for the team, not changes made to the app.');
  d.table(['#', 'Observation', 'Why it matters', 'Suggestion'], [
    ['1', 'Cloud backup includes database and prefs (manifest and both XML rule files).', 'Journal text may reach the user\'s Google account, which differs from "stays on this phone".', 'Either exclude both domains from cloud backup, or say plainly in onboarding and Privacy that Android backup may copy data.'],
    ['2', 'Release is signed with the debug key.', 'It cannot be published and updates would not be trusted.', 'Create a release keystore, load it from local properties or CI secrets.'],
    ['3', 'The app has not been run on a device.', 'Reminders, exact alarms, widget, backup/restore and R8 are the highest-risk areas.', 'Do one device pass with a checklist covering those five areas on Android 8, 12 and 14+.'],
    ['4', 'README table lists "WorkManager reminder" while reminders use AlarmManager.', 'Documentation drift.', 'Update the layer table. This report uses the code as truth.'],
    ['5', 'WorkManager and Navigation Compose are declared but barely or not used.', 'Extra dependencies increase size and update surface.', 'Remove or use them.'],
    ['6', 'No UI or instrumented tests.', 'Navigation, Back handling and save flows are only protected by manual checks.', 'Add Compose tests for check-in save, Back resolution and onboarding validation.'],
    ['7', 'Export comment mentions photos though photos were removed.', 'Minor leftover.', 'Update the comment.'],
    ['8', 'Restore merges prefs without clearing existing keys.', 'Stale keys from the current phone may survive a restore.', 'Clear prefs before restoring them if full replacement is intended.'],
    ['9', 'Theme count differs by wording: 20 palettes in the picker, "21 themes" in the README.', 'Confusing for readers.', 'State "20 themes plus Auto".'],
    ['10', 'Restore failure on a corrupt database recreates it silently.', 'Data loss without a message.', 'Show a one-time notice offering restore from a backup.'],
  ], 'plain');

  // ===================== 17 =====================
  d.ch('Team, credits and references');
  d.sec('The team');
  d.p('Lately was made by three people. The README, the About page and the git history list them as co-authors; this report does not assign individual roles because the repository does not record them.');
  d.add(`<div class="cols3">${[['Abubakkar Khan', '#7DB4F5'], ['Areeb Khan', '#F28BA8'], ['Abdul Wasay', '#8FDCBF']].map(([n, c]) => `<div class="team-card"><div class="av" style="background:${c}">${n[0]}</div><b>${n}</b><span>Co-author, Lately</span></div>`).join('')}</div>`);
  d.sec('Project history');
  d.fig('evolution', 'Evolution of the product, grouped by theme from the git history (34 commits).', 'mid');
  d.sec('Third-party material');
  d.table(['Item', 'Licence / source'], [
    ['Nunito (Vernon Adams, Cyreal, Jacques Le Bailly)', 'SIL Open Font License 1.1, github.com/googlefonts/nunito'],
    ['AndroidX, Jetpack Compose, Room, WorkManager, Material 3', 'Apache License 2.0 (Google)'],
    ['Kotlin, kotlinx.coroutines', 'Apache License 2.0 (JetBrains)'],
    ['PlantUML (README diagrams)', 'plantuml.com'],
    ['Mermaid (diagrams in this report)', 'MIT, mermaid.js.org'],
  ], 'plain');
  d.sec('References');
  d.ul([
    'Project README (<code>README.md</code>) and PlantUML sources in <code>docs/diagrams</code>.',
    'Source code under <code>app/src/main/java/com/lately/app</code> and tests under <code>app/src/test</code>.',
    'Room schema exports in <code>app/schemas/com.lately.app.data.local.LatelyDatabase</code> (3.json, 4.json, 5.json).',
    'Repository: github.com/Abubakkar-Khan/lately',
  ]);

  // ===================== Appendices =====================
  d.appendix('A', 'Source file inventory');
  d.p('All Kotlin files under <code>app/src/main/java/com/lately/app</code>, with line counts at the time of writing.');
  const inv = inventory();
  d.table(['File', 'Lines', 'Purpose'], inv.map((f) => [`<code>${f.rel}</code>`, String(f.lines), f.purpose]), 'plain');
  d.p(`<b>Total:</b> ${inv.length} files, ${inv.reduce((a, f) => a + f.lines, 0).toLocaleString('en')} lines.`);

  d.appendix('B', 'Glossary');
  d.table(['Term', 'Meaning'], [
    ['Area (life area)', 'A part of life the person chooses to track. One petal on Blossom.'],
    ['Blossom', 'The companion: a cat-faced flower with a mane of petals.'],
    ['Bucket', 'A day, week or month slice of a range used for charts.'],
    ['Check-in', 'One per day: optional mood, strength, context, area scores and a note.'],
    ['Dew', 'Soft currency: earned XP minus spent. Used in the shop.'],
    ['Keepsake', 'A warm milestone note, collected not ranked.'],
    ['Little things', 'Four tiny daily activities that earn Dew.'],
    ['Mochi', 'Second character: a round bunny-kitten.'],
    ['Overlay (route)', 'A full-screen page over the tabs: check-in, mood calendar, journal edit or view.'],
    ['Petal', 'The visual representation of one area; filled 1 to 5.'],
    ['Quest', 'One of three daily goals with a Dew reward.'],
    ['Session', 'Loading, SignedOut or Ready(user).'],
    ['Strength', 'Gentle, Medium or Strong intensity of a mood.'],
    ['Tone / AreaTone', 'An area colour re-toned for the current theme.'],
  ], 'plain');

  d.appendix('C', 'Wireframe conventions');
  d.p('Wireframes are generated from the same data the app uses. They are a faithful structure and copy reference, not screenshots.');
  d.table(['Element', 'Convention'], [
    ['Phone frame', '360 by 740 design pixels, default Black palette (<code>#0B0B0E</code> background, <code>#D7F26E</code> accent).'],
    ['Red numbered marker', 'Attaches to the element described in the legend or callout table.'],
    ['Mood faces', 'Drawn from the real <code>FaceExpression</code> numbers for each mood.'],
    ['Area colours', 'Work #7DB4F5, Health #A8D672, Relationships #F28BA8, Learning #B79CF2, Rest #6FD6C0.'],
    ['Sample data', 'Names, scores and dates are illustrative.'],
  ], 'plain');
}
