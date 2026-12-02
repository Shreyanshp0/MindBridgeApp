# CALMWEEK

## Android Frontend -- Software Requirements Specification and UI/UX Design Document

**Project:** CalmWeek -- Student Wellness and Exam Stress Management
Application\
**Platform:** Android\
**Development Framework:** Kotlin + Jetpack Compose\
**Architecture:** MVVM + Clean Architecture\
**Document Version:** 1.0\
**Document Type:** Frontend SRS and UI/UX Specification\
**Target Audience:** Android Developers, UI/UX Designers, Project
Evaluators

------------------------------------------------------------------------

# 1. Introduction

## 1.1 Purpose

This document defines the frontend requirements, interface structure,
visual design system, navigation flow, screen specifications, and
interaction guidelines for the CalmWeek Android application.

The purpose is to establish a consistent frontend development standard
so that all application screens follow the same design language and
interaction patterns.

## 1.2 Product Overview

CalmWeek is a student-focused wellness application designed to help
students monitor their emotional well-being, manage examination-related
stress, organize study schedules, and access personalized wellness
support.

The Android application will provide an intuitive interface through
which students can:

-   Record daily moods and stress levels.
-   Complete wellness assessments.
-   Interact with an AI wellness assistant.
-   Manage subjects, examinations, and study schedules.
-   Access relaxation activities.
-   Monitor wellness trends and study progress.

## 1.3 Target Users

Primary users are college and university students who experience
academic pressure, especially during examination periods.

## 1.4 Frontend Technology Stack

  -----------------------------------------------------------------------
  Component                           Technology
  ----------------------------------- -----------------------------------
  Programming Language                Kotlin

  UI Framework                        Jetpack Compose

  Design System                       Material 3 with custom styling

  Architecture                        MVVM

  Navigation                          Navigation Compose

  State Management                    ViewModel + StateFlow

  Dependency Injection                Hilt

  Networking                          Retrofit + OkHttp

  Local Database                      Room

  Secure Preferences                  DataStore + Android Keystore-backed
                                      token storage

  Image Loading                       Coil

  Charts                              Vico

  Background Tasks                    WorkManager

  Asynchronous Operations             Kotlin Coroutines
  -----------------------------------------------------------------------

------------------------------------------------------------------------

# 2. Frontend Design Philosophy

## 2.1 Design Concept

CalmWeek will follow a combination of three design philosophies:

1.  **Modern Wellness UI:** Soft colors, clean layouts, readable
    typography, and visually calming elements.
2.  **Bento Grid Layout:** Information presented in modular cards with
    different sizes and priorities.
3.  **Neo-Brutalist Accents:** Strong typography, distinctive borders,
    occasional bold accent elements, and clear visual hierarchy.

The application should look modern, friendly, and engaging rather than
resembling a conventional medical application.

## 2.2 Design Principles

-   Simplicity: Important information should be accessible without
    navigating through multiple screens.
-   Emotional comfort: Avoid aggressive colors, excessive animations,
    and visually overwhelming layouts.
-   Consistency: Reuse components, spacing, typography, and colors.
-   Clarity: Every action should have an understandable purpose.
-   Accessibility: Support readable text, sufficient contrast, and
    accessible touch targets.
-   Responsiveness: Support different Android screen sizes.
-   Feedback: Every important user interaction should provide visible
    feedback.

------------------------------------------------------------------------

# 3. Color Theme and Design Tokens

## 3.1 Primary Color Palette

The application will use a Lavender + Mint + Warm Neutral color palette.

  Token             Hex Code    Usage
  ----------------- ----------- ------------------------------------------
  Primary           `#8B7CF6`   Primary buttons, active navigation
  Primary Dark      `#6957D9`   Darker primary elements
  Primary Light     `#EAE6FF`   Highlighted cards and backgrounds
  Secondary         `#79C9B5`   Wellness indicators and positive actions
  Secondary Light   `#DDF5EC`   Success cards and relaxation sections
  Background        `#F8F7FC`   Main application background
  Surface           `#FFFFFF`   Cards and dialogs
  Surface Variant   `#F0EEF7`   Secondary cards and input backgrounds
  Text Primary      `#252238`   Headings and primary content
  Text Secondary    `#77748B`   Descriptions and supporting information
  Border            `#E6E2EF`   Card outlines and separators
  Error             `#D95765`   Error states
  Warning           `#E9A64B`   Warnings and elevated indicators
  Success           `#4B9C7B`   Positive states

## 3.2 Stress Indicator Colors

These colors are reserved for informational wellness indicators.

  Indicator   Color    Hex
  ----------- -------- -----------
  Low         Green    `#4B9C7B`
  Moderate    Yellow   `#E9B949`
  Elevated    Orange   `#E98B4A`
  High        Red      `#D95765`

