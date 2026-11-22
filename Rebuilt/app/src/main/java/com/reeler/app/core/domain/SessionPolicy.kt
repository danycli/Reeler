package com.reeler.app.core.domain

/** Where the user currently is inside a tracked app. */
enum class AppSection { NORMAL, SHORT_VIDEO }

/** Result of evaluating the current app surface against the strict daily limit. */
data class SessionDecision(
    val showFloatingPill: Boolean,
    val shouldCloseShortVideo: Boolean,
    val canUseNormalSections: Boolean,
)

/**
 * Section-aware session rules:
 * - Normal app sections (Home feed, DMs, Search, Chats, Subscriptions) never show the pill
 *   and are never closed, even at or above the daily limit.
 * - Short-video sections (Reels / Shorts / Spotlight) show the pill only while under the limit
 *   and must be closed once the strict limit is reached.
 */
object SessionPolicy {

    fun decide(
        count: Int,
        dailyLimit: Int,
        appEnabled: Boolean,
        section: AppSection,
    ): SessionDecision {
        if (section == AppSection.NORMAL || !appEnabled) {
            return SessionDecision(
                showFloatingPill = false,
                shouldCloseShortVideo = false,
                canUseNormalSections = true,
            )
        }
        return if (DailyLimitPolicy.shouldBlock(count, dailyLimit)) {
            SessionDecision(
                showFloatingPill = false,
                shouldCloseShortVideo = true,
                canUseNormalSections = true,
            )
        } else {
            SessionDecision(
                showFloatingPill = true,
                shouldCloseShortVideo = false,
                canUseNormalSections = true,
            )
        }
    }
}
