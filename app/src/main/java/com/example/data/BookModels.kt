package com.example.data

data class BookInfo(
    val title: String,
    val subtitle: String,
    val author: String,
    val edition: String,
    val totalStories: Int,
    val language: String,
    val dedication: String,
    val copyrightNote: String,
    val compilationRef: String,
    val authorPeriod: String,
    val introduction: List<String>,
    val lifePrinciples: List<LifePrinciple>,
    val authorBio: String,
    val tantras: List<TantraInfo>
)

data class LifePrinciple(
    val title: String,
    val text: String
)

data class TantraInfo(
    val number: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val storyCount: Int
)

data class StoryJsonItem(
    val id: Int,
    val tantraNumber: Int,
    val storyNumber: Int,
    val code: String,
    val title: String,
    val paragraphs: List<String>,
    val moral: String,
    val wordCount: Int,
    val estimatedMinutes: Int,
    val preview: String
)

enum class ReaderThemeMode(val label: String) {
    PAPER("कागज"),
    SEPIA("सेपिया"),
    NIGHT("रात्रि")
}

enum class ReaderFontStyle(val label: String) {
    SERIF("साहित्यिक"),
    SANS("सरल")
}

data class ReaderSettings(
    val fontSizeSp: Float = 18f,
    val lineHeightMultiplier: Float = 1.72f,
    val themeMode: ReaderThemeMode = ReaderThemeMode.PAPER,
    val fontStyle: ReaderFontStyle = ReaderFontStyle.SERIF,
    val keepScreenAwake: Boolean = true
)
