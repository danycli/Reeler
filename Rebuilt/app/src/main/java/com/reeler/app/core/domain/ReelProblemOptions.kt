package com.reeler.app.core.domain

data class ReelProblemOption(val id: String, val title: String, val detail: String)

/** Onboarding focus-problem choices ported from the web Reeler app. */
object ReelProblemOptions {
    val all: List<ReelProblemOption> = listOf(
        ReelProblemOption(
            id = "lost_time",
            title = "Lost hours & procrastination",
            detail = "Quick 5-minute checks quietly turn into 45-minute scroll sessions.",
        ),
        ReelProblemOption(
            id = "sleep",
            title = "Ruined sleep schedule",
            detail = "Late-night reels push bedtime back and drain next-day energy.",
        ),
        ReelProblemOption(
            id = "focus",
            title = "Short attention span",
            detail = "Harder to stay locked into deep work, lectures, or reading.",
        ),
        ReelProblemOption(
            id = "fatigue",
            title = "Mental fatigue & brain fog",
            detail = "Feeling overstimulated and tired instead of genuinely rested.",
        ),
        ReelProblemOption(
            id = "goals",
            title = "Missed daily goals",
            detail = "Important personal projects and routines keep slipping to tomorrow.",
        ),
    )
}
