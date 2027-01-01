package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.Looper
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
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
import com.example.ui.components.StorybookArt
import com.example.ui.components.tantraAccent
import com.example.ui.components.tantraEmoji
import com.example.ui.components.tantraFriendlyName
import com.example.ui.components.tantraIllustrationRes
import com.example.ui.theme.DevanagariSansFamily
import com.example.ui.theme.DevanagariSerifFamily
import com.example.ui.theme.KidsRoundedFamily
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
        surfaceBar = Color(0xFFFFF3DC),
        ink = ReaderPaperInk,
        muted = ReaderPaperMuted,
        moralBg = ReaderPaperMoralBg
    )
    ReaderThemeMode.SEPIA -> ReaderPalette(
        background = ReaderSepiaBg,
        surfaceBar = Color(0xFFEBD7B5),
        ink = ReaderSepiaInk,
        muted = ReaderSepiaMuted,
        moralBg = ReaderSepiaMoralBg
    )
    ReaderThemeMode.NIGHT -> ReaderPalette(
        background = ReaderNightBg,
        surfaceBar = Color(0xFF28233C),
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

    DisposableEffect(settings.keepScreenAwake) {
        val window = (context as? Activity)?.window
        if (settings.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = instance?.setLanguage(Locale("hi", "IN"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                instance?.setSpeechRate(0.88f) // Slightly gentler pace for a 6-year-old child
            }
        }
        instance
    }

    DisposableEffect(tts) {
        val mainHandler = Handler(Looper.getMainLooper())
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

    LaunchedEffect(story.id) {
        tts.stop()
        isSpeaking = false
        scrollState.scrollTo(0)
    }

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
        context.startActivity(Intent.createChooser(intent, "कहानी साझा करो"))
    }

    fun toggleSpeech() {
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
            return
        }
        if (!ttsReady) {
            onNotify("इस फ़ोन में हिंदी आवाज़ अभी उपलब्ध नहीं है।")
            return
        }
        val speechText = buildString {
            append("कहानी ${story.title}। ")
            story.paragraphs.forEach {
                append(it)
                append(" ")
            }
            append("आज की सीख। ")
            append(story.moral)
        }
        val trimmed = speechText.take(3900)
        isSpeaking = true
        tts.speak(trimmed, TextToSpeech.QUEUE_FLUSH, null, "story_${story.id}")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { chromeVisible = !chromeVisible }
                .padding(horizontal = 20.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(72.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
            ) {
                // Big Adorable Storybook Illustration Banner at top of EVERY story!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(28.dp))
                        .border(3.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                ) {
                    StorybookArt(
                        drawableRes = tantraIllustrationRes(story.tantraNumber),
                        contentDescription = story.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${tantraEmoji(story.tantraNumber)} ${tantraFriendlyName(story.tantraNumber)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    if (story.isRead) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD54F))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "⭐ स्टार मिला!",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF5D3A00)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = story.title,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = KidsRoundedFamily,
                        fontSize = (settings.fontSizeSp + 8f).sp,
                        lineHeight = ((settings.fontSizeSp + 8f) * 1.32f).sp
                    ),
                    color = palette.ink
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "कहानी ${story.code} • लगभग ${story.estimatedMinutes} मिनट",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Big Friendly "Listen to Story!" Hero Button for 6-year-olds
                Button(
                    onClick = ::toggleSpeech,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSpeaking) Color(0xFFD63B2F) else accent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reader_hero_listen_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Outlined.RecordVoiceOver,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSpeaking) "आवाज़ बंद करो ⏹️" else "कहानी सुनो! 🔊",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                OrnamentalDivider(
                    color = (if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFFFD966) else accent).copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Easy-to-read story paragraphs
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
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Cheerful Golden Moral Box
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.moralBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            2.5.dp,
                            (if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFFFD966) else Color(0xFFF5B700)).copy(alpha = 0.55f),
                            RoundedCornerShape(24.dp)
                        )
                        .testTag("reader_moral_box")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "💡 इस कहानी की सीख",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = KidsRoundedFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFFFE082) else accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "“${story.moral}”",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = KidsRoundedFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (settings.fontSizeSp + 1f).sp,
                                lineHeight = (settings.fontSizeSp * 1.55f).sp
                            ),
                            color = palette.ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Big "I Finished Reading! Earn Star!" Reward Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleRead,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (story.isRead) Color(0xFF1E9B63) else Color(0xFFF5A300),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_mark_read_button")
                    ) {
                        Icon(
                            imageVector = if (story.isRead) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (story.isRead) "वाह! स्टार मिला ⭐" else "मैंने पढ़ लिया! ⭐",
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = ::shareStory,
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                        modifier = Modifier.testTag("reader_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "बाँटो",
                            tint = palette.ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Chunky Storybook Prev / Next Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (previousStory != null) {
                        KidChapterNavCard(
                            label = "पिछली",
                            title = previousStory.title,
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
                        KidChapterNavCard(
                            label = "अगली कहानी",
                            title = nextStory.title,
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

                Spacer(modifier = Modifier.height(94.dp))
            }
        }

        // Top Bar
        AnimatedVisibility(
            visible = chromeVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = palette.surfaceBar.copy(alpha = 0.96f),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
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
                                text = "${tantraEmoji(story.tantraNumber)} कहानी ${story.code} • ${(scrollProgress * 100).toInt()}%",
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
                                contentDescription = "बस्ते में रखो",
                                tint = if (story.isSavedOffline) MaterialTheme.colorScheme.secondary else palette.ink
                            )
                        }
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (story.isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "पसंद करो",
                                tint = if (story.isBookmarked) Color(0xFFE53955) else palette.ink
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { scrollProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = if (settings.themeMode == ReaderThemeMode.NIGHT) Color(0xFFFFD966) else accent,
                        trackColor = palette.muted.copy(alpha = 0.2f)
                    )
                }
            }
        }

        // Bottom Controls Bar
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
                            contentDescription = "पिछली",
                            tint = if (previousStory != null) palette.ink else palette.muted.copy(alpha = 0.35f)
                        )
                    }

                    IconButton(
                        onClick = ::toggleSpeech,
                        modifier = Modifier.testTag("reader_audio_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Outlined.RecordVoiceOver,
                            contentDescription = "सुनो",
                            tint = if (isSpeaking) Color(0xFFD63B2F) else accent
                        )
                    }

                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextFields,
                            contentDescription = "अक्षर व रंग",
                            tint = palette.ink
                        )
                    }

                    IconButton(onClick = ::shareStory) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "बाँटो",
                            tint = palette.ink
                        )
                    }

                    IconButton(
                        onClick = { nextStory?.let { onNavigateToStory(it.id) } },
                        enabled = nextStory != null
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "अगली",
                            tint = if (nextStory != null) palette.ink else palette.muted.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }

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
                        text = "🎨 अक्षर और रंग बदलो",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("पन्ने का रंग", style = MaterialTheme.typography.labelLarge)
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

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("अक्षर की बनावट", style = MaterialTheme.typography.labelLarge)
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

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("अक्षर कितने बड़े हों?", style = MaterialTheme.typography.labelLarge)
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

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("लाइनों में जगह", style = MaterialTheme.typography.labelLarge)
                            Text(String.format(Locale.US, "%.1fx", settings.lineHeightMultiplier), style = MaterialTheme.typography.labelMedium)
                        }
                        Slider(
                            value = settings.lineHeightMultiplier,
                            onValueChange = onUpdateLineHeight,
                            valueRange = 1.4f..2.2f
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("स्क्रीन जली रहे", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "पढ़ते समय फ़ोन बंद न हो",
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
private fun KidChapterNavCard(
    label: String,
    title: String,
    isNext: Boolean,
    palette: ReaderPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = palette.moralBg
    ) {
        Column(
            modifier = Modifier
                .border(1.5.dp, palette.muted.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                .padding(PaddingValues(horizontal = 14.dp, vertical = 12.dp)),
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