Stress indicators must always include text labels or icons, not color
alone.

## 3.3 Dark Theme

A dark theme may be implemented as a secondary theme.

  Token             Hex Code
  ----------------- -----------
  Background        `#151421`
  Surface           `#211F30`
  Surface Variant   `#302D42`
  Primary           `#A69AFF`
  Secondary         `#88D9C0`
  Text Primary      `#F5F3FC`
  Text Secondary    `#B5B0C7`
  Border            `#403C53`

The application should support light mode and dark mode using
centralized Material 3 color schemes.

## 3.4 Typography

Recommended font family: **Inter** or the Android default Roboto.

  Style               Size Weight     Usage
  ----------------- ------ ---------- -------------------------
  Display Large       32sp Bold       Main dashboard greeting
  Headline Large      28sp Bold       Page headings
  Headline Medium     24sp SemiBold   Section headings
  Title Large         20sp SemiBold   Card titles
  Title Medium        16sp SemiBold   Component headings
  Body Large          16sp Normal     Main content
  Body Medium         14sp Normal     Supporting text
  Label Large         14sp Medium     Buttons
  Label Small         12sp Medium     Metadata

All text sizes should respect Android font scaling.

## 3.5 Spacing System

Use a consistent 4dp-based spacing system.

  Token     Value
  ------- -------
  XS          4dp
  SM          8dp
  MD         12dp
  LG         16dp
  XL         24dp
  XXL        32dp
  XXXL       40dp

## 3.6 Shape and Elevation

  Component             Corner Radius
  ------------------- ---------------
  Small Buttons                  12dp
  Input Fields                   14dp
  Standard Cards                 20dp
  Large Bento Cards              24dp
  Dialogs                        24dp
  Bottom Sheets                  28dp

Use subtle shadows and borders. Avoid excessive elevation.

------------------------------------------------------------------------

# 4. Application Navigation Architecture

## 4.1 Navigation Structure

The application will use a bottom navigation bar with four primary
destinations:

1.  Home
2.  Insights
3.  AI Support
4.  Profile

Other modules will be accessible through their respective dashboard
cards or navigation actions.

## 4.2 Navigation Flow

``` text
Splash Screen
  └── Onboarding
       └── Authentication
            └── Home Dashboard

Home Dashboard:
  ├── Daily Mood Check-in
  ├── Stress Assessment
  ├── Study Planner
  ├── Relaxation Zone
  └── Wellness Overview

Bottom Navigation:
  ├── Home
  ├── Insights
  ├── AI Support
  └── Profile
```

## 4.3 Navigation Guidelines

-   Preserve the user's state when switching between primary
    destinations.
-   Avoid unnecessary navigation stack duplication.
-   Provide clear back navigation.
-   Display confirmation before destructive actions.
-   Prevent accidental loss of unsaved forms.
-   Support system back gestures.

------------------------------------------------------------------------

# 5. Functional Requirements -- Screen Specifications

## FR-01: Splash Screen

**Purpose:** Introduce CalmWeek and initialize the application.

UI Components: - CalmWeek logo. - Application name. - Tagline: Stay
Calm. Study Smart. Feel Better. - Subtle animated logo or background.

Behavior: - Initialize application dependencies. - Check authentication
status. - Navigate to onboarding or dashboard.

## FR-02: Onboarding Screens

**Purpose:** Introduce the application's primary capabilities.

Three onboarding pages:

**Page 1 -- Understand Your Mood**\
Explain daily mood tracking and wellness monitoring.

**Page 2 -- Study Without Overwhelming Yourself**\
Introduce the study planner and time management features.

**Page 3 -- Your Personal Wellness Companion**\
Introduce the AI assistant and relaxation resources.

UI Components: - Illustration. - Heading. - Short description. - Page
indicator. - Skip button. - Continue button. - Get Started button.

## FR-03: Authentication

Screens: - Login. - Registration. - Forgot Password.

Login Components: - Email field. - Password field. - Show/hide
password. - Login button. - Registration navigation. - Forgot password
link.

Registration Components: - Full name. - Email. - Password. - Confirm
password. - Course. - Semester. - Terms and privacy consent.

Validation: - Valid email format. - Required fields. - Password
requirements. - Matching passwords. - Backend error handling.

## FR-04: Home Dashboard

**Purpose:** Provide a centralized overview of the student's wellness
and study activities.

Dashboard Layout:

1.  **Greeting Section**
    -   Personalized greeting.
    -   Current date.
    -   Profile avatar.
2.  **Mood Check-in Card**
    -   Daily mood question.
    -   Five mood choices.
    -   Check-in action.
