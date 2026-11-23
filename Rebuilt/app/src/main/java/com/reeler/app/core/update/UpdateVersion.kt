package com.reeler.app.core.update

/** Semantic version parsing comparable to the desktop updater's `System.Version` handling. */
object UpdateVersion {

    /** Parses `v1.2.3`, `1.2`, `1.2.3-beta.1` or `1.2.3+build` into a padded `[major, minor, patch]`. */
    fun parse(text: String?): List<Int>? {
        if (text.isNullOrBlank()) return null
        val core = text.trim()
            .removePrefix("v")
            .removePrefix("V")
            .split('-', '+')
            .firstOrNull()
            ?.trim()
            .orEmpty()
        if (core.isEmpty()) return null
        val parts = core.split('.')
        val numbers = parts.map { it.toIntOrNull() ?: return null }
        if (numbers.isEmpty()) return null
        return listOf(
            numbers.getOrElse(0) { 0 },
            numbers.getOrElse(1) { 0 },
            numbers.getOrElse(2) { 0 },
        )
    }

    /** `1.2.3-beta` → `1.2.3`; unparseable input is returned unchanged. */
    fun normalize(text: String?): String {
        val parsed = parse(text)
        if (parsed == null) return text.orEmpty().trim().removePrefix("v").removePrefix("V")
        return parsed.joinToString(".")
    }

    /** True when [candidate] is a strictly newer version than [current]. */
    fun isNewer(candidate: String?, current: String?): Boolean {
        val next = parse(candidate) ?: return false
        val now = parse(current) ?: return false
        for (i in 0 until maxOf(next.size, now.size)) {
            val a = next.getOrElse(i) { 0 }
            val b = now.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }
}
