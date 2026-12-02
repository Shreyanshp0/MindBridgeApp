# CalmWeek — Design System & Reusable Component Library

The **CalmWeek Design System** establishes a consistent, calm, modern UI framework for student mental wellness and exam-stress management.

---

## 🎨 1. Design Identity & Philosophy

CalmWeek combines four design principles:
1. **Modern Wellness UI:** Soft rounded surfaces, high contrast, and gentle calming colors.
2. **Bento Grid Layouts:** Clean, glanceable cards with `20dp` rounded corners for structured information.
3. **Subtle Neo-Brutalist Accents:** Clean 1dp/1.5dp borders outlining containers for visual structure without heavy drop shadows.
4. **Material 3 Alignment:** Built on Material 3 guidelines using dynamic color schemes and semantic typography.

---

## 🎨 2. Color Palette Tokens

### Light Theme

| Token Name | Hex Code | Role |
| :--- | :--- | :--- |
| **Primary** | `#8B7CF6` | Primary action buttons, active states, key highlights |
| **Primary Dark** | `#6957D9` | Hover / Pressed primary states |
| **Primary Light** | `#EAE6FF` | Container background for primary cards |
| **Secondary** | `#79C9B5` | Complementary accent, success badges |
| **Secondary Light** | `#DDF5EC` | Secondary card background |
| **Background** | `#F8F7FC` | App screen background |
| **Surface** | `#FFFFFF` | Card and modal surface background |
| **Surface Variant** | `#F0EEF7` | Chip & input background |
| **Text Primary** | `#252238` | Primary text headings |
| **Text Secondary** | `#77748B` | Subtitles, supporting text |
| **Border** | `#E6E2EF` | Card and input outline stroke |
| **Error** | `#D95765` | Error indicators & alerts |
| **Warning** | `#E9A64B` | Cautionary states |
| **Success** | `#4B9C7B` | Positive confirmation banners |

### Stress Indicator Categories

- **Low Stress:** `#4B9C7B` (Calm Green)
- **Moderate Stress:** `#E9B949` (Warm Amber)
- **Elevated Stress:** `#E98B4A` (Orange)
- **High Stress:** `#D95765` (Rose Red)

*Note: These are presentation categories for self-monitoring, not medical or clinical diagnoses.*

### Dark Theme

| Token Name | Hex Code | Role |
| :--- | :--- | :--- |
| **Background** | `#151421` | Dark background |
| **Surface** | `#211F30` | Dark surface |
| **Surface Variant**| `#302D42` | Dark container background |
| **Primary** | `#A69AFF` | High contrast primary text & icons |
| **Secondary** | `#88D9C0` | Secondary accent |
| **Text Primary** | `#F5F3FC` | Primary light text |
| **Text Secondary** | `#B5B0C7` | Muted light text |
| **Border** | `#403C53` | Dark surface border stroke |

---

## 📏 3. Spacing & Shapes

### Spacing Tokens (`CalmWeekSpacing`)
- **Extra Small:** `4.dp`
- **Small:** `8.dp`
- **Medium Small:** `12.dp`
- **Medium:** `16.dp`
- **Medium Large:** `20.dp`
- **Large:** `24.dp`
- **Extra Large:** `32.dp`
- **Section Spacing:** `40.dp`
- **Major Section Spacing:** `48.dp`

### Layout & Spacing Rules
1. **Screen horizontal padding:** `MaterialTheme.spacing.medium` (`16.dp`) everywhere.
2. **Padding inside cards:** `MaterialTheme.spacing.medium` (`16.dp`).
3. **Gap between sections:** `MaterialTheme.spacing.large` (`24.dp`).

### Shape Tokens (`CalmWeekShapesTokens`)
- **Small:** `RoundedCornerShape(8.dp)`
- **Medium:** `RoundedCornerShape(12.dp)`
- **Large:** `RoundedCornerShape(16.dp)`
- **Extra Large:** `RoundedCornerShape(24.dp)`
- **Bento Card:** `RoundedCornerShape(20.dp)`
- **Pill Buttons:** `RoundedCornerShape(50.dp)` (Full pill shape)

---

## 🧱 4. Component Inventory & Usage

### Buttons (`core/ui/buttons/`)
- `CalmWeekPrimaryButton`: Main call-to-action button with loading spinner & icon support.
- `CalmWeekSecondaryButton`: Secondary container button for low-emphasis actions.
- `CalmWeekOutlinedButton`: Outlined stroke button for secondary actions.
- `CalmWeekIconButton`: Circular icon button.

### Cards (`core/ui/cards/`)
- `CalmWeekCard`: Surface card with subtle border stroke.
- `BentoCard`: Bento-style rounded card with leading icon badge.
- `ProgressCard`: Displays goal progress with animated linear bar.
- `RecommendationCard`: Wellness tip card with category badge.
- `SectionHeader`: Row header with title, subtitle, and action link.

### Inputs (`core/ui/inputs/`)
- `CalmWeekTextField`: Standard text field with state hoisting and error message.
- `CalmWeekPasswordField`: Password field with visibility toggle.
- `CalmWeekSearchField`: Search input with clear button.
- `CalmWeekMultilineTextField`: Text area for journaling notes.

### Feedback (`core/ui/feedback/`)
- `CalmWeekLoadingIndicator`: Progress indicator with message.
- `CalmWeekErrorState`: Error state with retry button.
- `CalmWeekEmptyState`: Empty state message component.
- `CalmWeekSuccessMessage`: Success banner card.
- `CalmWeekProgressIndicator`: Progress bar with percentage label.

### Dialogs & Sheets (`core/ui/dialogs/` & `core/ui/bottomsheet/`)
- `CalmWeekAlertDialog`: Alert dialog.
- `CalmWeekConfirmationDialog`: Two-button action confirmation.
- `CalmWeekBottomSheet`: Modal bottom sheet wrapper.

### Wellness UI (`core/ui/wellness/`)
- `MoodSelector` & `MoodOption`: Emoji mood check-in selector.
- `StressIndicator`: Visual meter for stress level categories.
- `WellnessScoreCard`: Score summary badge.
- `SleepQualitySelector`: Sleep duration & quality rating selector.

---

## ♿ 5. Accessibility & Semantic Conventions

- Every interactive component uses explicit `contentDescription` or Compose `semantics`.
- Minimum touch targets are `48.dp` x `48.dp` or higher.
- Text contrast ratios adhere to WCAG AA guidelines in both light and dark themes.

---

## 🚀 6. Instructions to Run the Design System Showcase

1. Build and launch the application on an emulator or device.
2. On the home screen, tap **Open Design System Showcase**.
3. Toggle between Light and Dark mode using the theme button in the top bar.
4. Interact with buttons, text fields, password visibility, mood selector, stress level cycler, dialogs, and bottom sheet.