3.  **Wellness Overview**
    -   Latest stress indicator.
    -   Energy level.
    -   Weekly mood summary.
4.  **Study Overview**
    -   Today's planned study time.
    -   Completed study sessions.
    -   Pending tasks.
5.  **Quick Actions**
    -   Start Assessment.
    -   Study Planner.
    -   Relaxation Zone.
    -   AI Support.
6.  **Recommendation Card**
    -   Personalized recommendation.
    -   Short explanation.
    -   Relevant action.

The dashboard should prioritize mood check-in and the most relevant next
action.

## FR-05: Daily Mood Check-in

UI Components: - Mood selection cards. - Stress slider (1--10). - Energy
slider. - Sleep quality selector. - Emotion tags. - Optional journal
text field. - Submit button.

Mood Categories: - Very Happy - Happy - Neutral - Sad - Overwhelmed

Interaction: - Selected mood card should have a visible active state. -
Sliders should display their current values. - Submission should show a
loading state. - Successful submission should display confirmation. -
Previously submitted daily entries should be viewable.

## FR-06: Stress Assessment

UI Components: - Assessment introduction. - Progress indicator. -
Question text. - Answer options. - Previous and Next buttons. - Submit
Assessment button.

Requirements: - Display one question at a time. - Save selected answers
while navigating. - Prevent submission with unanswered required
questions. - Display assessment results after successful submission. -
Display indicator, score and recommendations. - Provide assessment
history.

The frontend must not independently alter the backend scoring result.

## FR-07: AI Wellness Assistant

UI Components: - Chat header. - Assistant avatar. - Message bubbles. -
Text input. - Send button. - Typing indicator. - Suggested prompt
chips. - Conversation history.

Example suggested prompts: - I am feeling stressed. - Help me organize
my study schedule. - Suggest a relaxation exercise. - I cannot
concentrate today.

Requirements: - Display user and assistant messages distinctly. -
Support scrolling conversation history. - Handle network errors. -
Display an appropriate loading state. - Provide clear AI identity
disclosure. - Display human-support guidance when appropriate.

## FR-08: Study Planner

Screens: - Study Dashboard. - Add Subject. - Add Topic. - Exam
Schedule. - Study Session. - Task Details.

Study Dashboard Components: - Upcoming examinations. - Subject cards. -
Progress indicators. - Today's tasks. - Add Study Plan button.

Study Session Components: - Subject and topic. - Session duration. -
Start and pause controls. - Complete session action. - Session summary.

Requirements: - Add, update and delete subjects. - Create and manage
topics. - Track completion. - Display upcoming deadlines. - Allow missed
tasks to be rescheduled.

## FR-09: Relaxation Zone

Sections: - Breathing Exercises. - Mindfulness. - Meditation. - Sleep
and Rest Tips.

Breathing Exercise UI: - Animated circular breathing indicator. -
Inhale, Hold and Exhale instructions. - Session timer. - Pause and Exit
controls.

Requirements: - Provide accessible instructions. - Avoid forced or
uncomfortable breathing patterns. - Allow users to stop exercises at any
time.

## FR-10: Insights and Analytics

Sections: - Weekly Mood Trend. - Stress Indicator History. - Study
Hours. - Study Completion. - Sleep Quality. - Wellness Activity History.

UI Components: - Line charts. - Bar charts. - Summary cards. - Date
filters. - Empty-state messages.

Requirements: - Show only data available for the selected period. -
Indicate missing information. - Avoid drawing conclusions from
insufficient data. - Support weekly and monthly views.

## FR-11: Profile and Settings

Components: - Profile information. - Academic information. - Study
preferences. - Notification preferences. - Theme selection. - Privacy
settings. - Data deletion. - Logout.

------------------------------------------------------------------------

# 6. UI Component Library

Create reusable composables instead of implementing similar components
separately on every screen.

Recommended reusable components:

-   `CalmWeekButton`
-   `CalmWeekTextField`
-   `CalmWeekCard`
-   `BentoCard`
-   `MoodSelector`
-   `StressIndicator`
-   `ProgressCard`
-   `SectionHeader`
-   `RecommendationCard`
-   `SubjectCard`
-   `ChatMessageBubble`
-   `EmptyState`
-   `LoadingIndicator`
-   `ErrorState`
-   `PrimaryBottomNavigation`
-   `ConfirmationDialog`

All reusable components should accept appropriate parameters for text,
colors, icons, state and callbacks.

------------------------------------------------------------------------

# 7. Frontend State Management

Use MVVM architecture.

Each feature should maintain its own UI state using StateFlow.

Recommended UI states:

-   Loading
-   Success
-   Empty
-   Error

Example:

