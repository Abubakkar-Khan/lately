// Mermaid sources. Every diagram is derived from the code in app/src/main.
export const D = {};

D.context = `flowchart LR
  P(["Person<br/>using Lately"])
  subgraph PHONE["Android phone, API 26 or newer"]
    direction TB
    APP["<b>Lately app</b><br/>Kotlin · Jetpack Compose"]
    DB[("Room / SQLite<br/>lately_database.db")]
    SP[("SharedPreferences<br/>lately, lately_prefs")]
    APP --- DB
    APP --- SP
  end
  subgraph OS["Android system services"]
    direction TB
    AM["AlarmManager<br/>exact or inexact alarms"]
    NM["NotificationManager<br/>reminder channels"]
    AW["AppWidgetManager<br/>quick-mood widget"]
    SAF["Storage Access Framework<br/>export, backup, restore"]
    SEN["SensorManager<br/>shake, Today tab only"]
    HAP["Haptic feedback"]
  end
  NET["Internet, cloud, analytics<br/>none: no INTERNET permission"]
  P <-->|"taps, drags, writes"| APP
  APP -->|"schedule next alarm"| AM
  AM -->|"broadcast fires"| APP
  APP -->|"post reminder"| NM
  NM -->|"Check in / Snooze"| APP
  AW <-->|"tap a mood"| APP
  APP <-->|"JSON files you choose"| SAF
  SEN -->|"accelerometer"| APP
  APP --> HAP
  APP -.-|"never connects"| NET
  classDef app fill:#E3EEE4,stroke:#2F6B40,color:#1F1C22,stroke-width:2px
  classDef store fill:#FFF3E0,stroke:#d98a2b,color:#1F1C22
  classDef os fill:#EEF3FB,stroke:#5b86c4,color:#1F1C22
  classDef none fill:#fff,stroke:#b3446a,color:#b3446a,stroke-dasharray:5 4
  class APP app
  class DB,SP store
  class AM,NM,AW,SAF,SEN,HAP os
  class NET none`;

D.layers = `flowchart TB
  subgraph UI["UI layer: Jetpack Compose (package ui)"]
    direction LR
    SCR["Screens<br/>today · checkin · lately · journal<br/>profile · onboarding"]
    CMP["Components<br/>LatelyFlower · FaceDrawing · MoodBlob<br/>Sky · Glyphs · Fields · Sheets"]
    THM["Theme<br/>palettes · UiStyle · fonts<br/>motion tokens · shapes"]
    NAV["Navigation<br/>LatelyNavHost · BottomBar · Route"]
  end
  subgraph VM["ViewModel layer (ui/*/ViewModel.kt)"]
    direction LR
    V1["TodayVM"]
    V2["CheckInVM"]
    V3["LatelyVM"]
    V4["MoodCalendarVM"]
    V5["Journal VMs"]
    V6["ProfileVM"]
  end
  subgraph DOM["Domain layer (pure Kotlin, unit-tested)"]
    direction LR
    D1["Insights<br/>ranges · buckets · averages"]
    D2["Mood · Strength · Context<br/>FaceExpression"]
    D3["Game<br/>XP · levels · streaks · quests · Shop"]
    D4["BlossomSays · Milestones<br/>CheckInQuestions · NameValidator<br/>ColorRules · AreaPresets"]
  end
  subgraph DATA["Data layer"]
    direction LR
    REPO["LatelyRepository"]
    ROOM[("Room database v5<br/>5 tables, 4 DAOs")]
    PREF[("AppPrefs<br/>observable key-value")]
    GE["GameEngine"]
  end
  subgraph PLAT["Platform integration"]
    direction LR
    REM["reminder/<br/>ReminderAlarms · Receiver · Store"]
    WID["widget/<br/>QuickMoodWidget"]
  end
  UI --> VM
  VM --> REPO
  VM --> DOM
  REPO --> ROOM
  REPO --> DOM
  GE --> REPO
  GE --> PREF
  UI --> GE
  REM --> PREF
  REM --> REPO
  WID --> REPO
  classDef a fill:#E3EEE4,stroke:#2F6B40
  classDef b fill:#FDECF1,stroke:#F28BA8
  classDef c fill:#EEF3FB,stroke:#7DB4F5
  classDef d fill:#FFF3E0,stroke:#d98a2b
  classDef e fill:#F1EADC,stroke:#8a7a5c
  class SCR,CMP,THM,NAV a
  class V1,V2,V3,V4,V5,V6 b
  class D1,D2,D3,D4 c
  class REPO,ROOM,PREF,GE d
  class REM,WID e`;

