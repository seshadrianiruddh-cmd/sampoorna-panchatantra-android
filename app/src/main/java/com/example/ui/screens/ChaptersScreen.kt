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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StoryEntity
import com.example.ui.MainUiState
import com.example.ui.components.StoryListCard
import com.example.ui.components.tantraAccent

@Composable
fun ChaptersScreen(
    state: MainUiState,
    onSelectTantra: (Int?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenStory: (Int) -> Unit,
    onToggleBookmark: (StoryEntity) -> Unit,
    onToggleOffline: (StoryEntity) -> Unit,
    onSaveTantraOffline: (Int, String) -> Unit,
    onRemoveTantraOffline: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tantras = state.bookInfo?.tantras ?: emptyList()
    val filtered = state.filteredChapterStories
    val activeTantra = tantras.firstOrNull { it.number == state.selectedTantraFilter }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Search Bar
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
        ) {
            Text(
                text = "विषय-सूची",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${filtered.size} नीतिकथाएँ उपलब्ध • ऑफ़लाइन पठन के लिए तैयार",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("कहानी, संख्या (1.9) या सीख खोजें…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "खोजें"
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "साफ़ करें"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapters_search_input")
            )
        }

        // Tantra Filter Chips
        LazyRow(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedTantraFilter == null,
                    onClick = { onSelectTantra(null) },
                    label = { Text("सभी (${state.allStories.size})") },
                    modifier = Modifier.testTag("filter_tantra_all")
                )
            }
            items(tantras, key = { it.number }) { t ->
                val accent = tantraAccent(t.number)
                val isSelected = state.selectedTantraFilter == t.number
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectTantra(if (isSelected) null else t.number) },
                    label = { Text("${t.number}. ${t.title.substringBefore(" /")}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.16f),
                        selectedLabelColor = accent
                    ),
                    modifier = Modifier.testTag("filter_tantra_${t.number}")
                )
            }
        }

        // Stories List
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Optional active Tantra summary & bulk offline save card
            activeTantra?.let { tantra ->
                item(key = "tantra_banner_${tantra.number}") {
                    val accent = tantraAccent(tantra.number)
                    val storiesInTantra = state.allStories.filter { it.tantraNumber == tantra.number }
                    val allSaved = storiesInTantra.isNotEmpty() && storiesInTantra.all { it.isSavedOffline }
                    val savedCount = storiesInTantra.count { it.isSavedOffline }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = accent.copy(alpha = 0.09f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "खंड ${tantra.number}: ${tantra.title}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                            Text(
                                text = tantra.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tantra.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ऑफ़लाइन सहेजी गईं: $savedCount/${storiesInTantra.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                TextButton(
                                    onClick = {
                                        if (allSaved) {
                                            onRemoveTantraOffline(tantra.number, tantra.title)
                                        } else {
                                            onSaveTantraOffline(tantra.number, tantra.title)
                                        }
                                    },
                                    modifier = Modifier.testTag("tantra_offline_action_${tantra.number}")
                                ) {
                                    Icon(
                                        imageVector = if (allSaved) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (allSaved) "हटाएँ" else "खंड ऑफ़लाइन सहेजें",
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "कोई कहानी नहीं मिली",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "कोई अन्य शब्द या खंड चुनकर देखें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { story ->
                    StoryListCard(
                        story = story,
                        onOpen = { onOpenStory(story.id) },
                        onToggleBookmark = { onToggleBookmark(story) },
                        onToggleOffline = { onToggleOffline(story) },
                        showTantraTag = state.selectedTantraFilter == null
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