**MoodUiState:** - selectedMood - stressLevel - energyLevel -
sleepQuality - isSubmitting - errorMessage - submissionSuccess

The UI should observe state changes rather than directly accessing
database or network services.

Use one-way data flow:

``` text
User Action
    ↓
ViewModel
    ↓
Use Case
    ↓
Repository
    ↓
Data Source
    ↓
Updated UI State
```

------------------------------------------------------------------------

# 8. Frontend Non-Functional Requirements

## 8.1 Performance

-   Avoid unnecessary recompositions.
-   Use LazyColumn and LazyGrid for large collections.
-   Load charts and historical data efficiently.
-   Avoid blocking the main thread.
-   Provide immediate interaction feedback.

## 8.2 Accessibility

-   Provide meaningful content descriptions.
-   Maintain sufficient color contrast.
-   Support font scaling.
-   Ensure touch targets are approximately 48dp or larger.
-   Do not rely exclusively on color to communicate information.

## 8.3 Responsiveness

-   Support different Android screen sizes.
-   Use adaptive layouts for larger screens.
-   Prevent content overflow.
-   Support portrait orientation as the primary layout.

## 8.4 Reliability

-   Display appropriate loading and error states.
-   Preserve unsaved data when practical.
-   Handle connectivity failures.
-   Support offline mood entry and synchronization.

## 8.5 Security and Privacy

-   Do not store passwords locally.
-   Protect authentication tokens.
-   Do not expose API secrets in the application.
-   Provide user control over personal data.
-   Obtain consent before transmitting sensitive wellness information.

------------------------------------------------------------------------

# 9. Screen Design and Layout Standards

## 9.1 Dashboard

-   Scrollable vertical layout.
-   16dp horizontal padding.
-   24dp card corner radius.
-   Modular bento grid.
-   Bottom navigation fixed to the bottom.

## 9.2 Forms

-   Clear heading and instructions.
-   Consistent text fields.
-   Visible validation errors.
-   Primary action positioned consistently.
-   Keyboard-aware scrolling.

## 9.3 Chat Interface

-   Full-height conversation layout.
-   Scrollable message area.
-   Fixed message composer.
-   Distinct user and assistant bubbles.

## 9.4 Analytics

-   Summary cards above charts.
-   Clear labels and legends.
-   Consistent chart colors.
-   Date filters.

## 9.5 Modal and Dialogs

-   Rounded corners.
-   Clear title.
-   Concise explanation.
-   Explicit action buttons.

------------------------------------------------------------------------

# 10. Frontend Acceptance Criteria

  Module           Acceptance Criteria
  ---------------- ---------------------------------------------------------
  Authentication   Student can register and log in successfully
  Dashboard        Displays user information and available wellness data
  Mood Tracking    Student can submit and view mood entries
  Assessment       Student can complete the assessment and view results
  AI Assistant     Student can send and receive messages
  Study Planner    Student can create and manage study plans
  Relaxation       Student can access and complete relaxation activities
  Analytics        Available historical information is displayed correctly
  Profile          Student can update preferences
  Navigation       All primary destinations are accessible
  Offline          Eligible records can be stored and synchronized later

------------------------------------------------------------------------

# 11. Suggested Frontend Project Structure

``` text
com.calmweek.app/
│
├── core/
│   ├── common/
│   ├── navigation/
│   ├── theme/
│   ├── components/
│   ├── database/
│   ├── network/
│   └── datastore/
│
├── feature/
│   ├── splash/
│   ├── onboarding/
│   ├── auth/
│   ├── home/
│   ├── mood/
│   ├── assessment/
│   ├── chatbot/
│   ├── planner/
│   ├── relaxation/
│   ├── insights/
│   └── profile/
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
├── data/
│   ├── local/
│   ├── remote/
│   ├── repository/
│   └── mapper/
│
└── MainActivity.kt
```

Each feature should contain its own: - `screen/` - `components/` -
`viewmodel/` - `state/`

------------------------------------------------------------------------

# 12. Development Milestones

**Milestone 1:** Design system, project setup, splash and onboarding.

**Milestone 2:** Authentication and navigation.

**Milestone 3:** Dashboard and daily mood tracking.

**Milestone 4:** Stress assessment.

**Milestone 5:** Study planner.

**Milestone 6:** AI assistant.

**Milestone 7:** Relaxation zone and analytics.

**Milestone 8:** Offline support, testing and UI refinement.

------------------------------------------------------------------------

# 13. Final Design Guidelines

Every new screen must follow the centralized color palette, typography,
spacing, corner radius and component standards.

Avoid: - Excessive gradients. - Too many colors on one screen. -
Unnecessary decorative animations. - Overcrowded dashboards. -
Inconsistent button styles. - Excessive card nesting. - Fake or randomly
generated wellness statistics.

