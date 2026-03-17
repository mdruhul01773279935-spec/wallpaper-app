package com.wallpaperapp.domain.model

enum class WallpaperType {
    HOME_SCREEN,
    LOCK_SCREEN,
    BOTH
}

enum class AutoChangeInterval {
    NEVER,
    DAILY,
    WEEKLY,
    MONTHLY
}

data class SearchQuery(
    val query: String,
    val categoryId: String? = null,
    val tags: List<String> = emptyList()
)