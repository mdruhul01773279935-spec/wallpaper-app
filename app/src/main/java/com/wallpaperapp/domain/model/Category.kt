package com.wallpaperapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Category(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val wallpaperCount: Int = 0
) : Parcelable