# UI-UX-005 — Dashboard and Settings redesign

**Dates:** 2026-11-23
**Area:** `DashboardScreen.kt`, `SettingsScreen.kt`, `ui/theme/Type.kt`, `ui/theme/Theme.kt`, `ui/ReelerComponents.kt`, `res/font/`, `res/drawable/`
**Reference:** `.agents/skills/mobile-app-ui-design/SKILL.md` + `references/android-compose-conventions.md`

## Request

The hero-card refresh from UI-HERO-004 still read as generic, and the settings screen had never been
designed. Redesign the dashboard and settings properly, with no time constraint.

## Diagnosis

What made the screens read as generated UI:

1. **System typography.** Everything used Roboto's Material defaults; no voice in headings or numerals.
2. **One repeated container.** Every block was the same 12 dp-radius card with the same 16 dp padding,
   so nothing had hierarchy — warnings, hero metric and charts all weighed the same.
3. **Stock components.** M3 `LinearProgressIndicator`, the M3 1.3 slider (tall vertical handle), pill
   buttons with default shape, default switches — all recognisably unstyled defaults.
4. **Duplicated information.** Count appeared in the header subtitle, the hero and the pill at once.
   Two full charts stacked, each with legend chips and dashed gridlines, looked like a chart library.
5. **Ad-hoc styling.** Colours were inline `onSurface.copy(alpha=…)` values scattered per screen.

## Design system added

| File | Contents |
| --- | --- |
| `ui/theme/Type.kt` | Space Grotesk (wordmark, headings, metrics) + Inter (copy, labels), a full 15-slot Material typography scale with tabular figures, plus `ReelerTextStyles.eyebrow` and `.numeral`. |
| `ui/theme/Theme.kt` | `ReelerTokens`: `hairline`, `hairlineStrong`, `muted`, `subtleFill`, and `heroWash(accent)` — derived from the active palette, so all four themes stay consistent. Typography is wired into `ReelerTheme`. |
| `ui/ReelerComponents.kt` | `Hairline`, `SectionLabel`, `ReelerCard`, `MetricCell`, `MetricDivider`, `SegmentedControl`, `StatusPill`, `CircleIconButton`, `PrimaryButton`, `Caption`, `ReelerSlider`. |
| `res/drawable/` | `ic_back`, `ic_chevron_right`, `ic_check` vectors. |
| `res/font/` + `assets/fonts/` | Static Space Grotesk 400/500/600/700 and Inter 400/500/600 TTFs with their OFL licences. Roughly 330 KB of assets; no library or Gradle change. |

`ReelerSlider` replaces Material 3's slider everywhere it is used: 6 dp rail, round thumb with a surface
ring, tap and horizontal-drag input, and `progressBarRangeInfo` / `setProgress` semantics so it stays
accessible.

## Dashboard

- **Header:** accent chip + "Reeler" wordmark, uppercase date line (`MONDAY, 23 NOVEMBER`), round settings
  button. The duplicate `3 / 62 reels today` subtitle is gone.
- **Hero — budget dial:** 184 dp ticked dial, one tick per reel (60 proportional ticks above a 60-reel
  limit), fills from 12 o'clock with partial-tick blending. Count in 56 sp tabular figures inside,
  `58 reels left today` under it, `Resets at midnight` beneath, then a hairline and three metrics
  (`7-day avg`, `Under limit`, `Saved today`). Locked state turns dial, numeral, pill and headline to the
  error colour and reads `No reels left today / Short-video feeds reopen at midnight`.
- **One chart, two views:** `Daily` and `Weekly` segmented control replaces two stacked charts. Header row
  acts as an inspector (`Monday / 23 November` on the left, `4 reels / limit 62` on the right), value labels
  sit above each bar, the limit is one dashed reference line, and selection is a short accent underline plus
  an accent value label instead of a full-height band. Footer metrics differ per tab (yesterday / avg /
  under limit vs on pace / budget left / avg per day).
- **Time reclaimed:** three cells (today, this week, yearly) plus an honest explainer line that changes for
  the three cases: no data yet, limit above the habit baseline, or normal estimate.
- **Notices:** compact banners with a status dot, title, one sentence and text-button actions, tinted with
  error or accent rather than a generic card with filled buttons.

## Settings

- Round back button + "Settings" + `STRICT MODE` eyebrow; sections are labelled outside their cards.
- **Daily limit:** 34 sp value with `per day`, used-today readout, styled slider with 1/120 end labels, and a
  full-width save button that only appears when the draft differs from the saved limit.
- **Appearance:** four theme tiles (swatch + name, accent border when selected) and a celebration toggle row.
- **Floating counter:** live pill preview on a tinted stage, two mode cards (`Count of limit` / `Reels left`)
  and a caption explaining where the pill appears.
- **Guarded platforms:** rows with brand-tinted initial badges (IG/FB/YT/SC), platform name, the normal-app
  section name, and a switch; the last guarded platform shows `Required — the last guarded platform`.
- **Habit baseline:** same value + slider pattern with a caption clarifying it never changes the limit.
- Footer: centred version line and "Counts and settings never leave this device."

## Verification

- `cd Rebuilt && .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`,
  39 tests, 0 failures, 0 errors, 0 skipped; no Kotlin warnings.
- Installed over the existing debug build (`adb install -r`) and inspected on the Infinix X6812:
  - dashboard live state: `Counting live` pill, dial showing 4 of 62, `58 reels left today`, metrics
    `7-day avg 4.0`, `Under limit —`, `Saved today 31 min`;
  - dashboard paused state: `Counting paused` pill plus the `Counting is off` banner;
  - weekly tab: `Week to date`, `1 tracked day · goal 62`, `6% of goal`;
  - settings: limit card, theme tiles, celebration toggle, pill preview, platform rows, baseline card;
  - slider drag changed 62 → 58 and revealed `Save limit`, confirming input, snapping and the conditional CTA;
  - locked state: today's count was temporarily set to the limit in `shared_prefs` (backed up first), giving
    `Limit reached` + `No reels left today` + a fully filled error-coloured dial, then the prefs were restored
    (count 4, limit 62, sunset theme) and the state re-checked.
- Accessibility service was re-enabled and confirmed bound (`Bound services:{Service[label=Reeler…]}`) after
  every reinstall.

## Not verified / limitations

- Onboarding was **not** redesigned; it inherits the new typography but still uses M3 default sliders and pill
  buttons, so it will look less finished than the dashboard. This is the obvious next UI task.
- The widget and floating pill keep their existing styling; only the settings preview of the pill is new.
- No screenshot of a multi-day week (the device has one tracked day), so the 7-bar chart, the bar-to-bar
  spacing and the weekly cumulative chart were reviewed in code and with one bar only.
- No instrumentation or screenshot tests; checks were manual on one device at one density/width.
- Enabled/locked switch styling still relies on M3 switch geometry; only colours are themed.

## Scope

UI only: same `HomeUiState`, same callbacks, same policies, no behaviour, persistence or navigation change.
No new libraries or Gradle edits. Two font families were added as bundled assets (OFL).

## Outcome

Done. No commit or push.