The application should communicate calmness, clarity, trust and
simplicity.

## Final Design Identity

  Attribute         Specification
  ----------------- ----------------------------------------------------
  Product           CalmWeek
  Tagline           Stay Calm. Study Smart. Feel Better.
  Design Language   Modern Wellness + Bento UI + Neo-Brutalist Accents
  Primary Color     Lavender (`#8B7CF6`)
  Secondary Color   Mint (`#79C9B5`)
  Background        Warm Off-white (`#F8F7FC`)
  Framework         Kotlin + Jetpack Compose
  Architecture      MVVM + Clean Architecture

------------------------------------------------------------------------

**End of Document -- Version 1.0**

---

# 14. Modular Frontend Implementation Standards

## 14.1 Objective

CalmWeek must be implemented as a modular Android application. UI components should be reusable across multiple screens and features rather than being tightly coupled to one screen.

For example, a common button, text field, loading indicator, error panel, confirmation dialog, mood selector, and wellness card should be implemented once and configured through parameters wherever required.

The goal is to achieve:
- Reusability across screens.
- Consistent visual design.
- Easier maintenance and testing.
- Clear separation of UI, state, business logic, and data access.
- Independent development of features by two team members.

## 14.2 Recommended Module Structure

Start with a single Android application module and organize code by feature and shared responsibility. Gradle multi-module separation can be introduced later if the project grows.

```text
com.calmweek.app/
│
├── app/
│   ├── MainActivity.kt
│   └── CalmWeekApplication.kt
│
├── core/
│   ├── designsystem/
│   │   ├── theme/
│   │   ├── typography/
│   │   ├── shapes/
│   │   └── color/
│   ├── ui/
│   │   ├── components/
│   │   ├── dialogs/
│   │   ├── bottomsheet/
│   │   ├── feedback/
│   │   └── preview/
│   ├── navigation/
│   ├── common/
│   ├── database/
│   ├── network/
│   └── datastore/
│
├── feature/
│   ├── splash/
│   ├── onboarding/
│   ├── auth/
│   ├── home/
│   ├── mood/
│   ├── assessment/
│   ├── chatbot/
│   ├── planner/
│   ├── relaxation/
│   ├── insights/
│   ├── profile/
│   └── location/
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
└── data/
    ├── local/
    ├── remote/
    ├── repository/
    └── mapper/
```

Each feature should own its screen, components that are only used by that feature, ViewModel, UI state, and UI events. Components that are genuinely shared should live in `core/ui` or `core/designsystem`.

## 14.3 Reusable Component Rules

Every reusable composable should:
- Accept data and callbacks as parameters.
- Avoid making API or database calls.
- Avoid owning business logic.
- Avoid hardcoding screen-specific content.
- Expose state through parameters where practical.
- Provide previews for important variants.
- Support loading, enabled, disabled, selected, and error states where applicable.
- Use centralized design tokens rather than arbitrary colors and dimensions.

Prefer state-hoisted components. The parent screen or ViewModel owns the state and passes the current value and event callback into the component.

Example:

```kotlin
@Composable
fun CalmWeekPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(text = text)
        }
    }
}
```

Example usage on different screens:

```kotlin
CalmWeekPrimaryButton(
    text = "Save Mood",
    onClick = viewModel::submitMood,
    isLoading = uiState.isSubmitting
)

CalmWeekPrimaryButton(
    text = "Create Study Plan",
    onClick = viewModel::createPlan
)
```

## 14.4 Shared Component Inventory

| Component | Responsibility | Reuse locations |
|---|---|---|
| `CalmWeekPrimaryButton` | Main action button | All feature screens |
| `CalmWeekOutlinedButton` | Secondary action | Forms and dialogs |
| `CalmWeekTextField` | Standard text input | Login, profile, planner |
| `CalmWeekPasswordField` | Password input and visibility | Authentication |
| `CalmWeekCard` | Standard surface and padding | Dashboard and feature screens |
| `BentoCard` | Highlighted dashboard card | Home and insights |
| `SectionHeader` | Title, subtitle and optional action | All dashboards |
| `MoodSelector` | Select a mood | Mood check-in and relevant summaries |
| `StressIndicator` | Display a labelled indicator | Dashboard and assessment |
| `ProgressCard` | Display progress and supporting text | Planner and analytics |
| `RecommendationCard` | Display a recommendation and action | Home and insights |
| `SubjectCard` | Display subject and progress | Study planner |
| `ChatMessageBubble` | Render user or assistant message | AI support |
| `LoadingState` | Standard loading presentation | All data-driven screens |
| `ErrorState` | Error message and retry action | All data-driven screens |
| `EmptyState` | Empty collection guidance | History, planner, insights |
| `ConfirmDialog` | Confirm a destructive or important action | Profile and planner |
| `CalmWeekBottomSheet` | Shared bottom-sheet styling | Filters and quick actions |
| `PrimaryBottomNavigation` | Main app navigation | Main application shell |

