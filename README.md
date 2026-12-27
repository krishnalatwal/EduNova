# EduNova — Offline AI Tutor

Lessons, quizzes, revision and a tutor that work **without internet** —
built for students with poor connectivity.

> **Revival note:** EduNova began as a student project in November 2025
> (Smart India Hackathon problem 25019: quality education for rural areas).
> The original had real architecture but placeholder "AI" and a duplicated
> copy of itself inside the repo. In December 2026 it was revived into one
> production-level, offline-first app. This repository is that revival.

<!-- Screenshots: add docs/screenshots/*.png from a device/emulator run and
     reference them here. None are committed yet — no fake mockups. -->

## Features

- **Offline lesson pack** — 12 real, self-written lessons (Classes 6–8:
  Maths, Science, English, Social Science) seeded into Room, each with an
  English + हिन्दी summary, full content and a 4-question quiz with explanations.
- **Full learning loop** — onboarding → recommended next lesson → read/listen
  (text-to-speech, en-IN/hi-IN) → quiz with instant scoring and explanations
  → XP/streaks/badges → subject mastery → revision flashcards.
- **Adaptive difficulty** — transparent rules over recent quiz scores suggest
  Beginner/Intermediate/Advanced. Honestly a rules engine, **not** a fake
  "on-device ML model" (the 2025 version claimed one that never existed).
- **Gamification** — XP, triangular levels, daily streaks, 7 badges, all
  wired to real events and unit-tested.
- **Bookmarks, search, filters** — by subject, class, or bookmarked only.
- **Tutor** — offline answers grounded in the lesson pack by default.
  Optional: paste your own free Groq API key in Profile for open-ended
  answers; the key is encrypted with AndroidKeyStore and never leaves the
  device. No key is embedded in the app. (The old "AI generates lessons with
  real YouTube URLs" feature was removed — generated links are hallucinations.)
- **Parent/teacher view** — completion, scores, streak, strongest/weakest
  subject, generated on-device. Nothing is uploaded.
- **Leaderboard** — local demo classmates (labelled); real one arrives with
  the optional Supabase phase.
- **No account, no ads, no tracking.** Progress lives only on the phone.

## Architecture

Single-activity Jetpack Compose (Material 3) + Room, manual dependency
container (no DI framework), explicit navigation state.

```
app/src/main/java/com/edunova/
├── MainActivity.kt          # routes + bottom navigation
├── EduNovaApplication.kt    # manual DI container, seeding
├── domain/
│   ├── AdaptiveEngine.kt    # difficulty/mastery/next-lesson (unit-tested)
│   ├── Gamification.kt      # XP/levels/streaks/badges (unit-tested)
│   └── QuizEngine.kt        # scoring (unit-tested)
├── data/
│   ├── Entities.kt / Daos.kt / EduNovaDatabase.kt  # Room
│   ├── SeedData.kt          # offline lesson pack (data, not code paths)
│   ├── EduNovaRepository.kt # XP/streak/badge event wiring
│   ├── SecureKeyStore.kt    # AndroidKeyStore AES-GCM for user's API key
│   └── TutorService.kt      # offline FAQ + optional Groq
└── ui/                      # Compose screens, ViewModel + design system
    ├── Theme.kt             # palette, typography (Fredoka/Nunito), shapes
    ├── DesignComponents.kt  # chunky components, XP ring, badge shelf, chart
    ├── SubjectArt.kt        # subject colours + Canvas illustrations
    └── Celebration.kt       # Lottie celebration + Canvas confetti
```

Removed from the 2025 version: nested duplicate project copy, Firebase
(Auth/Firestore/Storage/Functions), Hilt/kapt, ARCore, CameraX, TensorFlow
Lite, ML Kit, Gemini SDK, and the committed `google-services.json`
(now git-ignored). Everything removed was unused or placeholder.

## Design

"Warm chunky learning" — a playful but premium design system built for
students, with zero emoji anywhere in the UI.

- **Palette** — warm cream paper, deep plum ink, indigo primary, coral and
  amber accents. Dark mode is an intentional warm plum-night variant, not
  grey-black.
- **Shape language** — chunky 20–36dp radii, thick ink borders and hard
  offset shadows. Buttons physically press down into their shadow.
- **Typography** — Fredoka (display/headlines/numbers) + Nunito (body),
  downloadable Google Fonts preloaded via the manifest, with automatic
  platform-font fallback when Play services cannot serve them (the app is
  offline-first, so first launch never depends on fonts downloading).
- **Subject identity** — every subject has its own colour and a
  hand-drawn Canvas illustration (Maths fraction pie and shapes, Science
  flask and atom, English open book, Hindi diya, Social Science globe).
  No network images; Coil is deliberately not used because all artwork is
  drawn on-device.
- **Motion** — XP level ring, flickering streak flame, animated counters,
  segmented quiz progress, immediate answer feedback (green pop / red
  shake + explanation), 3D-flip revision flashcards, leaderboard podium
  with a drawn crown, badge shelf with ribbon medals, Canvas mastery
  chart, and a Lottie star-burst + Canvas confetti celebration on quiz
  results (hand-authored Lottie assets in `assets/lottie/`).
- **Components** — `ui/Theme.kt` (tokens), `ui/DesignComponents.kt`
  (ChunkyButton/Card/Chip, XpRing, StreakFlame, BadgeShelf,
  ProgressChart, EmptyState, AnimatedCounter), `ui/SubjectArt.kt`
  (subject palettes + Canvas art), `ui/Celebration.kt` (Lottie +
  confetti). Icons are Material Icons Extended throughout.
- **Libraries added for the redesign** — `lottie-compose 6.6.0` and
  `androidx.compose.ui:ui-text-google-fonts` (BOM-managed). Haze (glass
  blur) was evaluated and skipped: translucent chunky bars give the same
  feel without the API risk on Compose 1.7.

## Toolchain

Matched set, verified together on the author's Vault app — do not bump one
in isolation: **AGP 8.13.2 · Kotlin/KSP 2.2.10 · Room 2.7.2 · compileSdk 36 ·
targetSdk 35 · minSdk 24 · Gradle 8.14.3 · JDK 17**.
(minSdk stays low for older/rural devices, as in the original.)

## Setup

1. Open this folder in Android Studio (latest stable).
2. Let Gradle sync.
3. Run on an emulator or device (Android 7.0+). The lesson pack seeds itself.
4. Create a profile and learn — no account or internet needed.
5. Optional online tutor: Profile → paste a free Groq API key
   (console.groq.com). Remove it any time; offline tutor takes over.

Run unit tests: `./gradlew testDebugUnitTest`

## Optional cloud sync (Supabase)

Not required. For progress sync / a real leaderboard:

1. Create a free Supabase project (no card for the free tier).
2. Run [`supabase/schema.sql`](supabase/schema.sql): public lesson catalogue,
   owner-only progress with RLS + grants, leaderboard function that exposes
   only display name + XP.
3. Mirror repository writes behind `EduNovaRepository`; UI unchanged.
   Never ship the service-role/secret key in the app.
4. Children's data: minimum collection, parent consent before any real
   deployment with minors.

## Roadmap

- More lesson packs (Classes 5–10, more subjects) as pure data
- Hindi full-content lessons; more Indian languages
- Downloadable packs + Supabase sync / real leaderboard
- Voice questions (speech-to-text) for the tutor
- Teacher dashboard for classroom use
- Play Store release (needs Play Console + closed testing)

## Licence

Personal portfolio project. Lesson content written for this project,
aligned to NCERT topics.
