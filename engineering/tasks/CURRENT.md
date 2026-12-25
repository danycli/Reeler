# Current task

**Status:** In progress (ready for a Play release, 2026-12-25)
**Task ID:** COUNT-015 (strict counting, depth redesign, logo, Play Protect)
**Report so far:** `engineering/reports/COUNT-015-strict-counting-and-depth-ui.md`

## Done

- [x] Counting verified on the phone for Instagram, YouTube and Facebook; lock verified in all three. The suspected missed reel was a fault in the test command, not the counter (see the report).
- [x] New logo: one gold film-cut R with a play button as its counter, drawn by `assets/brand/make_logo.py`. Used for the launcher (adaptive and themed), setup, Settings, widget, README and a 512 px Play icon.
- [x] Play preparation: consent screen that gates the service, Play build with no permissions, `PRIVACY.md`, listing text, `assets/play/` images. Checked on the phone: refused means nothing is counted or logged, agreed counts at once.
- [x] Throwaway probe removed; test app removed from the phone.

## Remaining

- [ ] Phone tests: Morphe, reels opened from a message or profile, widget, midnight rollover, the other three finishes. Snapchat is not installed on the test phone.
- [ ] Play: the person's own steps in `engineering/reports/PLAY-INTERNAL-TESTING.md` (account, video, upload).
- [ ] After the release: rewrite PROJECT_STATE and BACKLOG.

Version 1.3.0 (4) is committed. The GitHub release is still 1.2.0.
