package com.noshorts.app.data

data class Video(
    val id: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String,
    val durationSeconds: Long,
    val viewCount: Long?
) {
    val isShortLike: Boolean
        get() = durationSeconds in 1..60
}