D.dataflow = `flowchart LR
  ROOM[("Room tables")] -->|"Flow&lt;List&lt;T&gt;&gt; re-emits<br/>after every write"| DAO["DAO queries"]
  DAO --> REPO["LatelyRepository<br/>combine, map"]
  REPO -->|"cold flows"| VM["ViewModel<br/>combine + stateIn(WhileSubscribed)"]
  VM -->|"StateFlow&lt;UiState&gt;"| UI["Composable<br/>collectAsState()"]
  UI -.->|"user event"| VM
  VM -.->|"launch { suspend call }"| REPO
  REPO -.->|"@Transaction write"| ROOM
  classDef s fill:#FFF3E0,stroke:#d98a2b
  classDef u fill:#E3EEE4,stroke:#2F6B40
  class ROOM s
  class UI u`;

D.startup = `sequenceDiagram
  autonumber
  participant OS as Android
  participant App as LatelyApplication
  participant DB as LatelyDatabase
  participant Act as MainActivity
  participant Nav as LatelyNavHost
  OS->>App: onCreate()
  App->>App: delete legacy "memories" photo folder
  App->>App: AppPrefs(context): load SharedPreferences into state map
  App->>DB: getInstance(): build + open writableDatabase
  Note over DB: IllegalStateException on schema mismatch:<br/>delete file and rebuild, no crash loop
  App->>App: LatelyRepository(db), GameEngine(repo, prefs)
  App->>App: cancel legacy WorkManager daily reminder
  App-)App: IO coroutine: migrate old single reminder, rescheduleAll()
  OS->>Act: onCreate()
  Act->>Act: enableEdgeToEdge(), read cached theme from prefs
  Act->>Nav: setContent: LatelyTheme { LatelyNavHost }
  Nav->>Nav: collect sessionFlow() (starts as Loading)
  alt no user row or not onboarded
    Nav-->>OS: OnboardingFlow
  else profile ready
    Nav-->>OS: MainApp: pager + bottom bar
  end`;

D.session = `stateDiagram-v2
  [*] --> Loading: process starts
  Loading --> SignedOut: users row missing or isOnboarded = false
  Loading --> Ready: users row exists and isOnboarded
  SignedOut --> Ready: createProfile(user, areas)
  Ready --> SignedOut: Start over (resetEverything)
  Ready --> Ready: updateUser { settings change }
  note right of Loading
    Blank frame in the cached theme colour,
    so Light users never see a dark flash.
  end note`;

D.nav = `flowchart TB
  START(["Launch"]) --> SES{"Session?"}
  SES -->|"Loading"| BL["Blank frame<br/>cached theme colour"]
  SES -->|"SignedOut"| ONB
  subgraph ONB["OnboardingFlow (6 steps)"]
    direction LR
    O0["Welcome"] --> O1["Name"] --> O2["Areas"] --> O3["Look"] --> O4["Reminder"] --> O5["Privacy"]
  end
  O5 -->|"onComplete"| SES2
  SES -->|"Ready"| SES2(["MainApp"])
  subgraph PAGER["HorizontalPager: four tabs, all kept composed"]
    direction LR
    T0["Today"] <--> T1["Lately"] <--> T2["Journal"] <--> T3["You"]
  end
  SES2 --> PAGER
  PLUS(["+ button"]) --> QS["QuickCreateSheet"]
  QS -->|"Check in"| CI
  QS -->|"Write"| JE
  T0 -->|"Check in / Update today"| CI["Route.CheckIn<br/>full-screen overlay"]
  T0 -->|"This week card"| T1
  T1 -->|"Mood calendar card"| MC["Route.MoodCalendar"]
  T2 -->|"New / pencil"| JE["Route.JournalEdit(0)"]
  T2 -->|"Entry card"| JV["Route.JournalView(id)"]
  JV -->|"Edit"| JE2["Route.JournalEdit(id)"]
  T3 --> YP["You pages (in place):<br/>Look · Questions · Shop · Reminders<br/>Areas · Privacy · Accessibility · About"]
  PAGER ~~~ PLUS
  classDef tab fill:#E3EEE4,stroke:#2F6B40,stroke-width:2px
  classDef ov fill:#FDECF1,stroke:#F28BA8
  class T0,T1,T2,T3 tab
  class CI,MC,JE,JV,JE2 ov`;

