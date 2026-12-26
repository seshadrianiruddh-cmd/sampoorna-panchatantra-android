package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class PanchatantraRepository(
    private val context: Context,
    private val dao: PanchatantraDao,
    val preferences: ReaderPreferences
) {
    private val offlineDir: File
        get() = File(context.filesDir, "offline_stories").apply { if (!exists()) mkdirs() }

    @Volatile
    private var cachedBookInfo: BookInfo? = null

    val allStories: Flow<List<StoryEntity>> = dao.observeAllStories()
    val lastReadStory: Flow<StoryEntity?> = dao.observeLastReadStory()

    fun observeStory(id: Int): Flow<StoryEntity?> = dao.observeStory(id)

    fun observeStoriesByTantra(tantraNumber: Int): Flow<List<StoryEntity>> =
        dao.observeStoriesByTantra(tantraNumber)

    suspend fun ensureSeeded(): BookInfo = withContext(Dispatchers.IO) {
        val loaded = BookAssetLoader.loadFromAssets(context)
        cachedBookInfo = loaded.info

        if (dao.getStoryCount() < loaded.stories.size) {
            val entities = loaded.stories.map { item ->
                val joined = item.paragraphs.joinToString(StoryEntity.PARAGRAPH_DELIMITER)
                StoryEntity(
                    id = item.id,
                    tantraNumber = item.tantraNumber,
                    storyNumber = item.storyNumber,
                    code = item.code,
                    title = item.title,
                    contentJoined = joined,
                    moral = item.moral,
                    preview = item.preview,
                    wordCount = item.wordCount,
                    estimatedMinutes = item.estimatedMinutes
                )
            }
            dao.insertAll(entities)

            // Pre-cache Tantra 1 stories offline so the Offline Shelf is immediately useful
            val firstTantra = dao.getAllStoriesOnce().filter { it.tantraNumber == 1 && !it.isSavedOffline }
            firstTantra.forEach { writeStoryOfflineFile(it) }
        }
        loaded.info
    }

    fun getCachedBookInfo(): BookInfo? = cachedBookInfo

    suspend fun toggleBookmark(storyId: Int, currentState: Boolean) {
        dao.setBookmarked(storyId, !currentState)
    }

    suspend fun toggleRead(storyId: Int, currentState: Boolean) {
        dao.setRead(storyId, !currentState)
    }

    suspend fun recordProgress(storyId: Int, progress: Float) {
        dao.updateReadingProgress(
            id = storyId,
            progress = progress.coerceIn(0f, 1f),
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun markOpened(storyId: Int) {
        dao.touchLastOpened(storyId, System.currentTimeMillis())
    }

    suspend fun setStoryOffline(storyId: Int, save: Boolean) = withContext(Dispatchers.IO) {
        val story = dao.getStoryById(storyId) ?: return@withContext
        if (save) {
            writeStoryOfflineFile(story)
        } else {
            removeStoryOfflineFile(storyId)
        }
    }

    suspend fun saveTantraOffline(tantraNumber: Int) = withContext(Dispatchers.IO) {
        val list = dao.getAllStoriesOnce().filter { it.tantraNumber == tantraNumber }
        list.forEach { writeStoryOfflineFile(it) }
    }

    suspend fun removeTantraOffline(tantraNumber: Int) = withContext(Dispatchers.IO) {
        val list = dao.getAllStoriesOnce().filter { it.tantraNumber == tantraNumber }
        list.forEach { removeStoryOfflineFile(it.id) }
    }

    suspend fun saveAllOffline() = withContext(Dispatchers.IO) {
        dao.getAllStoriesOnce().forEach { writeStoryOfflineFile(it) }
    }

    suspend fun removeAllOffline() = withContext(Dispatchers.IO) {
        dao.getAllStoriesOnce().forEach { removeStoryOfflineFile(it.id) }
    }

    private suspend fun writeStoryOfflineFile(story: StoryEntity) {
        val file = File(offlineDir, "story_${story.id}.json")
        val json = JSONObject().apply {
            put("id", story.id)
            put("code", story.code)
            put("tantraNumber", story.tantraNumber)
            put("title", story.title)
            put("moral", story.moral)
            put("paragraphs", JSONArray(story.paragraphs))
        }
        val bytes = json.toString().toByteArray(Charsets.UTF_8)
        file.writeBytes(bytes)
        dao.setOfflineSaved(story.id, true, bytes.size.toLong())
    }

    private suspend fun removeStoryOfflineFile(storyId: Int) {
        val file = File(offlineDir, "story_${storyId}.json")
        if (file.exists()) {
            file.delete()
        }
        dao.setOfflineSaved(storyId, false, 0L)
    }
}
