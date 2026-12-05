# MindBridge UI Redesign

## Design direction

MindBridge keeps lavender as the primary brand accent and mint as the positive wellness and progress accent. The light foundation uses warm off-white surfaces, while the dark foundation uses near-black surfaces with deep-green borders. Muted purple is available as a supporting accent through the shared extended color tokens.

## Shared system

- Centralized light and dark color tokens
- 4/8 dp spacing rhythm
- 6/10/14/20 dp shape scale
- 48 dp minimum interactive targets
- Shared cards, top app bar, buttons, inputs, feedback states, and bottom navigation
- Independent AI chat input with an elevated composer and safe-area handling
- Existing task controls remain in a per-task options menu, outside floating-action-button placement

## Modified surfaces

- Root light/dark theme
- Shared shape and card components
- Primary bottom navigation
- AI chat composer

The Mobbin MCP tools were unavailable in this session, so Mobbin-specific reference captures could not be retrieved. This implementation applies the production mobile patterns requested in the project brief: clear hierarchy, limited card repetition, readable contrast, stable navigation, and 48 dp controls.

## Verification

- Debug APK assembled successfully
- Debug unit tests passed
- VS Code diagnostics reported no errors in the changed Kotlin surfaces
- Captured connected-device screenshots of the dark Home and AI conversation surfaces

## Applied fixes in this pass

- Added restrained navigation fade and horizontal movement.
- Hid the primary bottom navigation on the dedicated AI conversation route.
- Replaced the chat's custom header with a single Instagram-style MindBridge AI toolbar.
- Added back navigation and a circular AI avatar to the conversation header.
- Added a compact pill-shaped composer with IME-safe inset handling.
- Added hero-card gradients and tactile press/scale behavior to primary buttons.

## Root causes

- The AI route previously relied on one mixed landing/conversation surface and lacked a distinct dedicated toolbar hierarchy.
- The chat composer combined separate IME and navigation insets, risking duplicate keyboard offset.
- Shared cards and primary buttons had flat container styling instead of differentiated surface hierarchy.

## Remaining limitations

- Mobbin-specific search tools were not connected, and the Mobbin skill repository could not be cloned in this environment.
- Full light-mode and keyboard-open screenshot coverage requires a connected emulator or repeated physical-device interaction.