D.overlay = `flowchart LR
  A["Back pressed"] --> B{"Overlay stack<br/>not empty?"}
  B -->|"yes"| C["Overlay handles Back itself<br/>(pop, or previous check-in step)"]
  B -->|"no"| D{"Current tab<br/>is Today?"}
  D -->|"no"| E["Animate pager to Today"]
  D -->|"yes"| F["System default: leave app"]
  G["Hidden tabs<br/>LocalTabActive = false"] -.->|"never register BackHandler"| A
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class C,E,F n`;

D.onboarding = `flowchart LR
  S0(["Welcome<br/>seed drops and blooms"]) -->|"Start"| S1
  S1["Name<br/>validated, max 24"] -->|"valid"| S2
  S1 -.->|"invalid: shake + message"| S1
  S2["Areas<br/>5 preselected, up to 10"] --> S3
  S3["Look<br/>live theme + Blossom"] --> S4
  S4["Reminder<br/>None · Morning · Afternoon · Evening · Custom"] --> S5
  S5["Privacy<br/>'Yours alone'"] -->|"Finish"| W["createProfile()<br/>one transaction"]
  W --> R["ReminderScheduler.schedule()"]
  R --> M(["MainApp (Today)"])
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class S0,S1,S2,S3,S4,S5 n`;

D.checkinState = `stateDiagram-v2
  direction LR
  [*] --> Mood: open overlay, load areas + today's data
  Mood --> Mood: pickMood (tap again clears), strength, contexts
  Mood --> Saved: "Save now" (mood alone is complete)
  Mood --> Area1: Next
  Area1 --> Area2: Next
  Area2 --> AreaN: Next
  AreaN --> NoteStep: Next
  NoteStep --> Saved: Save check-in
  Area1 --> Mood: Back
  NoteStep --> AreaN: Back
  Saved --> [*]: Close, Blossom hops on Today
  note right of Saved
    step index = areas + 2
    milestone line, confetti,
    crown at check-in 100
  end note`;

D.checkinSeq = `sequenceDiagram
  autonumber
  actor P as Person
  participant UI as CheckInFlowScreen
  participant VM as CheckInViewModel
  participant R as LatelyRepository
  participant DAO as CheckInDao
  participant T as Today screen
  P->>UI: pick mood, strength, context
  UI->>VM: pickMood / setStrength / toggleContext
  VM-->>UI: state: Blossom face morphs (spring-blended FaceExpression)
  P->>UI: drag petal per area (optional)
  UI->>VM: setScore(areaId, 1..5)
  P->>UI: write note (max 500) and tap Save
  UI->>VM: save()
  VM->>R: saveCheckIn(scores, note, mood, strength, contexts)
  R->>DAO: replaceCheckIn(date, ...)  [@Transaction]
  Note over DAO: delete today's row (cascade deletes scores),<br/>insert new row, insert area scores 1..5
  DAO-->>R: ok
  VM->>R: totalCheckIns()
  R-->>VM: n
  VM-->>UI: step = Done, milestone line if n is 1, 7, 30 or 100
  P->>UI: close
  UI->>T: celebrateKey++ and pager jumps to Today
  DAO-->>T: Flow re-emits, petals fill`;

D.er = `erDiagram
  USERS {
    long id PK "always 1"
    string name
    boolean isOnboarded
    string reminderPeriod
    string themeMode
    string reminderTime
    float textScale
    boolean reduceMotion
    boolean haptics
    boolean privateNotifications
    string petalShape
    string faceStyle
    string accessory
    string faceColor
    string fillStyle
    string faceKind
    string accent
  }
  LIFE_AREAS {
    string id PK
    string name
    string iconKey
    string hexColor
    int displayOrder
    int goal "0 = no aim, 1..5"
  }
  DAILY_CHECKINS {
    long id PK
    string dateString UK "YYYY-MM-DD"
    long timestamp
    string note
    string mood "nullable"
    int moodStrength "1..3"
    string contexts "csv keys"
  }
  AREA_CHECKINS {
    long id PK
    long checkInId FK
    string areaId FK
    int score "1..5"
  }
  JOURNAL_ENTRIES {
    long id PK
    string dateString
    long createdAt "indexed"
    long updatedAt
    string body
    string prompt "nullable"
    string mood "nullable"
    boolean isDraft
  }
  DAILY_CHECKINS ||--o{ AREA_CHECKINS : "has scores (cascade)"
  LIFE_AREAS ||--o{ AREA_CHECKINS : "is scored (cascade)"`;

