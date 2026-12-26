package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.MainViewModel
import com.example.ui.screens.BookInfoScreen
import com.example.ui.screens.ChaptersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OfflineLibraryScreen
import com.example.ui.screens.StoryReaderScreen
import com.example.ui.theme.PanchatantraTheme

private enum class AppTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    CHAPTERS("chapters", R.string.nav_chapters, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    OFFLINE("offline", R.string.nav_offline, Icons.Filled.CloudDone, Icons.Outlined.CloudDownload),
    BOOK("book", R.string.nav_book, Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks)
}

private const val ROUTE_READER = "reader/{storyId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PanchatantraTheme {
                PanchatantraApp()
            }
        }
    }
}

@Composable
private fun PanchatantraApp(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isReaderOpen = currentRoute?.startsWith("reader/") == true

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun openStory(storyId: Int) {
        viewModel.markStoryOpened(storyId)
        navController.navigate("reader/$storyId") {
            launchSingleTop = true
        }
    }

    fun navigateToTab(tab: AppTab) {
        navController.navigate(tab.route) {
            popUpTo(AppTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (state.isLoading) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "सम्पूर्ण पंचतंत्र तैयार हो रहा है…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
        return
    }

    if (state.errorMessage != null) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = state.errorMessage ?: "त्रुटि",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isReaderOpen && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isReaderOpen && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppTab.HOME.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppTab.HOME.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            HomeScreen(
                                state = state,
                                onOpenStory = ::openStory,
                                onOpenTantra = { tantraNum ->
                                    viewModel.selectTantraFilter(tantraNum)
                                    navigateToTab(AppTab.CHAPTERS)
                                },
                                onOpenChapters = {
                                    viewModel.selectTantraFilter(null)
                                    navigateToTab(AppTab.CHAPTERS)
                                },
                                onOpenOfflineLibrary = { navigateToTab(AppTab.OFFLINE) },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onToggleOffline = viewModel::toggleOfflineSave
                            )
                        }
                    }

                    composable(AppTab.CHAPTERS.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            ChaptersScreen(
                                state = state,
                                onSelectTantra = viewModel::selectTantraFilter,
                                onSearchChange = viewModel::updateSearchQuery,
                                onOpenStory = ::openStory,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onToggleOffline = viewModel::toggleOfflineSave,
                                onSaveTantraOffline = viewModel::saveTantraOffline,
                                onRemoveTantraOffline = viewModel::removeTantraOffline
                            )
                        }
                    }

                    composable(AppTab.OFFLINE.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            OfflineLibraryScreen(
                                state = state,
                                onSelectTab = viewModel::selectOfflineTab,
                                onOpenStory = ::openStory,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onToggleOffline = viewModel::toggleOfflineSave,
                                onSaveAllOffline = viewModel::saveAllOffline,
                                onRemoveAllOffline = viewModel::removeAllOffline
                            )
                        }
                    }

                    composable(AppTab.BOOK.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            BookInfoScreen(state = state)
                        }
                    }

                    composable(
                        route = ROUTE_READER,
                        arguments = listOf(navArgument("storyId") { type = NavType.IntType })
                    ) { entry ->
                        val storyId = entry.arguments?.getInt("storyId") ?: return@composable
                        val ordered = state.allStories
                        val idx = ordered.indexOfFirst { it.id == storyId }
                        val story = ordered.getOrNull(idx) ?: return@composable
                        val prev = if (idx > 0) ordered[idx - 1] else null
                        val next = if (idx in 0 until ordered.lastIndex) ordered[idx + 1] else null
                        val tantraTitle = state.bookInfo?.tantras
                            ?.firstOrNull { it.number == story.tantraNumber }
                            ?.title
                            ?: "तंत्र ${story.tantraNumber}"

                        StoryReaderScreen(
                            story = story,
                            tantraTitle = tantraTitle,
                            previousStory = prev,
                            nextStory = next,
                            settings = state.readerSettings,
                            onBack = { navController.popBackStack() },
                            onNavigateToStory = { nextId ->
                                viewModel.markStoryOpened(nextId)
                                navController.navigate("reader/$nextId") {
                                    popUpTo(ROUTE_READER) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onToggleBookmark = { viewModel.toggleBookmark(story) },
                            onToggleOffline = { viewModel.toggleOfflineSave(story) },
                            onToggleRead = { viewModel.toggleRead(story) },
                            onProgressChanged = { progress ->
                                viewModel.updateReadingProgress(story.id, progress)
                            },
                            onUpdateFontSize = viewModel::updateFontSize,
                            onUpdateLineHeight = viewModel::updateLineHeight,
                            onUpdateTheme = viewModel::updateReaderTheme,
                            onUpdateFontStyle = viewModel::updateReaderFontStyle,
                            onUpdateKeepAwake = viewModel::updateKeepScreenAwake,
                            onNotify = { msg -> viewModel.showMessage(msg) }
                        )
                    }
                }
            }
        }
    }
}
