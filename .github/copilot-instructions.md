# GitHub Copilot Instructions for Reeler

## Mobile UI/UX Design System (Jetpack Compose)
When writing UI composables or modifying screens in `Rebuilt/app/src/main/java/com/reeler/app/`:
- **Grid**: Follow the 8-point grid for all layout dimensions and padding (`4.dp`, `8.dp`, `16.dp`, `24.dp`, `32.dp`, `48.dp`).
- **Colors**: Follow the 60/30/10 color rule. Base surface/background (60%), structural text/borders with alpha hierarchy (30%), primary brand color for CTAs/highlights (10%). Reserve `MaterialTheme.colorScheme.error` for actual limit-reached / blocking states.
- **Typography**: Restrict to at most 4 text styles per screen. Use tabular digits (`fontFeatureSettings = "tnum"`) for stats/counters.
- **Thumb Zone**: Primary actions belong in the bottom third of the screen with `navigationBarsPadding()`. Touch targets must be >= 48x48dp.
- **Peak-End Rule**: Celebrate achievements with feedback (confetti, haptics, animations) and frame daily limits as protected time.
- **States**: Ensure composables support Active, Empty, Loading, and Blocked states.

Full skill specifications are in `.agents/skills/mobile-app-ui-design/`.