D.migrations = `flowchart LR
  V1["v1<br/>1.0 build<br/>(no life areas)"] -->|"destructive<br/>fallback"| V2
  V2["v2<br/>user-defined<br/>life areas"] -->|"MIGRATION_2_3"| V3
  V3["v3<br/>+ 9 settings columns<br/>+ mood, strength, contexts<br/>+ journal_entries<br/>+ memories"] -->|"MIGRATION_3_4"| V4
  V4["v4<br/>+ fillStyle<br/>+ life_areas.goal<br/>- memories (dropped)"] -->|"MIGRATION_4_5"| V5
  V5["v5 (current)<br/>+ faceKind<br/>+ accent"]
  V5 -.->|"schema rejected at open"| X["delete file and recreate<br/>instead of crash loop"]
  classDef n fill:#E3EEE4,stroke:#2F6B40
  classDef w fill:#FFF3E0,stroke:#d98a2b
  class V1,V2,V3,V4,V5 n
  class X w`;

D.insights = `flowchart TB
  K["RangeKind: Week · Month · Year · Custom"] --> R["Insights.range(kind, today, custom)"]
  R --> P["Insights.previous(range)<br/>same length, directly before"]
  R --> Q1["scoresBetween(range)"]
  P --> Q2["scoresBetween(previous)"]
  Q1 --> AV["averages per area (1..5)"]
  Q2 --> AVP["previous averages"]
  AV --> PET["PetalData list<br/>Blossom petals + face from overall average"]
  AV --> INS["Insights.insights()"]
  AVP --> INS
  INS --> I1["Most of your time / Room for more<br/>if top - bottom >= 0.5"]
  INS --> I2["On the rise / Shifting<br/>largest change, if |delta| >= 0.6"]
  R --> BK["Insights.buckets(range)"]
  BK --> BS["bucketScores() per area<br/>mini charts and area sheet"]
  R --> MD["moodsBetween(range)<br/>topMoods(): most frequent first"]
  R --> NT["notesBetween(range, limit 20)"]
  CNT["countsFlow()"] --> KS["Milestones.earned(counts)<br/>keepsakes"]
  classDef n fill:#E3EEE4,stroke:#2F6B40
  classDef o fill:#EEF3FB,stroke:#5b86c4
  class PET,I1,I2,BS,MD,NT,KS o`;

D.buckets = `flowchart LR
  A["range.days"] --> B{"<= 31 ?"}
  B -->|"yes"| D["Day buckets<br/>labels: Mon Tue ... if <= 7 days"]
  B -->|"no"| C{"<= 120 ?"}
  C -->|"yes"| W["Week buckets"]
  C -->|"no"| M["Month buckets"]
  D --> T["Always tiles the range<br/>with no gaps and no overlap<br/>(unit-tested)"]
  W --> T
  M --> T
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class D,W,M n`;

D.xp = `flowchart LR
  subgraph EARN["Earned from history (nothing is ever lost)"]
    C1["Each check-in day<br/>20 XP"]
    C2["+ 5 if a mood<br/>+ 5 if a note<br/>+ 3 per scored area"]
    C3["Each finished journal entry<br/>15 XP"]
    C4["Each keepsake<br/>30 XP"]
  end
  Q["Quest rewards + Little things + Play<br/>stored as questXp in AppPrefs"]
  EARN --> X["totalXp"]
  Q --> X
  X --> LV["level = 1 + floor(sqrt(xp / 60))"]
  X --> DW["Dew = max(0, totalXp - dewSpent)"]
  DW --> SH["Blossom shop<br/>buy(id, dew)"]
  SH -->|"dewSpent += price<br/>unlocked += id"| DW
  LV --> TT["title: Seed, Sprout, ... Wildflower n"]
  classDef n fill:#E3EEE4,stroke:#2F6B40
  classDef o fill:#FFF3E0,stroke:#d98a2b
  class X,LV,DW n
  class SH o`;

