# 🌤️ Lately — Your life, lately.

> **“How has life been lately?”**  
> A beautifully simple, warm, and friendly Android app designed to help people pause, check in, and understand their life without anxiety, numbers, or complicated charts.

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue.svg)](https://developer.android.com/jetpack/compose)
[![Database](https://img.shields.io/badge/Room-Offline--First-orange.svg)](https://developer.android.com/training/data-storage/room)

---

## 📑 Table of Contents

- [1. Product Philosophy](#1-product-philosophy)
- [2. System Architecture](#2-system-architecture)
- [3. The Signature Visual: The Lately Flower](#3-the-signature-visual-the-lately-flower)
- [4. User Journey & Navigation](#4-user-journey--navigation)
- [5. Core Feature Breakdown](#5-core-feature-breakdown)
  - [🏠 Today Screen](#-today-screen)
  - [➕ 30-Second Daily Check-In](#-30-second-daily-check-in)
  - [📊 Lately (Insights) & Category Detail](#-lately-insights--category-detail)
  - [👤 Profile & Daily Reminders](#-profile--daily-reminders)
- [6. Visual Design System](#6-visual-design-system)
- [7. Project Directory Structure](#7-project-directory-structure)
- [8. Tech Stack & Dependencies](#8-tech-stack--dependencies)
- [9. Getting Started & Running the App](#9-getting-started--running-the-app)
- [10. Testing & Verification](#10-testing--verification)

---

## 1. Product Philosophy

### ❌ What Lately is NOT:
* **Not a productivity app** — No stress, no guilt.
* **Not a habit tracker** — No punishment for missing a day.
* **Not a spreadsheet or medical dashboard** — No overwhelming graphs or radar charts.
* **Not competitive** — No levels, XP, or leaderboards.

### ✅ What Lately IS:
* **Simple enough for a child, clear enough for a grandmother.**
* **Warm and friendly** — Ali Abdaal-style simplicity × friendly wellness companion.
* **Effortless** — A daily check-in that takes only **30 seconds**.
* **Offline-first & private** — All thoughts and data stay securely on your device.

---

## 2. System Architecture

Lately is built with modern Android best practices using **Clean Architecture** and **Unidirectional Data Flow (UDF)**.

```mermaid
graph TD
    subgraph UI Layer ["UI Layer (Jetpack Compose)"]
        TodayScreen["🏠 Today Screen"]
        CheckInFlow["➕ Check-In Flow (Modal)"]
        LatelyScreen["📊 Lately (Insights) Screen"]
        ProfileScreen["👤 Profile & Reminders"]
        FlowerComp["🌸 Lately Flower (Canvas)"]
    end

    subgraph State Layer ["State Management (ViewModels)"]
        TodayVM["TodayViewModel"]
        CheckInVM["CheckInViewModel"]
        LatelyVM["LatelyViewModel"]
        ProfileVM["ProfileViewModel"]
    end

    subgraph Domain Layer ["Domain Layer (Use Cases)"]
        CalcFlower["CalculateFlowerStateUseCase"]
        GetInsights["GetWeeklyInsightsUseCase"]
    end

    subgraph Data Layer ["Data Layer (Room Database)"]
        Repo["LatelyRepository"]
        DB[(LatelyDatabase)]
        UserDao["UserDao"]
        AreaDao["LifeAreaDao"]
        CheckInDao["CheckInDao"]
        GoalDao["GoalDao"]
    end

    subgraph Background ["Background Services"]
        Worker["ReminderWorker (WorkManager)"]
    end

    TodayScreen --> TodayVM
    CheckInFlow --> CheckInVM
    LatelyScreen --> LatelyVM
    ProfileScreen --> ProfileVM

    TodayVM --> CalcFlower
    LatelyVM --> GetInsights
    TodayVM --> Repo
    CheckInVM --> Repo
    LatelyVM --> Repo
    ProfileVM --> Repo

    CalcFlower --> FlowerComp
    Repo --> DB
    DB --> UserDao
    DB --> AreaDao
    DB --> CheckInDao
    DB --> GoalDao

    ProfileVM -.-> Worker
```

---

## 3. The Signature Visual: The Lately Flower

The centerpiece of Lately is **The Lately Flower** (`LatelyFlower.kt`):

```text
        ❤️
    🟦       🟨

 🌿      ☺️      💜

    🟩       🟧
        🌙
```

* **Dynamic Petals**: Each chosen life area becomes an organic rounded petal drawn using cubic bezier curves.
* **Health & Feeling Scaling**: Petals scale proportionally from `0.35f` (*Needs love*) to `1.0f` (*Great*).
* **Center Mood**: A friendly face or status (`😊`, `🌤️`, `🌱`) summarizes overall balance without stressful numbers.
* **Soft Microanimations**:
  * Gentle resting pulse while check-in is pending for today.
  * Soft celebratory bloom upon completing the daily reflection.
* **Interactive**: Tapping any petal opens its **Category Detail** bottom sheet.

---

## 4. User Journey & Navigation

The navigation is intentionally minimal, offering at most **4 tabs** with a prominent center action trigger:

```mermaid
flowchart TD
    AppLaunch([Open Lately]) --> IsOnboarded{Onboarded?}

    %% Onboarding Flow
    IsOnboarded -- No --> Splash[Screen 1: Splash 🌤️]
    Splash --> Hello[Screen 2: Hello Abdullah 👋]
    Hello --> PickAreas[Screen 3: Choose 4-6 Areas ❤️ 💪 📚]
    PickAreas --> SaveProfile[Save Profile & Enter App]

    %% Main App Flow
    IsOnboarded -- Yes --> MainNav[Bottom Navigation Bar]
    SaveProfile --> MainNav

    MainNav --> TabToday["🏠 Today (Current Balance)"]
    MainNav --> TabLately["📊 Lately (Weekly Insights)"]
    MainNav --> TabMe["👤 Me (Settings & Data)"]
    MainNav --> ActionCheckIn{"➕ Check In (Center Button)"}

    %% Check-in Modal
    ActionCheckIn --> Step1["Step 1: Overall Feeling 😞 😕 😐 🙂 😄"]
    Step1 --> Step2["Step 2: Area Feeling Cards (Skip / Select)"]
    Step2 --> Step3["Step 3: Optional Reflection (Voice 🎤 / Text)"]
    Step3 --> Step4["Step 4: Done 🌱 (Celebration Bloom)"]
    Step4 --> TabToday
```

---

## 5. Core Feature Breakdown

### 🏠 Today Screen
* **Time-aware Greeting**: E.g. *"Good morning, Abdullah ☀️"*.
* **Status Headline**: Warm human messages like *"Things are looking good 😊"* or *"You're finding your rhythm 🌱"*.
* **Interactive Lately Flower**: Reflects current daily balance.
* **Primary Action**: Prominent `😊 Check in →` button.
* **Gentle Streak**: Shows active days this week without guilt or pressure.

### ➕ 30-Second Daily Check-In
Designed to be completed in under 30 seconds:
1. **Overall Mood**: Tap one of 5 friendly emoji faces.
2. **Area-by-Area Cards**: One-by-one focused cards with large touch targets and simple language (`Not great`, `Okay`, `Good`, `Great`) plus an explicit `Skip →`.
3. **Optional Reflection**: Write a quick note or tap **Talk instead 🎤** to dictate using Android's native `SpeechRecognizer`.
4. **Completion**: Soft bloom animation with a calm farewell (*"Thanks for checking in. See you tomorrow. 🌱"*).

### 📊 Lately (Insights) & Category Detail
* **Time Toggles**: Switch between `This week` and `This month`.
* **Human Insight Cards**:
  * 🌟 **Going well**: Area where you've felt consistently good.
  * 🌱 **Could use some love**: Gentle highlight of an area that felt tired.
  * ✨ **A small win**: Area showing positive improvement.
* **Category Detail Bottom Sheet**:
  * Clean Mon–Sun weekly bar chart.
  * Summary: *"😊 Mostly good this week. You felt best on Friday."*
  * Gentle mindful intention: *"Walk more — 3 times a week"* with 1-tap check-off.

### 👤 Profile & Daily Reminders
* **Life Areas Manager**: Easily add or toggle life dimensions.
* **Reminders**: Powered by `WorkManager` with simple presets:
  * 🌅 Morning (8:30 AM)
  * ☀️ Afternoon (1:30 PM)
  * 🌙 Evening (8:30 PM)
  * Off
* **My Data**: Includes a **Load sample week 🌻** button to instantly populate 7 days of realistic history, and a **Reset** button.

---

## 6. Visual Design System

The visual style embraces an **editorial, warm, and clutter-free** aesthetic:

| Color Name | Hex Code | Purpose / Area |
|:---|:---|:---|
| **Warm Cream** | `#F7F3EB` | Base app canvas & backgrounds |
| **Dark Text / Button** | `#292521` | High-contrast text & primary actions |
| **Warm Card** | `#FBF8F2` | Gentle surface elements & inputs |
| **Muted Text** | `#7C756B` | Secondary labels & timestamps |
| **Pastel Yellow** | `#FFD35A` | 🌱 Personal Growth |
| **Pastel Pink** | `#F6A6B8` | ❤️ Relationships |
| **Pastel Green** | `#9FBE78` | 💪 Health |
| **Pastel Blue** | `#91A9D6` | 💼 Work |
| **Pastel Purple** | `#B9A6DB` | 📚 Learning |
| **Pastel Orange** | `#FF8A55` | 👨‍👩‍👧 Family |
| **Pastel Mint** | `#A8DADC` | 🧘 Peace |
| **Pastel Lavender** | `#C7B9E5` | 😴 Rest |

---

## 7. Project Directory Structure

```
Lately/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml          # Permissions & launcher activity
│   │   │   ├── res/                         # Strings, icons, colors, themes
│   │   │   └── java/com/lately/app/
│   │   │       ├── LatelyApplication.kt     # App entry & singleton repository
│   │   │       ├── MainActivity.kt          # Compose host activity
│   │   │       ├── data/
│   │   │       │   ├── model/Entities.kt    # Room entities (User, Area, CheckIn, Goal)
│   │   │       │   ├── local/Daos.kt        # Room DAOs with reactive Flow
│   │   │       │   ├── local/LatelyDatabase.kt # SQLite Database + seed callback
│   │   │       │   ├── repository/LatelyRepository.kt # Central data coordinator
│   │   │       │   └── seed/SampleDataGenerator.kt # 7-day demo data generator
│   │   │       ├── domain/
│   │   │       │   ├── model/Models.kt      # FlowerState, PetalData, Insights
│   │   │       │   └── usecase/
│   │   │       │       ├── CalculateFlowerStateUseCase.kt
│   │   │       │       └── GetWeeklyInsightsUseCase.kt
│   │   │       ├── ui/
│   │   │       │   ├── theme/               # Color, Type, Theme
│   │   │       │   ├── components/
│   │   │       │   │   ├── LatelyFlower.kt  # Signature Canvas bloom visual
│   │   │       │   │   ├── BigButton.kt     # Primary high-contrast buttons
│   │   │       │   │   ├── EmojiFaceSelector.kt # Mood & feeling selectors
│   │   │       │   │   └── WeeklyBarChart.kt# Clean Mon-Sun bar visual
│   │   │       │   ├── navigation/          # Routes, BottomBar, LatelyNavHost
│   │   │       │   ├── onboarding/          # Splash, Hello, WhatMatters
│   │   │       │   ├── today/               # TodayScreen & TodayViewModel
│   │   │       │   ├── checkin/             # CheckInFlowScreen & SpeechHelper
│   │   │       │   ├── lately/              # LatelyInsights & CategorySheet
│   │   │       │   └── profile/             # ProfileScreen & ProfileViewModel
│   │   │       └── reminder/                # ReminderWorker & Scheduler
│   │   └── test/java/com/lately/app/
│   │       ├── domain/usecase/CalculateFlowerStateUseCaseTest.kt
│   │       └── domain/usecase/GetWeeklyInsightsUseCaseTest.kt
│   └── build.gradle.kts                     # App module Gradle configuration
├── gradle/
│   ├── libs.versions.toml                   # Version catalog dependencies
│   └── wrapper/                             # Gradle wrapper files
├── build.gradle.kts                         # Root project configuration
├── settings.gradle.kts                      # Module settings
├── gradle.properties                        # JVM & memory configuration
├── .gitignore                               # Standard Android gitignore
└── README.md                                # Project documentation
```

---

## 8. Tech Stack & Dependencies

* **Language**: Kotlin `2.0.20`
* **UI Toolkit**: Jetpack Compose with Material 3
* **Compiler**: Jetpack Compose Compiler `2.0.20`
* **Architecture**: Android Architecture Components (ViewModel, Coroutines, StateFlow)
* **Local Storage**: AndroidX Room Database `2.6.1` with KSP
* **Background Tasks**: AndroidX WorkManager `2.9.1`
* **Target SDK**: Android 35 (Android 15) | **Min SDK**: 26 (Android 8.0)

---

## 9. Getting Started & Running the App

### Prerequisites
* **Android Studio** (Ladybug / Koala or newer recommended).
* **JDK 17 or JDK 21**.

### Quick Run
1. Open Android Studio and choose **Open**.
2. Select the `Lately` folder.
3. Allow Gradle to sync dependencies.
4. Select a connected physical Android device (with USB debugging enabled) or an Android Virtual Device (AVD).
5. Press **Run (▶)** (`Shift + F10`).

### Generating an APK to Install on Your Phone
In Android Studio:
1. Go to **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Once complete, click **locate** in the notification balloon.
3. The APK will be ready at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```
4. Transfer this `.apk` to your phone and install it directly!

---

## 10. Testing & Verification

### Running Automated Unit Tests
Core business logic and calculations have dedicated unit test suites:
* `CalculateFlowerStateUseCaseTest`: Validates petal scaling formulas, mood mappings, and unrated state defaults.
* `GetWeeklyInsightsUseCaseTest`: Tests automated detection of positive highlights, areas needing love, and momentum wins.

**To run the test suite:**
* In Android Studio: Right-click `app/src/test` and select **Run 'Tests in 'test''**.
* Via command line:
  ```bash
  ./gradlew test
  ```

### Instant Visual Testing (Sample Data)
To immediately see the app with rich history:
1. Open **Lately**.
2. Tap **Me 👤 → My data → Load sample week 🌻**.
3. Return to **Today** and **Lately** to see the petals bloom, weekly charts populated, and insights generated!
