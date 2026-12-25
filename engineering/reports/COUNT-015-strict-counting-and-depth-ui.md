# COUNT-015 — Strict reel counting and the depth redesign

**Date:** 2026-12-25

## Request

Check every feature, fix what does not work as intended, redesign the UI completely (three-dimensional, professional, not childish), and make the count strict: every reel actually watched, on every platform listed in Settings.

## What was wrong

| Area | Problem | Now |
| --- | --- | --- |
| Counting | Any downward scroll event counted, at most one per 700 ms: half-swipes and going back and forth inflated the count, the first reel never counted. | A reel counts once, after resting on screen for one second. |
| Detection | Relied on a *selected* tab labelled "Reels"/"Shorts". Instagram puts the selection on an unlabelled icon, and reels opened from a feed, profile or message have no tab at all. | Recognises the player itself, by id or by shape. |
| Lock | Sent Back on every event, so it could leave the app altogether. | One Back, then the lock screen. |
| Lock | Switching a platform off in Settings reopened its feed after the limit. | Refused while locked. |
| History | Past days were judged by today's limit, so changing it rewrote them. | Each day stores the limit it had. |
| Widget | Showed yesterday's count after midnight until the next reel. | Refreshes on date change and every 30 minutes. |
| Floating counter | Needed the overlay permission; on Android 12+ such a window can swallow touches beneath it. | Accessibility overlay; the permission is gone. |
| Limit slider | Stopped responding after the first save. | Fixed; steps are rounded, not truncated. |
| App screens | Went stale while open; drew under the status bar on Android 15; setup restarted on rotation. | Refresh live; edge-to-edge insets; state is saved. |

## How a reel is identified

Measured on the phone with a throwaway probe (removed): comparing hashed labels of the page on screen, the same reel seen again shares 100% of them, two different reels at most 41% (Facebook), 44% (Instagram) and 20% (YouTube). The threshold is 70%. Hashes live in memory only.

Found while testing: the shape rule first accepted Instagram's home feed because of three unrelated right-edge icons. It now needs an unbroken stack of four (`ActionRail`, tested with the captured coordinates).

## Phone verification (Infinix X6812, Android 11, 2026-12-25)

Sequences of forward, back and quick-flick swipes; the feed position in the log is the answer key.

| App | Result |
| --- | --- |
| Instagram Reels tab | Exact in two full mixed runs. Every reel rested on counted once; flicked-past and revisited reels did not. |
| Instagram, reel opened from Search | Exact: first reel + 2 more = 3, one back = 0. |
| YouTube Shorts | Exact: first Short + 3 newly watched. |
| Facebook Reels | Exact: first reel + 3 newly watched. |
| Home feeds of all three, Instagram search grid | Nothing counted. |

**The "missed reel" was a test artefact.** The harness cut its swipe command off after 20 s, mid-sequence. The full sequence, run twice, was exact, with no gap between looks longer than the intended 1 s (each look takes 15–275 ms).

**The unexplained "extra" count was most likely correct.** Instagram inserts new reels into places already scrolled past and moves the old ones along. This was seen in the log: the new reel counted, the moved one did not.

**Lock:** with the limit at 22, reel 22 played on after being counted; the next reel was closed about 1.5 s after it appeared. The count stayed at 22. Reopening Reels, Shorts and Facebook Reels locked again each time, while Instagram Search, YouTube Home and the Facebook feed stayed open. In Settings the limit could only go down and guarded apps were locked on.

Found and fixed on the phone: a black strip above the lock screen (fullscreen flag), and the lock screen sharing Reeler's task, so opening Reeler showed the lock instead of the app.

**Not verified:** Snapchat (not installed), Morphe YouTube, reels opened from a message or profile, the widget, the midnight rollover, the other three finishes.
