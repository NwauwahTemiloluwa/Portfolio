package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.JsonBackupDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.ComposePostScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.FolioThemeExtras
import kotlinx.coroutines.launch

object FolioRoutes {
    const val HOME = "home"
    const val ARCHIVE = "archive"
    const val SAVED = "saved"
    const val ABOUT = "about"
    const val DETAIL = "detail/{itemId}"
    const val COMPOSE = "compose"
    const val EDIT = "edit/{itemId}"

    fun detail(itemId: String): String = "detail/$itemId"
    fun edit(itemId: String): String = "edit/$itemId"
}

private enum class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        route = FolioRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    ARCHIVE(
        route = FolioRoutes.ARCHIVE,
        labelRes = R.string.nav_archive,
        selectedIcon = Icons.Filled.LibraryBooks,
        unselectedIcon = Icons.Outlined.LibraryBooks,
        testTag = "nav_archive"
    ),
    SAVED(
        route = FolioRoutes.SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved"
    ),
    ABOUT(
        route = FolioRoutes.ABOUT,
        labelRes = R.string.nav_about,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.PersonOutline,
        testTag = "nav_about"
    )
}

@Composable
fun FolioApp(
    viewModel: PortfolioViewModel,
    navController: NavHostController = rememberNavController()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = TopTab.entries.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isDark = FolioThemeExtras.colors.isDark
    var showBackupDialog by remember { mutableStateOf(false) }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun handleBookmarkToggle(itemId: String) {
        viewModel.toggleBookmark(itemId) { added ->
            val msg = if (added) {
                context.getString(R.string.saved_added_toast)
            } else {
                context.getString(R.string.saved_removed_toast)
            }
            showMessage(msg)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (showBackupDialog) {
        JsonBackupDialog(
            userPostsCount = state.userPostsCount,
            exportJsonProvider = viewModel::exportPostsJson,
            onImportJson = viewModel::importPostsJson,
            onMessage = ::showMessage,
            onDismiss = { showBackupDialog = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = if (isTopLevel) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(FolioThemeExtras.colors.hairline)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            savedCount = state.bookmarkedIds.size
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unselectedIconColor = FolioThemeExtras.colors.inkTertiary,
                                        unselectedTextColor = FolioThemeExtras.colors.inkTertiary
                                    )
                                )
                            }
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
                if (isTopLevel && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            FloatingActionButton(
                                onClick = { navController.navigate(FolioRoutes.COMPOSE) },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                elevation = FloatingActionButtonDefaults.elevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 0.dp
                                ),
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 12.dp)
                                    .testTag("rail_new_post_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = stringResource(R.string.action_new_post)
                                )
                            }
                        },
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                modifier = Modifier.testTag("${tab.testTag}_rail"),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        savedCount = state.bookmarkedIds.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unselectedIconColor = FolioThemeExtras.colors.inkTertiary,
                                    unselectedTextColor = FolioThemeExtras.colors.inkTertiary
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = FolioRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(FolioRoutes.HOME) {
                        HomeScreen(
                            state = state,
                            onItemClick = { id -> navController.navigate(FolioRoutes.detail(id)) },
                            onCategorySelected = viewModel::selectHomeCategory,
                            onToggleBookmark = ::handleBookmarkToggle,
                            onViewArchive = { category ->
                                viewModel.jumpToArchiveWithCategory(category)
                                navigateToTab(FolioRoutes.ARCHIVE)
                            },
                            onToggleTheme = { viewModel.cycleTheme(isDark) },
                            onNewPost = { navController.navigate(FolioRoutes.COMPOSE) }
                        )
                    }

                    composable(FolioRoutes.ARCHIVE) {
                        ArchiveScreen(
                            state = state,
                            onSearchChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::selectArchiveCategory,
                            onSortSelected = viewModel::selectSortOption,
                            onToggleLayout = viewModel::toggleArchiveLayout,
                            onResetFilters = viewModel::resetArchiveFilters,
                            onItemClick = { id -> navController.navigate(FolioRoutes.detail(id)) },
                            onToggleBookmark = ::handleBookmarkToggle,
                            onNewPost = { navController.navigate(FolioRoutes.COMPOSE) }
                        )
                    }

                    composable(FolioRoutes.SAVED) {
                        SavedScreen(
                            state = state,
                            onItemClick = { id -> navController.navigate(FolioRoutes.detail(id)) },
                            onToggleBookmark = ::handleBookmarkToggle,
                            onExploreArchive = { navigateToTab(FolioRoutes.ARCHIVE) }
                        )
                    }

                    composable(FolioRoutes.ABOUT) {
                        AboutScreen(
                            state = state,
                            onEmailCopied = {
                                showMessage(context.getString(R.string.email_copied_toast))
                            },
                            onOpenBackup = { showBackupDialog = true }
                        )
                    }

                    composable(FolioRoutes.COMPOSE) {
                        ComposePostScreen(
                            existingItem = null,
                            onClose = { navController.popBackStack() },
                            onOpenBackup = { showBackupDialog = true },
                            onPublish = { newPost ->
                                viewModel.savePost(newPost) {
                                    showMessage(
                                        context.getString(
                                            R.string.post_published_toast,
                                            newPost.category.displayName
                                        )
                                    )
                                    navController.navigate(FolioRoutes.detail(newPost.id)) {
                                        popUpTo(FolioRoutes.COMPOSE) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = FolioRoutes.EDIT,
                        arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                    ) { entry ->
                        val itemId = entry.arguments?.getString("itemId").orEmpty()
                        val existing = state.allItems.find { it.id == itemId }
                            ?: viewModel.getItemById(itemId)
                        ComposePostScreen(
                            existingItem = existing,
                            onClose = { navController.popBackStack() },
                            onOpenBackup = { showBackupDialog = true },
                            onPublish = { updated ->
                                viewModel.savePost(updated) {
                                    showMessage(context.getString(R.string.post_updated_toast))
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable(
                        route = FolioRoutes.DETAIL,
                        arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                    ) { entry ->
                        val itemId = entry.arguments?.getString("itemId").orEmpty()
                        val item = state.allItems.find { it.id == itemId }
                            ?: viewModel.getItemById(itemId)
                        if (item != null) {
                            DetailScreen(
                                item = item,
                                relatedItems = viewModel.getRelatedItems(item),
                                isBookmarked = state.bookmarkedIds.contains(item.id),
                                bookmarkedIds = state.bookmarkedIds,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = ::handleBookmarkToggle,
                                onOpenRelated = { relatedId ->
                                    navController.navigate(FolioRoutes.detail(relatedId))
                                },
                                onCodeCopied = {
                                    showMessage(context.getString(R.string.code_copied_toast))
                                },
                                onEdit = { navController.navigate(FolioRoutes.edit(item.id)) },
                                onDelete = {
                                    viewModel.deletePost(item.id) {
                                        showMessage(context.getString(R.string.post_deleted_toast))
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: TopTab,
    selected: Boolean,
    savedCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab == TopTab.SAVED && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(
                        text = if (savedCount > 9) "9+" else savedCount.toString(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = null)
        }
    } else {
        Icon(imageVector = icon, contentDescription = null)
    }
}