Do not force every component into the shared library. A component used by only one feature should remain inside that feature until reuse is justified.

---

# 15. Required Android Syllabus Integration

The implementation must deliberately apply the methods and concepts listed in the supplied **CSE226: Android App Deployment, Session 2026–27** syllabus.

The syllabus identifies six units and practical experiments. The following mapping explains where each topic will be used in CalmWeek.

## 15.1 Unit I – Advanced Jetpack Compose UI Development

Syllabus topics:
- Material 3 Components.
- Bottom Sheets, Dialogs and Alert Dialogs.
- LaunchedEffect, DisposableEffect and SideEffect.
- Compose Animation APIs.
- Custom Composable Design Patterns.
- UI Performance Optimization.
- Responsive UI Development.

CalmWeek implementation:

| Syllabus concept | Application |
|---|---|
| Material 3 Components | Buttons, cards, navigation, text fields, sliders and app bars |
| Bottom Sheets | Mood details, filters, quick actions and session options |
| Dialogs and Alert Dialogs | Delete confirmation, logout confirmation and important warnings |
| `LaunchedEffect` | Load screen-specific data when a screen enters composition; run lifecycle-safe UI coroutine work |
| `DisposableEffect` | Register and unregister listeners or observers that need cleanup |
| `SideEffect` | Publish Compose state to non-Compose objects after successful composition when appropriate |
| Compose Animation APIs | Mood selection feedback, progress changes, breathing animation and screen transitions |
| Custom Composable Design Patterns | Shared buttons, cards, selectors and feedback components |
| UI Performance Optimization | Stable UI models, lazy lists, keys and avoiding unnecessary recomposition |
| Responsive UI | Adapt layouts to compact and expanded window sizes |

Effect usage must be intentional:
- Do not use `LaunchedEffect` as a replacement for ViewModel business logic.
- Do not put network requests directly in reusable UI components.
- Use `DisposableEffect` only when a resource or listener needs cleanup.
- Use `SideEffect` only for synchronizing Compose state with external non-Compose objects.

## 15.2 Unit II – Kotlin Coroutines and Reactive Programming

Syllabus topics:
- Coroutine Basics.
- Coroutine Scopes and Context.
- Dispatchers.
- Structured Concurrency.
- Suspending Functions.
- Cancellation and Timeouts.
- Exception Handling.
- Flow, StateFlow and SharedFlow.
- Flow Operators.
- Coroutines with Compose.

CalmWeek implementation:

| Concept | Application |
|---|---|
| Coroutines | Network and database operations |
| CoroutineScope | Lifecycle-aware asynchronous work |
| Dispatchers.IO | Database and network-bound operations where required |
| Structured Concurrency | Keep child tasks tied to their owning scope |
| Suspending Functions | Repository functions for asynchronous operations |
| Cancellation | Cancel obsolete searches and screen-specific work |
| Timeouts | Bound network operations and other operations that may hang |
| Exception Handling | Map failures into clear UI states |
| Flow | Observe Room database changes |
| StateFlow | Expose current screen state from ViewModels |
| SharedFlow | Deliver one-time UI events such as navigation or snackbar messages |
| Flow Operators | Use `map`, `filter`, `combine`, `catch`, `onEach` and `distinctUntilChanged` where appropriate |
| Coroutines with Compose | Collect state with lifecycle-aware collection |

Recommended ViewModel pattern:

```kotlin
data class MoodUiState(
    val isLoading: Boolean = false,
    val selectedMood: String? = null,
    val stressLevel: Int = 1,
    val errorMessage: String? = null
)

class MoodViewModel(
    private val submitMood: SubmitMoodUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoodUiState())
    val uiState: StateFlow<MoodUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<MoodUiEvent>()
    val events = _events.asSharedFlow()

    fun submit() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                submitMood()
                _events.emit(MoodUiEvent.SubmissionSuccessful)
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Unable to save mood. Please try again.")
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}

sealed interface MoodUiEvent {
    data object SubmissionSuccessful : MoodUiEvent
}
```

The example is illustrative. Production code should distinguish cancellation from ordinary failures and should not swallow `CancellationException`.

## 15.3 Unit III – Android Architecture Components

Syllabus topics:
- MVVM Architecture.
- ViewModel.
- Lifecycle-Aware Components.
- State Management.
- State Hoisting.
- SavedStateHandle.
- Repository Pattern.
- Single Source of Truth.
- UI State and Business State Management.

