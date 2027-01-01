package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StoryEntity
import com.example.ui.theme.TantraBgTints
import com.example.ui.theme.TantraColors
import java.util.Locale

fun tantraAccent(number: Int): Color =
    TantraColors.getOrElse((number - 1).coerceIn(0, TantraColors.lastIndex)) { TantraColors.first() }

fun tantraTint(number: Int): Color =
    TantraBgTints.getOrElse((number - 1).coerceIn(0, TantraBgTints.lastIndex)) { TantraBgTints.first() }

@DrawableRes
fun tantraIllustrationRes(number: Int): Int = when (number) {
    1 -> R.drawable.img_tantra_1
    2 -> R.drawable.img_tantra_2
    3 -> R.drawable.img_tantra_3
    4 -> R.drawable.img_tantra_4
    5 -> R.drawable.img_tantra_5
    else -> R.drawable.img_tantra_1
}

fun tantraFriendlyName(number: Int): String = when (number) {
    1 -> "शेर और लोमड़ी"
    2 -> "प्यारे दोस्त"
    3 -> "कौवा और उल्लू"
    4 -> "बंदर और मगर"
    5 -> "सोच-समझकर चलो"
    else -> "कहानी"
}

fun tantraEmoji(number: Int): String = when (number) {
    1 -> "🦁"
    2 -> "🐢"
    3 -> "🦉"
    4 -> "🐒"
    5 -> "🦚"
    else -> "📖"
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.2f MB", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.0f KB", kb)
    }
}

/**
 * Loads bundled storybook raster illustrations asynchronously via Coil
 * with LocalInspectionMode preview support.
 */
@Composable
fun StorybookArt(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun OrnamentalDivider(
    color: Color = MaterialTheme.colorScheme.tertiary,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(0f, cy),
            end = Offset(cx - 32f, cy),
            strokeWidth = 3.5f
        )
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(cx + 32f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 3.5f
        )
        drawCircle(color = color, radius = 6.5f, center = Offset(cx, cy))
        drawCircle(color = color.copy(alpha = 0.65f), radius = 4f, center = Offset(cx - 19f, cy))
        drawCircle(color = color.copy(alpha = 0.65f), radius = 4f, center = Offset(cx + 19f, cy))
    }
}

/**
 * Playful, pillowy, illustrated story card designed for a 6-year-old child:
 * - Rounded animal picture thumbnail matching the story's Tantra
 * - Big readable rounded title + reading time pill
 * - Golden star badge when the child finishes reading a story
 * - Big friendly heart (bookmark) and offline bag icon buttons (>= 48dp target)
 */
@Composable
fun StoryListCard(
    story: StoryEntity,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleOffline: () -> Unit,
    modifier: Modifier = Modifier,
    showTantraTag: Boolean = true
) {
    val accent = tantraAccent(story.tantraNumber)
    val tint = tantraTint(story.tantraNumber)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen)
            .testTag("story_card_${story.code}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = accent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(start = 12.dp, top = 12.dp, end = 6.dp, bottom = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Cute Illustrated Thumbnail with story number badge
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(tint)
                        .border(1.5.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                ) {
                    StorybookArt(
                        drawableRes = tantraIllustrationRes(story.tantraNumber),
                        contentDescription = tantraFriendlyName(story.tantraNumber),
                        modifier = Modifier.fillMaxSize()
                    )
                    // Small story number pill at bottom-start
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = story.code,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    // Star reward if read!
                    if (story.isRead) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD54F))
                                .border(1.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "पढ़ ली गई",
                                tint = Color(0xFF7A4E00),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = story.preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_story_${story.code}")
                ) {
                    Icon(
                        imageVector = if (story.isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (story.isBookmarked) "पसंद हटाएँ" else "पसंद करें",
                        tint = if (story.isBookmarked) Color(0xFFE53955) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showTantraTag) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${tantraEmoji(story.tantraNumber)} ${tantraFriendlyName(story.tantraNumber)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${story.estimatedMinutes} मिनट",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (story.isRead) {
                        Text(
                            text = "⭐ हो गई!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                IconButton(
                    onClick = onToggleOffline,
                    modifier = Modifier.testTag("offline_toggle_${story.code}")
                ) {
                    Icon(
                        imageVector = if (story.isSavedOffline) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                        contentDescription = if (story.isSavedOffline) "बस्ते में सेव है" else "बस्ते में सेव करें",
                        tint = if (story.isSavedOffline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
