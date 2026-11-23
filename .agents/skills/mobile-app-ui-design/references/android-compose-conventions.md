# Android Jetpack Compose & Material 3 UI/UX Guide for Reeler

This reference maps the universal Mobile App UI/UX Design principles directly to native Android development using **Kotlin**, **Jetpack Compose**, and **Material 3**, specifically tailored for the Reeler architecture.

---

## 1. 8-Point Grid System in Compose

In Jetpack Compose, express all dimensions, paddings, and spacings as `dp` values divisible by 8 (or 4 for micro-spacing).

### Standard Spacing Constants
```kotlin
// Recommended spacing tokens
val SpacingMicro = 4.dp
val SpacingSmall = 8.dp
val SpacingMedium = 16.dp
val SpacingLarge = 24.dp
val SpacingXLarge = 32.dp
val SpacingSection = 48.dp
val SpacingHero = 64.dp
```

### Layout Rules
- **Container padding**: Screen edge padding should be `16.dp` (compact) or `24.dp` (standard).
- **Card internal padding**: `16.dp` to `24.dp` baseline padding.
- **Related elements**: `8.dp` apart (`Arrangement.spacedBy(8.dp)`).
- **Group separation**: `2x` multiplier — if text within a group is `8.dp` apart, separate from the next group with `16.dp` or `24.dp`.
- **List items**: `Arrangement.spacedBy(12.dp)` or `16.dp`.

---

## 2. Color System (60 / 30 / 10 Rule) in Material 3

Reeler supports 4 custom palettes (Purple, Emerald, Midnight, Sunset). Use the 60/30/10 hierarchy within any selected palette:

### The Distribution
- **60% Neutral Base**:
  - `MaterialTheme.colorScheme.background` / `surface`
  - Dark mode surfaces should use subtle depth layering: base background (`0dp`), elevated card surface (`1dp` to `2dp` tonal elevation or `surfaceContainer`).
- **30% Structural & Body**:
  - Primary text: `MaterialTheme.colorScheme.onSurface` (100% alpha)
  - Body copy: `MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)`
  - Secondary metadata / labels: `MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)`
  - Card borders / dividers: `MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)`
- **10% Brand / Accent**:
  - `MaterialTheme.colorScheme.primary`: Primary CTAs, active slider tracks, chart limit lines, key stat highlights.
  - Accent tint: Use `MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)` for secondary button backgrounds or card highlight fills.
- **Semantic Error Red (`MaterialTheme.colorScheme.error`)**:
  - Reserve STRICTLY for true blocking / cap reached states (e.g. `count >= dailyLimit`, "Locked until tomorrow"). Never overuse red for non-blocking warnings.

---

## 3. Typography Hierarchy in Compose

Never use more than **4 distinct text styles** or **2 font weights** per screen.

### Recommended Hierarchy for Reeler Screens
1. **Hero Metric / Stat**:
   - `MaterialTheme.typography.displaySmall` or `headlineLarge` (e.g. `42` watched, `2.5 hrs` saved).
   - Use tabular numbers to avoid jitter: `TextStyle(fontFeatureSettings = "tnum")`.
2. **Card & Section Titles**:
   - `MaterialTheme.typography.titleMedium` (e.g., "Daily Activity vs. Limit", "Time Reclaimed").
   - Bold / SemiBold, 100% opacity.
3. **Body & Explanation**:
   - `MaterialTheme.typography.bodyMedium` (e.g., "Counting stops at your limit. Normal app sections stay open.").
   - Regular weight, 80% opacity.
4. **Captions & Metadata**:
   - `MaterialTheme.typography.labelSmall` (e.g., "7-day average", "INSTAGRAM REELS").
   - Medium weight, 65% opacity, uppercase with tracking for section labels.

---

## 4. Thumb-Zone Ergonomics & Gestures

Mobile users operate predominantly with one hand, focusing on the bottom third of the screen.

- **Primary Actions**:
  - Place confirmation CTAs ("Lock In Strict Plan", "Save Changes") in bottom sheets or a sticky bottom bar using `Modifier.navigationBarsPadding().padding(16.dp)`.
- **Destructive or Reset Actions**:
  - Place away from easy thumb reach (top-right or behind confirmation dialogues).
- **Target Sizing**:
  - Every interactive touch target must be at least **48.dp x 48.dp** (`Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)` or `IconButtonSize`).
- **Sliders & Steppers**:
  - For Reeler's limit slider: provide immediate tactile feedback as values change, and clear increment steps.

---

## 5. Emotional Peak-End Moments in Reeler

Reeler is a digital wellbeing app. Positive reinforcement drives retention, while punitive feeling causes uninstalls.

### The Peak Moment
- **Streak & Goal Reached**:
  - Trigger celebratory confetti when the 7-day streak is achieved.
  - Use haptic feedback: `LocalHapticFeedback.current.performHapticFeedback(HapticFeedbackType.LongPress)`.
  - Use smooth number animations: `animateIntAsState` or `animateFloatAsState` when displaying time saved or counter decrements.

### The Ending Moment
- **Strict Block & Day Closure**:
  - When the daily limit is hit, do not make the screen feel like a punishment screen.
  - Frame it as a victory: "Limit Reached • You protected 2 hrs 15 mins today".
  - Provide a single, reassuring primary action to return home cleanly.

---

## 6. Smart States Pattern (Always Design All 4 States)

When creating or modifying any Compose screen or card, implement all four states:

1. **Active / Normal State**: Standard display with charts and hero cards.
2. **Empty / First Run State**: Welcoming illustration, helpful copy, actionable first step (no blank charts!).
3. **Loading / Animating State**: Smooth shimmer or pulse animation instead of jarring blank pops.
4. **Limit / Blocked State**: Clear status explanation, remaining budget indicators, clean exit CTA.

---

## 7. Edge-to-Edge & System Insets

Always support modern Android edge-to-edge layouts:
- Use `Scaffold` with `contentWindowInsets`.
- Apply `Modifier.statusBarsPadding()` or `Modifier.navigationBarsPadding()` where appropriate so UI elements are never obscured by Android system bars or camera cutouts.
