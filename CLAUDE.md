# Claude Code Instructions for Reeler

## Project Overview
Reeler is a single-module native Android application located in `Rebuilt/`. It tracks short-form video consumption (Instagram Reels, YouTube Shorts, Facebook Reels, Snapchat Spotlight) using an Accessibility Service, enforces strict daily limits, and provides habit statistics and time-reclaimed insights.

## Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Graphics**: Custom Canvas drawing for activity charts and weekly goal progress
- **Persistence**: SharedPreferences / Prefs helper
- **Background**: AccessibilityService, System Alert Window (floating pill overlay), AppWidget

## Available Skills & Guidelines

### Mobile App UI/UX Design (`mobile-app-ui-design`)
When designing, modifying, or reviewing mobile screens, UI components, onboarding flows, or visual hierarchy, apply the **Mobile App UI/UX Design** skill located at:
- Guide: `.agents/skills/mobile-app-ui-design/SKILL.md`
- Android / Compose Reference: `.agents/skills/mobile-app-ui-design/references/android-compose-conventions.md`
- Industry Conventions: `.agents/skills/mobile-app-ui-design/references/industry-conventions.md`

#### Core UI/UX Rules:
1. **60/30/10 Color Rule**: 60% surface/background, 30% structural text/containers, 10% primary accent. Semantic error red is reserved solely for actual limit-reached / blocking states.
2. **8-Point Grid**: All spacing, padding, and sizes must be multiples of `8.dp` (or `4.dp` for micro-elements).
3. **Typography Hierarchy**: Maximum 4 font sizes and 2 weights per screen. Use tabular figures (`tnum`) for animated numbers and timers.
4. **Thumb Zone Ergonomics**: Anchor primary CTAs in the bottom third of the screen with navigation bar insets. Interactive touch targets must be at least `48.dp x 48.dp`.
5. **Peak-End Rule**: Reinforce milestones (7-day streak confetti, haptic feedback) and treat limit reached as a victory celebration of saved time, not punishment.
6. **Smart States**: Always account for Active, Empty, Loading, and Blocked states.

## Build & Test Commands
Run all Gradle commands from the `Rebuilt/` directory:
```powershell
cd Rebuilt
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```