CalmWeek implementation:

- Every feature screen should have a corresponding ViewModel when it owns screen-level state or business interactions.
- ViewModels should survive configuration changes.
- Use lifecycle-aware state collection in Compose.
- Use state hoisting for reusable UI components.
- Use `SavedStateHandle` for small pieces of state that should survive process recreation, such as a selected subject ID or current assessment question.
- Keep business rules in domain use cases or domain services, not in composables.
- Repositories should abstract local and remote data sources.
- Room should be the source of truth for locally persisted offline-first records; remote updates should be reconciled into the local store.

Suggested feature pattern:

```text
Mood Feature
│
├── presentation/
│   ├── MoodScreen.kt
│   ├── MoodViewModel.kt
│   ├── MoodUiState.kt
│   └── MoodUiEvent.kt
│
├── domain/
│   └── SubmitMoodUseCase.kt
│
└── data/
    └── MoodRepositoryImpl.kt
```

State hoisting example:

```kotlin
@Composable
fun MoodSelector(
    selectedMood: Mood?,
    onMoodSelected: (Mood) -> Unit
) {
    // Render choices.
    // Do not keep a second independent copy of selectedMood here.
}
```

The screen owns the state and passes it down:

```kotlin
MoodSelector(
    selectedMood = uiState.selectedMood,
    onMoodSelected = viewModel::selectMood
)
```

## 15.4 Unit IV – Local Data Persistence and Offline Storage

Syllabus topics:
- Room Database Architecture.
- Entities.
- Data Access Objects.
- Relationships.
- Type Converters.
- Database Migration.
- Room with Flow.
- Data Synchronization Concepts.
- Offline-First Application Development.

CalmWeek implementation:

Room should store data needed for offline access and synchronization.

Suggested entities:
- `MoodEntryEntity`
- `AssessmentEntity`
- `StudyPlanEntity`
- `StudySessionEntity`
- `JournalEntryEntity`
- `PendingSyncEntity`

Suggested DAO responsibilities:
- Insert and update mood entries.
- Observe mood history using Flow.
- Retrieve assessments.
- Observe study plans.
- Update session completion.
- Retrieve pending synchronization records.

Example DAO:

```kotlin
@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MoodEntryEntity)

    @Query(
        "SELECT * FROM mood_entries " +
        "WHERE userId = :userId ORDER BY entryDate DESC"
    )
    fun observeMoodHistory(userId: String): Flow<List<MoodEntryEntity>>
}
```

Offline-first synchronization requirements:

1. Save eligible user actions to Room first.
2. Mark unsynchronized records as pending.
3. Schedule synchronization when network connectivity is available.
4. Send pending records to the backend.
5. Mark records synchronized after confirmed success.
6. Retry recoverable failures with bounded backoff.
7. Prevent duplicate submissions using stable client-generated identifiers or idempotency keys.
8. Handle conflicts using documented per-entity rules.

Use Room migrations when the schema changes. Do not use destructive migration in production because it can erase user data.

## 15.5 Unit V – Location-Based Android Applications

Syllabus topics:
- Runtime Permissions.
- Fused Location Provider.
- Location Updates.
- Geocoding and Reverse Geocoding.
- Google Maps Compose.
- Markers and Map Customization.
- Location-Aware Applications.
- Integration of Location Services with Local Data.

This unit is not central to CalmWeek's core wellness purpose. Implement it as an optional, privacy-conscious **Nearby Support Resources** feature if time and project scope allow.

Possible use:
- Show nearby counselling centres or student support facilities.
- Display verified support-resource locations on a map.
- Let the student choose whether to share or use their location.
- Provide manual location search when permission is denied.

Implementation requirements:
- Request runtime location permission only when the user opens the feature.
- Explain why location is needed.
- Support denial without blocking the rest of CalmWeek.
- Use Fused Location Provider for location access.
- Use Geocoding or Reverse Geocoding only when needed.
- Use Google Maps Compose for map rendering and markers.
- Avoid continuous background location tracking.
- Do not store precise location history as part of wellness analytics.

If this feature is outside the approved project scope, document Unit V as an optional extension rather than adding unnecessary location collection.

## 15.6 Unit VI – Version Control, Debugging and Application Quality

Syllabus topics:
- Android Application Quality.
- JUnit Unit Testing.
- Jetpack Compose UI Testing.
- Logcat and Android Studio Debugger.
- Exception and Crash Analysis.
- Git Fundamentals.
- Local Repository Management.
- GitHub Repository Management.
- Branching and Merging.
- Pull Requests.
- Conflict Resolution.
- Collaborative Development Workflows.

CalmWeek implementation:

### Testing