D.streak = `flowchart TB
  S(["streakEndingAt(days, end)"]) --> I["d = end, count = 0, sinceMiss = 7"]
  I --> L{"d before earliest check-in?"}
  L -->|"yes"| OUT(["return count"])
  L -->|"no"| H{"d has a check-in?"}
  H -->|"yes"| Y["count++ , sinceMiss++"]
  H -->|"no"| N{"sinceMiss < 7 ?<br/>(already forgave one this week)"}
  N -->|"yes"| OUT
  N -->|"no"| F["forgive: sinceMiss = 0<br/>(count does not grow)"]
  Y --> D["d = d - 1 day"]
  F --> D
  D --> L
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class OUT n`;

D.reminderSeq = `sequenceDiagram
  autonumber
  participant UI as RemindersScreen
  participant St as ReminderStore (AppPrefs)
  participant Al as ReminderAlarms
  participant AM as AlarmManager
  participant Rx as ReminderReceiver
  participant DB as Repository
  participant NM as NotificationManager
  UI->>St: upsert(Reminder)
  UI->>Al: schedule(reminder)
  Al->>Al: nextFire(now): next allowed day and time slot
  Al->>AM: setExactAndAllowWhileIdle (or inexact if not allowed)
  AM-->>Rx: ACTION_FIRE at that time
  Rx->>Al: schedule(reminder) FIRST: always chain the next alarm
  Rx->>DB: skipWhenDone and today's check-in exists?
  alt done today, or inside quiet hours
    Rx-->>Rx: skip silently
  else due
    Rx->>NM: notify(voice text or private text) with Check in + Snooze
  end
  Note over NM,Rx: Snooze button: cancel notification,<br/>setAt(now + snoozeMinutes, ACTION_SNOOZE)
  Note over AM,Rx: BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET,<br/>TIMEZONE_CHANGED all run rescheduleAll()`;

D.reminderState = `stateDiagram-v2
  [*] --> Disabled
  Disabled --> Scheduled: enabled and days not empty
  Scheduled --> Firing: alarm time reached
  Firing --> Scheduled: next alarm set before anything else
  Firing --> Notified: not done today and not quiet hours
  Firing --> Skipped: done today or quiet hours
  Notified --> Snoozed: Snooze button
  Snoozed --> Notified: snooze alarm fires
  Notified --> [*]: Check in opens app
  Scheduled --> Disabled: switch off or deleted
  Scheduled --> Scheduled: reboot, update or clock change reschedules`;

D.widget = `sequenceDiagram
  autonumber
  actor P as Person
  participant W as QuickMoodWidget
  participant R as LatelyRepository
  participant A as MainActivity
  P->>W: tap one of ten mood pills
  W->>W: onReceive(ACTION_MOOD, mood key) with goAsync()
  W->>R: getTodayCheckIn()
  alt nothing saved today
    W->>R: saveCheckIn(emptyMap, "", key, strength 2, none)
    W-->>P: title becomes "Saved. Nice one."
  else already checked in
    W->>A: startActivity (opens the app)
    W-->>P: title becomes "Already checked in today."
  end
  Note over W,R: Never overwrites an existing check-in`;

D.settingsSave = `sequenceDiagram
  autonumber
  actor P as Person
  participant UI as Look page
  participant VM as ProfileViewModel
  participant R as LatelyRepository
  participant DB as Room
  P->>UI: tap "Heart" petals
  UI->>UI: show the change at once (local state)
  UI->>VM: setLook(whole look)
  VM->>R: updateUser { it.withLook(look) }
  R->>R: userLock.withLock (Mutex)
  R->>DB: read profile
  R->>DB: write profile with the new look
  R->>R: unlock
  DB-->>UI: Flow emits saved profile
  Note over R: one write per tap, writes run one at a time,<br/>so two quick taps cannot read the same stale row`;

D.render = `flowchart TB
  A["Size or data changes"] --> B["drawWithCache: build shapes once<br/>petal paths, tufts, tones"]
  B --> C
  subgraph FRAME["Every frame: no recomposition"]
    direction TB
    C["Read animated values at draw time<br/>bloom · sway · blink · yawn · pull · level"] --> D["Back ring: small tufts between petals"]
    D --> E["Front ring: one petal per area<br/>empty vessel + fill (soft, liquid, bands, ...)"]
    E --> F["Face: ears, disc, eyes, brows,<br/>cheeks, nose, mouth"]
    F --> G["Extras: hat, sleeping z,<br/>dizzy spiral eyes, sparkles"]
  end
  G -->|"while the tab is visible"| C
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class A,B n`;

