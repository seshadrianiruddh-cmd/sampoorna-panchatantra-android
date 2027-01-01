package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StoryEntity
import com.example.ui.MainUiState
import com.example.ui.OfflineFilterTab
import com.example.ui.components.StoryListCard
import com.example.ui.components.StorybookArt
import com.example.ui.components.formatBytes

@Composable
fun OfflineLibraryScreen(
    state: MainUiState,
    onSelectTab: (OfflineFilterTab) -> Unit,
    onOpenStory: (Int) -> Unit,
    onToggleBookmark: (StoryEntity) -> Unit,
    onToggleOffline: (StoryEntity) -> Unit,
    onSaveAllOffline: () -> Unit,
    onRemoveAllOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalStories = state.allStories.size.coerceAtLeast(1)
    val offlineCount = state.offlineStories.size
    val allSaved = offlineCount >= totalStories

    val displayedStories = when (state.offlineTabFilter) {
        OfflineFilterTab.OFFLINE -> state.offlineStories
        OfflineFilterTab.BOOKMARKS -> state.bookmarkedStories
        OfflineFilterTab.COMPLETED -> state.readStories
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp)
        ) {
            Text(
                text = "🎒 मेरा कहानियों का बस्ता",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "बिना इंटरनेट वाली कहानियाँ, पसंद की हुई और कमाए स्टार्स!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Illustrated Offline Magic Bag Hero Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .border(
                            2.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f),
                            RoundedCornerShape(26.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StorybookArt(
                            drawableRes = R.drawable.img_tantra_2,
                            contentDescription = "दोस्त जानवर",
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, Color.White, RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (allSaved) "वाह! सारी कहानियाँ बस्ते में हैं!" else "अपना बस्ता भरो!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "$offlineCount / $totalStories कहानियाँ • ${formatBytes(state.offlineBytesTotal)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (offlineCount.toFloat() / totalStories.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = Color.White.copy(alpha = 0.65f)
                            )
                        }
                        if (state.isOfflineBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSaveAllOffline,
                            enabled = !allSaved && !state.isOfflineBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_all_offline_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (allSaved) "सब तैयार हैं!" else "सारी रख लो!",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onRemoveAllOffline,
                            enabled = offlineCount > 0 && !state.isOfflineBusy,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("clear_all_offline_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "हटाओ",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("खाली करो", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Kid-friendly Tabs
        PrimaryTabRow(
            selectedTabIndex = state.offlineTabFilter.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
        ) {
            val labels = listOf(
                OfflineFilterTab.OFFLINE to "🎒 बस्ते में (${state.offlineStories.size})",
                OfflineFilterTab.BOOKMARKS to "❤️ पसंद (${state.bookmarkedStories.size})",
                OfflineFilterTab.COMPLETED to "⭐ स्टार्स (${state.readStories.size})"
            )
            labels.forEach { (tab, label) ->
                Tab(
                    selected = state.offlineTabFilter == tab,
                    onClick = { onSelectTab(tab) },
                    text = {
                        Text(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("offline_tab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (displayedStories.isEmpty()) {
                item {
                    EmptyKidShelfState(tab = state.offlineTabFilter)
                }
            } else {
                items(displayedStories, key = { it.id }) { story ->
                    StoryListCard(
                        story = story,
                        onOpen = { onOpenStory(story.id) },
                        onToggleBookmark = { onToggleBookmark(story) },
                        onToggleOffline = { onToggleOffline(story) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun EmptyKidShelfState(tab: OfflineFilterTab) {
    val (drawable, icon, title, subtitle) = when (tab) {
        OfflineFilterTab.OFFLINE -> Quad(
            R.drawable.img_tantra_4,
            Icons.Outlined.CloudDownload,
            "बस्ता अभी खाली है!",
            "ऊपर 'सारी रख लो!' दबाओ और बिना इंटरनेट के कहानियाँ पढ़ो।"
        )
        OfflineFilterTab.BOOKMARKS -> Quad(
            R.drawable.img_tantra_3,
            Icons.Outlined.FavoriteBorder,
            "अभी कोई कहानी ❤️ पसंद नहीं की",
            "जो कहानी अच्छी लगे, उस पर ❤️ दिल वाला बटन दबाओ!"
        )
        OfflineFilterTab.COMPLETED -> Quad(
            R.drawable.img_tantra_1,
            Icons.Outlined.StarOutline,
            "चलो पहला ⭐ स्टार कमाएँ!",
            "कोई भी कहानी पूरी पढ़ो और चमकता हुआ स्टार पाओ!"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StorybookArt(
                drawableRes = drawable,
                contentDescription = title,
                modifier = Modifier
                    .size(148.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(3.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
