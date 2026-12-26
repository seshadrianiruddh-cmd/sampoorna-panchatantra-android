package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PanchatantraDao {

    @Query("SELECT * FROM stories ORDER BY tantraNumber ASC, storyNumber ASC")
    fun observeAllStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE tantraNumber = :tantraNumber ORDER BY storyNumber ASC")
    fun observeStoriesByTantra(tantraNumber: Int): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :id")
    fun observeStory(id: Int): Flow<StoryEntity?>

    @Query("SELECT * FROM stories WHERE id = :id")
    suspend fun getStoryById(id: Int): StoryEntity?

    @Query("SELECT * FROM stories ORDER BY tantraNumber ASC, storyNumber ASC")
    suspend fun getAllStoriesOnce(): List<StoryEntity>

    @Query("SELECT COUNT(*) FROM stories")
    suspend fun getStoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(stories: List<StoryEntity>)

    @Query("UPDATE stories SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Int, bookmarked: Boolean)

    @Query("UPDATE stories SET isRead = :read, readProgress = CASE WHEN :read THEN 1.0 ELSE readProgress END WHERE id = :id")
    suspend fun setRead(id: Int, read: Boolean)

    @Query("UPDATE stories SET isSavedOffline = :saved, offlineSizeBytes = :sizeBytes WHERE id = :id")
    suspend fun setOfflineSaved(id: Int, saved: Boolean, sizeBytes: Long)

    @Query(
        "UPDATE stories SET readProgress = :progress, lastOpenedAt = :timestamp, " +
            "isRead = CASE WHEN :progress >= 0.92 THEN 1 ELSE isRead END WHERE id = :id"
    )
    suspend fun updateReadingProgress(id: Int, progress: Float, timestamp: Long)

    @Query("UPDATE stories SET lastOpenedAt = :timestamp WHERE id = :id")
    suspend fun touchLastOpened(id: Int, timestamp: Long)

    @Query("SELECT * FROM stories WHERE lastOpenedAt > 0 ORDER BY lastOpenedAt DESC LIMIT 1")
    fun observeLastReadStory(): Flow<StoryEntity?>
}