D.theme = `flowchart LR
  U["users.themeMode"] --> M{"value?"}
  M -->|"AUTO"| SYS["follow phone dark or light"]
  M -->|"named key (20)"| PAL["paletteFor(key)"]
  M -->|"C:... custom"| CUS["customPaletteFromKey()"]
  SYS --> PAL
  CUS --> CHK["ThemeBuilder checks<br/>text contrast >= 4.5<br/>accent contrast >= 3"]
  PAL --> LP["LatelyPalette<br/>bg, surface, surfaceHigh, ink, inkSoft,<br/>line, accent, onAccent, petalSat, petalLight"]
  CUS --> LP
  AC["users.accent"] -->|"not AUTO"| LP
  LP --> TONE["AreaTone: re-tone each area colour<br/>so petals sit right on this background"]
  LP --> STY["UiStyle + AppFont + Motion intensity"]
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class LP n`;

D.backup = `flowchart TB
  subgraph EXPORT["Export my data (readable)"]
    E1["exportJson()"] --> E2["app, exportedOn, name, areas (id, name, goal)<br/>checkIns (date, mood, strength, contexts, note, scores)<br/>journal (finished entries only)"]
  end
  subgraph BACKUP["Back up everything"]
    B1["backupJson(prefs)"] --> B2["backupVersion 2: user settings, areas incl. colours,<br/>checkIns, journal incl. drafts,<br/>prefs snapshot: reminders, unlocks, XP, styles"]
  end
  subgraph RESTORE["Restore from a backup"]
    R1["pick file via OpenDocument"] --> R2{"app = Lately and<br/>backupVersion >= 2?"}
    R2 -->|"no"| R3["return false: message shown"]
    R2 -->|"yes"| R4["one transaction: clear + insert areas,<br/>check-ins, journal, user row"]
    R4 --> R5["prefs.restore(map)"]
    R5 --> R6["reschedule reminders"]
  end
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class E2,B2 n`;

D.classes = `classDiagram
  direction LR
  class LatelyApplication {
    +database
    +repository
    +prefs
    +game
  }
  class LatelyRepository {
    -userLock Mutex
    +sessionFlow() Flow~Session~
    +createProfile()
    +updateUser(change)
    +saveCheckIn()
    +scoresBetween() Flow
    +moodsBetween() Flow
    +journalFlow() Flow
    +exportJson()
    +backupJson()
    +restoreBackup()
    +resetEverything()
  }
  class LatelyDatabase {
    <<Room v5>>
    +userDao()
    +lifeAreaDao()
    +checkInDao()
    +journalDao()
  }
  class AppPrefs {
    +string() bool() int() float()
    +set()
    +snapshot()
    +restore()
  }
  class GameEngine {
    +state Flow~GameState~
    +claim(quest)
    +buy(id, dew)
    +completeActivity(id, reward)
    +isUnlocked(id)
  }
  class Game {
    <<object>>
    +earnedXp()
    +levelFor()
    +currentStreak()
    +questsFor()
  }
  class Shop {
    <<object>>
    +prices
    +price(id)
  }
  class Insights {
    <<object>>
    +range() buckets() averages()
    +insights() calendarDays()
  }
  class Session {
    <<sealed>>
    Loading
    SignedOut
    Ready(user)
  }
  class Route {
    <<sealed>>
    CheckIn
    MoodCalendar
    JournalEdit(id)
    JournalView(id)
  }
  LatelyApplication --> LatelyRepository
  LatelyApplication --> AppPrefs
  LatelyApplication --> GameEngine
  LatelyRepository --> LatelyDatabase
  GameEngine --> LatelyRepository
  GameEngine --> AppPrefs
  GameEngine ..> Game
  GameEngine ..> Shop
  LatelyRepository ..> Session
  LatelyRepository ..> Insights`;