Use JUnit for:
- Stress indicator calculation.
- Form validation.
- Study progress calculation.
- Recommendation selection.
- ViewModel state transitions.
- Repository behavior with fakes or mocks.

Use Compose UI tests for:
- Login form validation.
- Mood selection.
- Assessment navigation.
- Study task completion.
- Bottom navigation.
- Loading and error states.

### Debugging

- Use Logcat to inspect errors and application logs.
- Use Android Studio Debugger and breakpoints.
- Inspect coroutine failures and lifecycle behavior.
- Analyze stack traces and crash reports.
- Avoid logging passwords, access tokens, journal content or private chat messages.

### Git workflow for two developers

Recommended branches:

```text
main
develop
feature/android-ui
feature/backend-api
feature/mood-tracking
feature/study-planner
feature/ai-chat
```

Suggested workflow:

1. Create a feature branch from `develop`.
2. Implement one focused feature.
3. Run relevant tests and checks.
4. Commit with a meaningful message.
5. Push the branch.
6. Open a pull request.
7. Review changes with the other developer.
8. Resolve conflicts and merge into `develop`.
9. Merge tested releases into `main`.

Suggested commit style:

```text
feat(mood): add reusable mood selector
feat(ui): add shared bento card component
fix(auth): handle expired session
test(planner): add study progress tests
refactor(theme): centralize color tokens
```

---

# 16. CalmWeek Feature-to-Syllabus Traceability Matrix

| CalmWeek feature | Relevant syllabus units and methods |
|---|---|
| Splash and onboarding | Unit I: Compose, Material 3, animation |
| Authentication | Unit I: Material 3, dialogs; Unit II: Coroutines; Unit III: ViewModel |
| Home dashboard | Unit I: Bento composables, responsive UI; Unit III: StateFlow |
| Mood tracking | Unit I: Custom composables; Unit II: Flow; Unit III: MVVM; Unit IV: Room |
| Stress assessment | Unit I: Progress UI and dialogs; Unit II: Coroutines; Unit III: state management |
| AI assistant | Unit II: Coroutines, cancellation, exception handling; Unit III: ViewModel |
| Study planner | Unit I: Bottom sheets and Material 3; Unit II: Flow; Unit IV: Room and offline-first |
| Relaxation zone | Unit I: Compose animations and effects |
| Insights | Unit II: Flow operators; Unit III: reactive state; Unit IV: Room with Flow |
| Nearby support resources | Unit V: Permissions, Fused Location Provider, Google Maps Compose |
| Entire application | Unit VI: JUnit, Compose UI testing, Logcat, Git and GitHub |

---

# 17. Additional Implementation Acceptance Criteria

The frontend implementation will be considered modular and syllabus-aligned when:

- Shared UI components are reused across multiple screens.
- Shared components do not contain business or networking logic.
- UI state is hoisted where appropriate.
- ViewModels expose observable state using StateFlow.
- One-time UI events use an appropriate event stream such as SharedFlow or Channel.
- Coroutine work is lifecycle-aware and cancellation-safe.
- Compose side effects are used only for their intended purposes.
- Room entities and DAOs are separated from UI models.
- Repository interfaces isolate data access.
- Offline-capable records can be stored and synchronized.
- Responsive layouts work on supported device sizes.
- Important business logic has unit tests.
- Critical user flows have Compose UI tests.
- Both developers use branches and pull requests for collaboration.

---

# 18. Implementation Priority

| Priority | Work |
|---|---|
| P0 | Theme, reusable components, navigation, MVVM and UI state |
| P0 | Authentication, mood tracking and Room persistence |
| P0 | Coroutines, Flow and repository pattern |
| P1 | Assessment, study planner and analytics |
| P1 | Compose effects, animations, dialogs and bottom sheets |
| P1 | Unit tests, Compose UI tests and Git workflow |
| P2 | Nearby support map using Google Maps Compose |
| P2 | Advanced responsive layouts and additional refinements |

The team should complete P0 before expanding into optional features.

---

# 19. Final Engineering Principles

1. Build reusable components before duplicating UI patterns.
2. Keep composables focused on rendering and user interaction.
3. Keep business logic outside composables.
4. Use ViewModels for screen-level state and lifecycle-aware operations.
5. Use StateFlow for observable screen state and Flow for streams of data.
6. Use Room as the local source of truth for offline-first records.
7. Keep repositories responsible for coordinating data sources.
8. Use Compose effects only when their lifecycle semantics are appropriate.
9. Test domain logic independently from the UI.
10. Keep the Git workflow collaborative and reviewable.
11. Implement location access only for a clearly justified optional feature.
12. Protect user wellness data throughout the application.

**End of Modular Implementation and Syllabus Alignment Specification.**
