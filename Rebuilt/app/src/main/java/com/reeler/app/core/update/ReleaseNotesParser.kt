package com.reeler.app.core.update

/**
 * Turns a GitHub release body into a short, readable "What's new" list.
 *
 * Ported from the KanbanCards desktop updater: it prefers an optional structured
 * `<!-- update ... -->` block, otherwise keeps the first few bullet/paragraph lines after
 * stripping markdown, PR links, PR numbers and author handles.
 */
object ReleaseNotesParser {

    private const val START_TAG = "<!-- update"
    private const val END_TAG = "-->"

    private val linkRegex = Regex("""\[([^\]]+)]\([^)]+\)""")
    private val prUrlRegex = Regex("""\s+in\s+https?://\S+""")
    private val prNumberRegex = Regex("""\s*\(\s*#\d+\s*\)""")
    private val authorRegex = Regex("""\s+by\s+@[\w-]+""")

    val FALLBACK = listOf("Performance improvements and stability enhancements.")

    fun extractSummary(markdown: String?, maxItems: Int = 4): List<String> {
        if (markdown.isNullOrBlank()) return FALLBACK

        structuredBlock(markdown, maxItems)?.let { return it }

        val results = mutableListOf<String>()
        for (raw in markdown.split('\n', '\r')) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#")) continue
            if (line == "---" || line == "***" || line == "___") continue
            if (line.contains("Full Changelog", ignoreCase = true)) continue
            if (line.contains("What's Changed", ignoreCase = true)) continue

            val bullet = line.startsWith("* ") || line.startsWith("- ") ||
                line.startsWith("+ ") || line.startsWith("• ")
            var cleaned = when {
                bullet -> line.substring(2).trim()
                line.first().isDigit() && line.length > 2 &&
                    (line[1] == '.' || (line.length > 3 && line[2] == '.')) ->
                    line.substring(line.indexOf('.') + 1).trim()
                else -> {
                    if (line.length < 12 || line.endsWith(":")) continue
                    line
                }
            }

            cleaned = cleaned
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
            cleaned = linkRegex.replace(cleaned, "$1")
            cleaned = prUrlRegex.replace(cleaned, "")
            cleaned = prNumberRegex.replace(cleaned, "")
            cleaned = authorRegex.replace(cleaned, "")
            cleaned = cleaned.trim()

            if (cleaned.length > 4) {
                results += cleaned
                if (results.size >= maxItems) break
            }
        }

        return results.ifEmpty { FALLBACK }
    }

    private fun structuredBlock(markdown: String, maxItems: Int): List<String>? {
        val start = markdown.indexOf(START_TAG, ignoreCase = true)
        if (start < 0) return null
        val end = markdown.indexOf(END_TAG, start, ignoreCase = true)
        if (end <= start) return null
        val block = markdown.substring(start + START_TAG.length, end)
        val lines = block.split('\n', '\r')
            .mapNotNull { line ->
                val colon = line.indexOf(':')
                if (colon <= 0) return@mapNotNull null
                val key = line.substring(0, colon).trim().lowercase()
                val value = line.substring(colon + 1).trim()
                if (key in setOf("en", "summary", "note", "desc") && value.isNotEmpty()) value else null
            }
        return lines.take(maxItems).ifEmpty { null }
    }
}
