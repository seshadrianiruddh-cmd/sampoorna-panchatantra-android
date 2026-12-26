package com.example.data

import android.content.Context
import org.json.JSONObject

object BookAssetLoader {

    private const val ASSET_FILE = "panchatantra_book.json"

    data class LoadedBook(
        val info: BookInfo,
        val stories: List<StoryJsonItem>
    )

    fun loadFromAssets(context: Context): LoadedBook {
        val rawJson = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(rawJson)

        val introArray = root.getJSONArray("introduction")
        val introList = List(introArray.length()) { introArray.getString(it) }

        val principlesArray = root.getJSONArray("lifePrinciples")
        val principles = List(principlesArray.length()) { i ->
            val obj = principlesArray.getJSONObject(i)
            LifePrinciple(
                title = obj.getString("title"),
                text = obj.getString("text")
            )
        }

        val tantrasArray = root.getJSONArray("tantras")
        val tantras = List(tantrasArray.length()) { i ->
            val obj = tantrasArray.getJSONObject(i)
            TantraInfo(
                number = obj.getInt("number"),
                title = obj.getString("title"),
                subtitle = obj.getString("subtitle"),
                description = obj.getString("description"),
                storyCount = obj.getInt("storyCount")
            )
        }

        val storiesArray = root.getJSONArray("stories")
        val stories = List(storiesArray.length()) { i ->
            val obj = storiesArray.getJSONObject(i)
            val paraArr = obj.getJSONArray("paragraphs")
            val paras = List(paraArr.length()) { j -> paraArr.getString(j) }
            StoryJsonItem(
                id = obj.getInt("id"),
                tantraNumber = obj.getInt("tantraNumber"),
                storyNumber = obj.getInt("storyNumber"),
                code = obj.getString("code"),
                title = obj.getString("title"),
                paragraphs = paras,
                moral = obj.getString("moral"),
                wordCount = obj.getInt("wordCount"),
                estimatedMinutes = obj.getInt("estimatedMinutes"),
                preview = obj.getString("preview")
            )
        }

        val info = BookInfo(
            title = root.getString("title"),
            subtitle = root.getString("subtitle"),
            author = root.getString("author"),
            edition = root.getString("edition"),
            totalStories = root.getInt("totalStories"),
            language = root.getString("language"),
            dedication = root.getString("dedication"),
            copyrightNote = root.getString("copyrightNote"),
            compilationRef = root.getString("compilationRef"),
            authorPeriod = root.getString("authorPeriod"),
            introduction = introList,
            lifePrinciples = principles,
            authorBio = root.getString("authorBio"),
            tantras = tantras
        )

        return LoadedBook(info = info, stories = stories)
    }
}
