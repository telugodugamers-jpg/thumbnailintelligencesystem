package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "thumbnail_projects")
data class ThumbnailProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val styleName: String,
    val selectedHook: String,
    val overlayText: String,
    val bgColor: String = "#FF1E1E1E",
    val textColor: String = "#FFFFFFFF",
    val stickerType: String = "NONE",
    val textAlignment: String = "LEFT",
    val faceEmotion: String = "EXCITED",
    val ctrScore: Int = 0,
    val suggestions: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
