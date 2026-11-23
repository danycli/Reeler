package com.reeler.app.core.update

/** Mirrors the desktop updater's step machine. */
enum class UpdateStep { IDLE, CHECKING, DOWNLOADING, INSTALLING, FAILED, CANCELLED }

/** A downloadable file attached to a GitHub release. */
data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val size: Long,
    val contentType: String? = null,
)

/** Metadata for an available update discovered from GitHub Releases. */
data class UpdateInfo(
    val version: String,
    val tagName: String,
    val title: String,
    val htmlUrl: String,
    val rawBody: String?,
    val summary: List<String>,
    val publishedAt: String?,
    val apkAsset: ReleaseAsset?,
    val checksumAsset: ReleaseAsset?,
)

/** Outcome of a check: either an update, an up-to-date notice, or a message to show the user. */
data class UpdateCheckResult(
    val update: UpdateInfo?,
    val message: String,
    val checkedAt: Long = System.currentTimeMillis(),
)
