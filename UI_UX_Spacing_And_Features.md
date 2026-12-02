# MindBridge App — UI/UX Spacing and Features Documentation

This document outlines the design system tokens, spacing conventions, layout rules, accessibility contrast standards, and feature breakdowns for the `MindBridgeApp`.

---

## 1. Design System, Color Scheme & WCAG Compliance

The app uses a unified design system (`CalmWeek`) built on Jetpack Compose Material 3.

### Color Tokens & Accessibility
- **WCAG AA Compliance:** `PrimaryLight` (`#5B49CD`) ensures an `onPrimary` contrast ratio ≥ 5.2 against white/light backgrounds. `TextSecondaryLight` (`#68657E`) achieves ≥ 4.5 contrast against background surfaces.
- **M3 Color Scheme Completion:** Full definitions for `tertiary`, `outlineVariant`, `surfaceContainer*`, `surfaceTint`, `inverse*`, and `scrim` across both light and dark themes to prevent fallback glitches in Material 3 components (`NavigationBar`, `ModalBottomSheet`, `Card`, `DatePicker`).
- **Subtle Borders:** Card and bottom sheet outlines use `MaterialTheme.colorScheme.outlineVariant` at full alpha for crisp visibility.

### Spacing Tokens (`CalmWeekSpacing`)
Accessed via `MaterialTheme.spacing`:
- **extraSmall (4.dp):** Tight icon/text pairings.
- **small (8.dp):** Inline item gaps and helper text spacing.
- **mediumSmall (12.dp):** Internal chip and compact card padding.
- **medium (16.dp):** Standard screen edge padding and default container padding.
- **mediumLarge (20.dp):** Card padding and bottom sheet internal gaps.
- **large (24.dp):** Major section gaps and form header spacing.
- **extraLarge (32.dp):** Hero spacing above primary CTA buttons.
- **section (40.dp):** Top-level conceptual section divider.
- **majorSection (48.dp):** Heroic header spacing.

### Standardized Layout Rules
1. **Screen horizontal padding:** `MaterialTheme.spacing.medium` (`16.dp`) everywhere.
2. **Padding inside cards:** `MaterialTheme.spacing.medium` (`16.dp`).
3. **Gap between sections:** `MaterialTheme.spacing.large` (`24.dp`).

---

## 2. Insets & System Bar Management

- **Edge-to-Edge:** `enableEdgeToEdge()` initialized at root. `SideEffect` status bar overrides removed to avoid API 35+ conflicts.
- **Single Window Insets Consumption:** The outer Scaffold in `CalmWeekNavHost` sets `contentWindowInsets = WindowInsets(0)` and applies `.consumeWindowInsets(innerPadding)`, preventing doubled status bar or navigation bar insets on inner screens.
- **IME Handling:** Chat input bar uses `WindowInsets.ime.exclude(WindowInsets.navigationBars)` to dock directly above the keyboard without floating.

---

## 3. Core Features & Module Breakdown

### A. Auth Module (`feature/auth`)
- **State Persistence:** Form fields use `rememberSaveable` to preserve user input across screen rotation, dark/light theme toggle, and process death.
- **Spacing:** Clean vertical hierarchy using `spacing.extraLarge` top padding and `spacing.large` form gaps.

### B. Home Dashboard (`feature/home`)
- **Glanceable Overview:** Displays today's study tasks, mood check-ins, and latest stress assessment.
- **Strings Localization:** Time-of-day greetings powered by `res/values/strings.xml`.

### C. Planner & AI Study Planner (`feature/planner`)
- **Lazy List Keys:** Date selectors use `key = { it }` and subject filters use `key = { it.id }` to prevent item flicker during reordering.
- **Timezone Awareness:** Study plan generation sends `timezone = TimeZone.getDefault().id`.
- **AI Summary:** Integrated "Summarize" action to generate AI summaries of study tasks.

### D. Calm Corner (`feature/relaxation`)
- **Frame-Synced Animation:** `GuidedBreathingSection` uses `withFrameNanos` and `SystemClock.elapsedRealtimeNanos()` for smooth 60fps frame-synced breathing cycles without wall-clock drift.
- **State Preservation:** Activity selections and step indexes preserved via `rememberSaveable`.

### E. AI Chat Companion (`feature/chatbot`)
- **Country-Aware Crisis Safety:** Hardcoded US-only numbers replaced with `res/raw/crisis_resources.json` (keyed by `Locale.getDefault().country`) rendered dynamically via `CrisisSupportCard` with direct dial capabilities.
- **Streaming & Retry:** SSE message streaming with idempotent `requestId` fallback.
- **Conversation History:** Categorized filtering including "Wellness", "Planner", and "Voice" transcripts.

### F. AI Voice Assistant (`feature/voice`)
- **On-Device Stream & Remote Inference:** Powered by LiveKit WebRTC and MindBridge AI Service voice agent.
- **Consent & Permissions:** One-time consent dialog ("AI voice assistant, transcribed") and runtime `RECORD_AUDIO` permission request.
- **VoiceOrb Component:** Pulsing visual status indicator with live captions rendered via `MarkdownText`.
- **Access Points:** Accessible via Study Planner top bar and global bottom navigation.

---
*Last updated: Phase 6 Master Prompt Execution.*
