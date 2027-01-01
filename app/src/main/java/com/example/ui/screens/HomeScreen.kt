package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StoryEntity
import com.example.data.TantraInfo
import com.example.ui.MainUiState
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.StoryListCard
import com.example.ui.components.StorybookArt
import com.example.ui.components.tantraAccent
import com.example.ui.components.tantraEmoji
import com.example.ui.components.tantraFriendlyName
import com.example.ui.components.tantraIllustrationRes

@Composable
fun HomeScreen(
    state: MainUiState,
    onOpenStory: (Int) -> Unit,
    onOpenTantra: (Int) -> Unit,
    onOpenChapters: () -> Unit,
    onOpenOfflineLibrary: () -> Unit,
    onToggleBookmark: (StoryEntity) -> Unit,
    onToggleOffline: (StoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookInfo = state.bookInfo
    val totalCount = state.allStories.size.coerceAtLeast(1)
    val offlineCount = state.offlineStories.size
    val readCount = state.readStories.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sunny Kids Storybook Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFA726),
                                Color(0xFFFFCE6B),
                                MaterialTheme.colorScheme.background
                            ),
                            startY = 0f,
                            endY = 760f
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Friendly greeting bar + golden star counter pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "नमस्ते नन्हे दोस्त! 👋",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF4A2500)
                            )
                            Text(
                                text = "आज कौन-सी कहानी सुननी है?",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B3A00)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFF8D6),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenOfflineLibrary)
                                .border(2.dp, Color(0xFFFFC107), CircleShape)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "कमाए हुए सितारे",
                                    tint = Color(0xFFF5A300),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "$readCount स्टार्स",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF5D3A00)
                                )
                            }
                        }
                    }

                    // Illustrated Main Book Hero Card
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFFFFFDF7),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.5.dp, Color(0xFFFFD57A), RoundedCornerShape(28.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            StorybookArt(
                                drawableRes = R.drawable.cover_front,
                                contentDescription = stringResource(R.string.cover_front_desc),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(114.dp)
                                    .aspectRatio(0.73f)
                                    .shadow(8.dp, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(2.dp, Color(0xFFFFB74D), RoundedCornerShape(18.dp))
                                    .clickable {
                                        val target = state.lastReadStory?.id ?: state.allStories.firstOrNull()?.id
                                        if (target != null) onOpenStory(target)
                                    }
                                    .testTag("home_cover_image")
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFFE3F7EC))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "✨ 67 मज़ेदार कहानियाँ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF14784B)
                                    )
                                }

                                Text(
                                    text = bookInfo?.title ?: stringResource(R.string.book_title_full),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color(0xFF42210B)
                                )

                                Text(
                                    text = "बिना इंटरनेट के पढ़ो और सुनो!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF7B563D)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        val target = state.lastReadStory?.id ?: state.allStories.firstOrNull()?.id
                                        if (target != null) onOpenStory(target)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("home_start_reading_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (state.lastReadStory != null) "फिर से पढ़ो!" else "चलो पढ़ें!",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cute Kid-Friendly Progress Pills
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KidBadgePill(
                    emoji = "📚",
                    value = "${state.allStories.size}",
                    label = "कहानियाँ",
                    bgColor = Color(0xFFFFE7D1),
                    textColor = Color(0xFFB34700),
                    onClick = onOpenChapters,
                    modifier = Modifier.weight(1f)
                )
                KidBadgePill(
                    emoji = "🎒",
                    value = "$offlineCount/$totalCount",
                    label = "बस्ते में",
                    bgColor = Color(0xFFD7F4E6),
                    textColor = Color(0xFF0E6E43),
                    onClick = onOpenOfflineLibrary,
                    modifier = Modifier.weight(1f)
                )
                KidBadgePill(
                    emoji = "⭐",
                    value = "$readCount",
                    label = "पढ़ी गईं",
                    bgColor = Color(0xFFFFF3BD),
                    textColor = Color(0xFF8A6200),
                    onClick = onOpenOfflineLibrary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Continue Reading Illustrated Card
        state.lastReadStory?.let { recent ->
            item {
                Spacer(modifier = Modifier.height(18.dp))
                KidsContinueCard(
                    story = recent,
                    onClick = { onOpenStory(recent.id) },
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp)
                )
            }
        }

        // Five Illustrated Jungle Worlds (Tantras)
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🌈 कहानियों की 5 दुनिया",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = onOpenChapters,
                    modifier = Modifier.testTag("home_view_all_chapters")
                ) {
                    Text("सब देखो", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(bookInfo?.tantras ?: emptyList(), key = { it.number }) { tantra ->
                    val storiesInTantra = state.allStories.filter { it.tantraNumber == tantra.number }
                    val done = storiesInTantra.count { it.isRead }
                    val saved = storiesInTantra.count { it.isSavedOffline }
                    IllustratedTantraCard(
                        tantra = tantra,
                        readCount = done,
                        offlineCount = saved,
                        onClick = { onOpenTantra(tantra.number) }
                    )
                }
            }
        }

        // Moral of the Day Golden Star Card
        state.moralOfDayStory?.let { daily ->
            item {
                Spacer(modifier = Modifier.height(22.dp))
                Surface(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { onOpenStory(daily.id) }
                        .testTag("moral_of_day_card"),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .border(
                                2.dp,
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                                RoundedCornerShape(26.dp)
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StorybookArt(
                            drawableRes = tantraIllustrationRes(daily.tantraNumber),
                            contentDescription = daily.title,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "💡 आज की अच्छी बात",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "“${daily.moral}”",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "पढ़ें: ${daily.title} →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Featured Kids Favorite Stories
        item {
            Spacer(modifier = Modifier.height(22.dp))
            OrnamentalDivider(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 32.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⭐ बच्चों की मनपसंद कहानियाँ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        val featuredCodes = listOf("1.9", "1.14", "2.2", "4.1", "3.12", "5.2", "1.2")
        val featuredStories = featuredCodes.mapNotNull { code ->
            state.allStories.firstOrNull { it.code == code }
        }.ifEmpty { state.allStories.take(5) }

        items(featuredStories, key = { it.id }) { story ->
            StoryListCard(
                story = story,
                onOpen = { onOpenStory(story.id) },
                onToggleBookmark = { onToggleBookmark(story) },
                onToggleOffline = { onToggleOffline(story) },
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun KidBadgePill(
    emoji: String,
    value: String,
    label: String,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.5.dp, textColor.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, style = MaterialTheme.typography.titleMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun KidsContinueCard(
    story: StoryEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = tantraAccent(story.tantraNumber)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("continue_reading_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .border(2.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StorybookArt(
                drawableRes = tantraIllustrationRes(story.tantraNumber),
                contentDescription = story.title,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(18.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📖 यहीं से आगे पढ़ो!",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { story.readProgress.coerceIn(0.06f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = accent,
                    trackColor = Color.White.copy(alpha = 0.65f)
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "आगे पढ़ो",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun IllustratedTantraCard(
    tantra: TantraInfo,
    readCount: Int,
    offlineCount: Int,
    onClick: () -> Unit
) {
    val accent = tantraAccent(tantra.number)
    val total = tantra.storyCount.coerceAtLeast(1)

    Surface(
        modifier = Modifier
            .width(214.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("tantra_card_${tantra.number}"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .border(2.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(26.dp))
        ) {
            // Full-width adorable watercolor illustration at top of card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                StorybookArt(
                    drawableRes = tantraIllustrationRes(tantra.number),
                    contentDescription = tantra.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${tantraEmoji(tantra.number)} भाग ${tantra.number}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                if (offlineCount == total) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = "बस्ते में सेव है",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = tantraFriendlyName(tantra.number),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tantra.title.substringBefore(" /")} • ${tantra.storyCount} कहानियाँ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { (readCount.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.16f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⭐ $readCount/$total स्टार्स",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