D.buy = `sequenceDiagram
  autonumber
  actor P as Person
  participant S as ShopScreen
  participant G as GameEngine
  participant Pf as AppPrefs
  P->>S: tap a locked tile
  S->>S: BuyDialog: price, balance before and after
  P->>S: Unlock
  S->>G: buy(id, dew)
  alt price = 0, already unlocked, or "Unlock everything" on
    G-->>S: true (no charge)
  else dew < price
    G-->>S: false (button disabled)
  else
    G->>Pf: dewSpent += price
    G->>Pf: unlocked += id
    G-->>S: true
    S-->>P: "Unlocked!" celebration
  end
  Note over G: state flow recomputes dew = xp - spent,<br/>so the balance updates everywhere`;

D.packages = `flowchart LR
  ui_today["ui.today"] --> data_ge["data.GameEngine"]
  ui_checkin["ui.checkin"] --> repo["data.repository"]
  ui_lately["ui.lately"] --> repo
  ui_journal["ui.journal"] --> repo
  ui_profile["ui.profile"] --> repo
  ui_today --> repo
  ui_onb["ui.onboarding"] --> ui_profile
  nav["ui.navigation"] --> ui_today & ui_checkin & ui_lately & ui_journal & ui_profile & ui_onb
  ui_all["all ui.*"] --> comp["ui.components"]
  ui_all --> theme["ui.theme"]
  repo --> local["data.local<br/>Room, DAOs"]
  repo --> entities["data.model<br/>entities"]
  repo --> domain["domain<br/>pure Kotlin"]
  data_ge --> domain
  data_ge --> repo
  rem["reminder"] --> prefs["data.AppPrefs"]
  rem --> repo
  widget["widget"] --> repo
  comp --> theme
  comp --> domain
  classDef n fill:#E3EEE4,stroke:#2F6B40
  classDef d fill:#EEF3FB,stroke:#5b86c4
  class domain,entities d`;

D.mind = `mindmap
  root((Lately))
    Today
      Blossom and sky
      Check in button
      Dew, level, quests
      Little things
      Play: 3 mini-games
      This week
    Check in
      10 moods + strength + context
      Petal per area
      Note + question
    Lately
      Week Month Year Custom
      Area charts + aims
      Mood calendar
      Keepsakes
    Journal
      Prompts by mood
      Autosaved drafts
    You
      Look and Blossom
      Shop
      Reminders
      Areas
      Privacy and data
      Accessibility
    Around the app
      Home-screen widget
      Notifications`;

D.evolution = `timeline
  title How the app grew
  1.0 : Initial commit : signature flower : 30 second check-in : offline Room DB
  2.0 redesign : user-defined life areas : drawn icons : organic flower : themes and motion system
  Phases 1 to 4 : moods and check-in : journal : settings pages : Lately page : accessibility and motion polish
  Blossom : cat-faced mane flower : swipeable pages : Memories removed : sky scene, mood calendar, keepsakes
  Look : 20 themes and Auto : colour wheel and custom themes : petal schemes and shapes : UI styles
  Systems : multiple reminders : game layer, Dew, shop : backup and restore : custom questions
  Polish : widget : Mochi : Little things : mini-games : Liquid glass : version 2.0`;

D.petalFill = `flowchart LR
  T["Tap or drag on PetalFillPicker"] --> L["levelAt(y, height)<br/>raw 0..5"]
  L --> C["commit(raw): snap to nearest 1..5"]
  C --> A["petal glides with 'fill' spring<br/>(damping .86, stiffness 120)"]
  A --> S["setScore(areaId, score)<br/>haptic tick if enabled"]
  S --> V["label: Hardly any · A little · Some · A lot · All in"]
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class C,A n`;

D.addArea = `flowchart TB
  A["Name typed"] --> V{"NameValidator.validate<br/>1..24 chars, letters digits<br/>space ' - . &amp;"}
  V -->|"problem"| M1["inline message"]
  V -->|"ok"| D{"duplicate name?"}
  D -->|"yes"| M2["'You already have that one.'"]
  D -->|"no"| C["pick icon and colour"]
  C --> W{"ColorRules.conflict(hex, used)<br/>redmean distance &lt; 55 ?"}
  W -->|"too close"| M3["wheel dialog explains why"]
  W -->|"free"| OK["AreaPresets.custom(...) then<br/>repository.addArea (max 10)"]
  classDef n fill:#E3EEE4,stroke:#2F6B40
  class OK n`;
