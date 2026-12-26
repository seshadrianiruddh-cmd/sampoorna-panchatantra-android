package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ReaderFontStyle
import com.example.data.ReaderSettings
import com.example.data.ReaderThemeMode
import com.example.data.StoryEntity
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.tantraAccent
import com.example.ui.theme.DevanagariSansFamily
import com.example.ui.theme.DevanagariSerifFamily
import com.example.ui.theme.ReaderNightBg
import com.example.ui.theme.ReaderNightInk
import com.example.ui.theme.ReaderNightMoralBg
import com.example.ui.theme.ReaderNightMuted
import com.example.ui.theme.ReaderPaperBg
import com.example.ui.theme.ReaderPaperInk
import com.example.ui.theme.ReaderPaperMoralBg
import com.example.ui.theme.ReaderPaperMuted
import com.example.ui.theme.ReaderSepiaBg
import com.example.ui.theme.ReaderSepiaInk
import com.example.ui.theme.ReaderSepiaMoralBg
import com.example.ui.theme.ReaderSepiaMuted
import kotlinx.coroutines.delay
import java.util.Locale

private data class ReaderPalette(
    val background: Color,
    val surfaceBar: Color,
    val ink: Color,
    val muted: Color,
    val moralBg: Color
)

private fun paletteFor(mode: ReaderThemeMode): ReaderPalette = when (mode) {
    ReaderThemeMode.PAPER -> ReaderPalette(
        background = ReaderPaperBg,
        surfaceBar = Color(0xFFF5ECD8),
        ink = ReaderPaperInk,
        muted = ReaderPaperMuted,
        moralBg = ReaderPaperMoralBg
    )
    ReaderThemeMode.SEPIA -> ReaderPalette(
        background = ReaderSepiaBg,
        surfaceBar = Color(0xFFE4D3B5),
        ink = ReaderSepiaInk,
        muted = ReaderSepiaMuted,
        moralBg = ReaderSepiaMoralBg
    )
    ReaderThemeMode.NIGHT -> ReaderPalette(
        background = ReaderNightBg,
        surfaceBar = Color(0xFF231C17),
        ink = ReaderNightInk,
        muted = ReaderNightMuted,
        moralBg = ReaderNightMoralBg
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryReaderScreen(
    story: StoryEntity,
    tantraTitle: String,
    previousStory: StoryEntity?,
    nextStory: StoryEntity?,
    settings: ReaderSettings,
    onBack: () -> Unit,
    onNavigateToStory: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleOffline: () -> Unit,
    onToggleRead: () -> Unit,
    onProgressChanged: (Float) -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateLineHeight: (Float) -> Unit,
    onUpdateTheme: (ReaderThemeMode) -> Unit,
    onUpdateFontStyle: (ReaderFontStyle) -> Unit,
    onUpdateKeepAwake: (Boolean) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val palette = paletteFor(settings.themeMode)
    val accent = tantraAccent(story.tantraNumber)
    val bodyFamily = when (settings.fontStyle) {
        ReaderFontStyle.SERIF -> DevanagariSerifFamily
        ReaderFontStyle.SANS -> DevanagariSansFamily
    }

    var chromeVisible by remember { mutableStateOf(true) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val scrollProgress by remember {
        derivedStateOf {
            if (scrollState.maxValue <= 0) 1f
            else (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
        }
    }

    // Keep screen awake inside reader when enabled
    DisposableEffect(settings.keepScreenAwake) {
        val window = (context as? Activity)?.window
        if (settings.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // TextToSpeech for Hindi audio storytelling
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = instance?.setLanguage(Locale("hi", "IN"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                instance?.setSpeechRate(0.92f)
            }
        }
        instance
    }

    DisposableEffect(tts) {
        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // Stop speech when switching stories
    LaunchedEffect(story.id) {
        tts.stop()
        isSpeaking = false
        scrollState.scrollTo(0)
    }

    // Debounced progress persistence
    LaunchedEffect(scrollState.value, story.id) {
        delay(350)
        onProgressChanged(scrollProgress)
    }

    fun shareStory() {
        val shareText = buildString {
            append("सम्पूर्ण पंचतंत्र — कहानी ${story.code}: ${story.title}\n\n")
            append("💡 सीख: ${story.moral}\n\n")
            append("(${tantraTitle} • पंडित विष्णु शर्मा)")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, story.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "कहानी की सीख साझा करें"))
    }

    fun toggleSpeech() {
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
            return
        }
        if (!ttsReady) {
            onNotify("इस डिवाइस पर हिंदी ऑडियो वॉइस उपलब्ध नहीं है।")
            return
        }
        val speechText = buildString {
            append("कहानी ${story.code}, ${story.title}। ")
            story.paragraphs.forEach {
                append(it)
                append(" ")
            }
            append("सीख। ")
            append(story.moral)
        }
        // Keep chunk safely under TTS max utterance limit (4000 chars)
        val trimmed = speechText.take(3900)
        isSpeaking = true
        tts.speak(trimmed, TextToSpeech.QUEUE_FLUSH, null, "story_${story.id}")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Main scrollable reading canvas
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { chromeVisible = !chromeVisible }
                .padding(horizontal = 22.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(74.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
            ) {
                // Tantra Breadcrumb Chip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (settings.themeMode == ReaderThemeMode.NIGHT) 0.25f else 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "तंत्र ${story.tantraNumber} • $tantraTitle",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFF3C38E) else accent
                        )
                    }
                    if (story.isSavedOffline) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = "ऑफ़लाइन सहेजी गई",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ऑफ़लाइन",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "कहानी ${story.code}: ${story.title}",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = DevanagariSerifFamily,
                        fontSize = (settings.fontSizeSp + 7f).sp,
                        lineHeight = ((settings.fontSizeSp + 7f) * 1.38f).sp
                    ),
                    color = palette.ink
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "पठन समय: लगभग ${story.estimatedMinutes} मिनट • ${story.wordCount} शब्द",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )

                Spacer(modifier = Modifier.height(16.dp))
                OrnamentalDivider(
                    color = (if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFE4B963) else accent).copy(alpha = 0.55f)
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Story Paragraphs
                story.paragraphs.forEachIndexed { index, paragraph ->
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = bodyFamily,
                            fontSize = settings.fontSizeSp.sp,
                            lineHeight = (settings.fontSizeSp * settings.lineHeightMultiplier).sp
                        ),
                        color = palette.ink,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (index < story.paragraphs.lastIndex) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Ornate Moral ("सीख") Callout Box matching the original PDF
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.moralBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reader_moral_box")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(56.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFE4B963) else accent
                                )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFE4B963) else MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "सीख",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFF6D993) else accent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = story.moral,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DevanagariSerifFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = settings.fontSizeSp.sp,
                                    lineHeight = (settings.fontSizeSp * 1.55f).sp
                                ),
                                color = palette.ink
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Mark Read & Share Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleRead,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (story.isRead) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_mark_read_button")
                    ) {
                        Icon(
                            imageVector = if (story.isRead) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (story.isRead) "पढ़ी गई ✓" else "पूरी पढ़ी चिह्नित करें", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = ::shareStory,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("reader_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "साझा करें",
                            tint = palette.ink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("साझा करें", color = palette.ink)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Prev / Next Story Navigation Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (previousStory != null) {
                        ChapterNavCard(
                            label = "पिछली कहानी",
                            title = "${previousStory.code} ${previousStory.title}",
                            isNext = false,
                            palette = palette,
                            onClick = { onNavigateToStory(previousStory.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reader_prev_story")
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (nextStory != null) {
                        ChapterNavCard(
                            label = "अगली कहानी",
                            title = "${nextStory.code} ${nextStory.title}",
                            isNext = true,
                            palette = palette,
                            onClick = { onNavigateToStory(nextStory.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reader_next_story")
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(92.dp))
            }
        }

        // Top Bar + Reading Progress Indicator
        AnimatedVisibility(
            visible = chromeVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = palette.surfaceBar.copy(alpha = 0.96f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("reader_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "वापस",
                                tint = palette.ink
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "कहानी ${story.code} • ${(scrollProgress * 100).toInt()}% पढ़ी",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted
                            )
                        }
                        IconButton(
                            onClick = onToggleOffline,
                            modifier = Modifier.testTag("reader_offline_button")
                        ) {
                            Icon(
                                imageVector = if (story.isSavedOffline) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                                contentDescription = if (story.isSavedOffline) "ऑफ़लाइन सहेजी गई" else "ऑफ़लाइन सहेजें",
                                tint = if (story.isSavedOffline) MaterialTheme.colorScheme.secondary else palette.ink
                            )
                        }
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (story.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (story.isBookmarked) "बुकमार्क हटाएँ" else "बुकमार्क करें",
                                tint = if (story.isBookmarked) MaterialTheme.colorScheme.tertiary else palette.ink
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { scrollProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFE4B963) else accent,
                        trackColor = palette.muted.copy(alpha = 0.2f)
                    )
                }
            }
        }

        // Bottom Reader Controls Bar (Audio Read-Aloud, Typography Aa, Prev/Next)
        AnimatedVisibility(
            visible = chromeVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = palette.surfaceBar.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(
                        onClick = { previousStory?.let { onNavigateToStory(it.id) } },
                        enabled = previousStory != null
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "पिछली कहानी",
                            tint = if (previousStory != null) palette.ink else palette.muted.copy(alpha = 0.35f)
                        )
                    }

                    IconButton(
                        onClick = ::toggleSpeech,
                        modifier = Modifier.testTag("reader_audio_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Outlined.RecordVoiceOver,
                            contentDescription = if (isSpeaking) "ऑडियो रोकें" else "सुनें",
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary else palette.ink
                        )
                    }

                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextFields,
                            contentDescription = "फ़ॉन्ट एवं थीम",
                            tint = palette.ink
                        )
                    }

                    IconButton(
                        onClick = ::shareStory
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "साझा करें",
                            tint = palette.ink
                        )
                    }

                    IconButton(
                        onClick = { nextStory?.let { onNavigateToStory(it.id) } },
                        enabled = nextStory != null
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "अगली कहानी",
                            tint = if (nextStory != null) palette.ink else palette.muted.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }

        // Typography & Theme Settings Bottom Sheet
        if (showSettingsSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showSettingsSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "पठन सुविधाएँ (थीम व अक्षर)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Reader Theme Picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "पृष्ठ थीम",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ReaderThemeMode.entries.forEachIndexed { idx, mode ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = ReaderThemeMode.entries.size
                                    ),
                                    onClick = { onUpdateTheme(mode) },
                                    selected = settings.themeMode == mode,
                                    modifier = Modifier.testTag("reader_theme_${mode.name.lowercase()}")
                                ) {
                                    Text(mode.label)
                                }
                            }
                        }
                    }

                    // Font Style Picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "फ़ॉन्ट शैली",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ReaderFontStyle.entries.forEachIndexed { idx, style ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = ReaderFontStyle.entries.size
                                    ),
                                    onClick = { onUpdateFontStyle(style) },
                                    selected = settings.fontStyle == style
                                ) {
                                    Text(style.label)
                                }
                            }
                        }
                    }

                    // Font Size Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("अक्षर का आकार", style = MaterialTheme.typography.labelLarge)
                            Text("${settings.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                        }
                        Slider(
                            value = settings.fontSizeSp,
                            onValueChange = onUpdateFontSize,
                            valueRange = 14f..28f,
                            steps = 13,
                            modifier = Modifier.testTag("reader_font_size_slider")
                        )
                    }

                    // Line Spacing Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("पंक्तियों के बीच दूरी", style = MaterialTheme.typography.labelLarge)
                            Text(String.format(Locale.US, "%.1fx", settings.lineHeightMultiplier), style = MaterialTheme.typography.labelMedium)
                        }
                        Slider(
                            value = settings.lineHeightMultiplier,
                            onValueChange = onUpdateLineHeight,
                            valueRange = 1.4f..2.2f
                        )
                    }

                    // Keep Screen Awake Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("स्क्रीन चालू रखें", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "पढ़ते समय स्क्रीन स्वतः बंद न हो",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.keepScreenAwake,
                            onCheckedChange = onUpdateKeepAwake
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun ChapterNavCard(
    label: String,
    title: String,
    isNext: Boolean,
    palette: ReaderPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = palette.moralBg
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, palette.muted.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                .padding(PaddingValues(horizontal = 12.dp, vertical = 10.dp)),
            horizontalAlignment = if (isNext) Alignment.End else Alignment.Start
        ) {
            Text(
                text = if (isNext) "$label →" else "← $label",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
