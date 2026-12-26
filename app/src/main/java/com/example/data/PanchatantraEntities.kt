package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: Int,
    val tantraNumber: Int,
    val storyNumber: Int,
    val code: String,
    val title: String,
    val contentJoined: String,
    val moral: String,
    val preview: String,
    val wordCount: Int,
    val estimatedMinutes: Int,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false,
    val isSavedOffline: Boolean = false,
    val offlineSizeBytes: Long = 0L,
    val readProgress: Float = 0f,
    val lastOpenedAt: Long = 0L
) {
    val paragraphs: List<String>
        get() = contentJoined.split(PARAGRAPH_DELIMITER).filter { it.isNotBlank() }

    companion object {
        const val PARAGRAPH_DELIMITER = "\n§§§\n"
    }
}
