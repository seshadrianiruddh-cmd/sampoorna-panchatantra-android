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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.MenuBook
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StoryEntity
import com.example.ui.MainUiState
import com.example.ui.OfflineFilterTab
import com.example.ui.components.StoryListCard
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
                text = "मेरा संग्रह एवं ऑफ़लाइन",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "इंटरनेट के बिना कभी भी पढ़ें • बुकमार्क एवं प्रगति सहेजें",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Offline Storage Manager Hero Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (allSaved) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (allSaved) "पूरी किताब ऑफ़लाइन तैयार है" else "ऑफ़लाइन संग्रह",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "$offlineCount / $totalStories कहानियाँ • ${formatBytes(state.offlineBytesTotal)} स्टोरेज",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        if (state.isOfflineBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { (offlineCount.toFloat() / totalStories.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f)
                    )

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
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            shape = RoundedCornerShape(12.dp),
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
                                text = if (allSaved) "सभी सहेजी गईं" else "सभी सहेजें",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onRemoveAllOffline,
                            enabled = offlineCount > 0 && !state.isOfflineBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("clear_all_offline_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "ऑफ़लाइन कॉपी हटाएँ",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("साफ़ करें", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Tabs: Offline / Bookmarks / Completed
        PrimaryTabRow(
            selectedTabIndex = state.offlineTabFilter.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
        ) {
            OfflineFilterTab.entries.forEach { tab ->
                val count = when (tab) {
                    OfflineFilterTab.OFFLINE -> state.offlineStories.size
                    OfflineFilterTab.BOOKMARKS -> state.bookmarkedStories.size
                    OfflineFilterTab.COMPLETED -> state.readStories.size
                }
                Tab(
                    selected = state.offlineTabFilter == tab,
                    onClick = { onSelectTab(tab) },
                    text = {
                        Text(
                            text = "${tab.label} ($count)",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (displayedStories.isEmpty()) {
                item {
                    EmptyShelfState(tab = state.offlineTabFilter)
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
private fun EmptyShelfState(tab: OfflineFilterTab) {
    val (icon, title, subtitle) = when (tab) {
        OfflineFilterTab.OFFLINE -> Triple(
            Icons.Outlined.CloudDownload,
            "अभी कोई कहानी ऑफ़लाइन सहेजी नहीं गई",
            "ऊपर 'सभी सहेजें' दबाएँ या किसी भी कहानी के डाउनलोड आइकन पर टैप करें।"
        )
        OfflineFilterTab.BOOKMARKS -> Triple(
            Icons.Outlined.BookmarkBorder,
            "कोई बुकमार्क नहीं है",
            "पसंदीदा कहानियों को यहाँ सहेजने के लिए बुकमार्क आइकन पर टैप करें।"
        )
        OfflineFilterTab.COMPLETED -> Triple(
            Icons.Outlined.MenuBook,
            "अभी कोई कहानी पूरी नहीं हुई",
            "कहानी को अंत तक पढ़ें या रीडर में 'पढ़ी गई' चिह्नित करें।"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 52.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
