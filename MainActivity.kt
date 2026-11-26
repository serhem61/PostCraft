package com.postcraft.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.BottomNavigation
import androidx.compose.material3.BottomNavigationItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.Edit
import androidx.compose.material3.icons.filled.FormatListBulleted
import androidx.compose.material3.icons.filled.NoteAdd
import androidx.compose.material3.icons.filled.Palette
import androidx.compose.material3.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.postcraft.app.data.PostRepository
import com.postcraft.app.model.Post
import com.postcraft.app.model.TemplateStyle
import com.postcraft.app.ui.components.EmptyState
import com.postcraft.app.ui.screens.EditorScreen
import com.postcraft.app.ui.screens.MainViewModel
import com.postcraft.app.ui.screens.PostsListScreen
import com.postcraft.app.ui.screens.SettingsScreen
import com.postcraft.app.ui.screens.TemplatePickerScreen
import com.postcraft.app.ui.theme.PostCraftTheme
import com.postcraft.app.util.PreferencesManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModel(
        factory = MainViewModel.Factory(
            repository = (application as PostCraftApplication).repository.repository
        )
    )
    private val preferences: PreferencesManager by lazy { (application as PostCraftApplication).preferences }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PostCraftTheme {
                MainScreen(
                    viewModel = viewModel,
                    preferences = preferences
                )
            }
        }
    }

    companion object {
        class Factory(private val repository: PostRepository) : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository) as T
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    preferences: PreferencesManager
) {
    val navState = remember { mutableStateOf(MainViewModel.Tab.CREATE) }
    val showTemplatePicker = remember { mutableStateOf(false) }
    val showSettings = remember { mutableStateOf(false) }
    val showPostMenu = remember { mutableStateOf<Post?>(null) }
    val context = LocalContext.current

    // Observe view model state
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentPost by viewModel.currentPost.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    // Sync tab selection
    androidx.compose.runtime.LaunchedEffect(selectedTab) {
        navState.value = selectedTab
    }

    // Handle post menu actions
    androidx.compose.runtime.LaunchedEffect(showPostMenu.value) {
        showPostMenu.value?.let { post ->
            // Show bottom sheet with options
            // For now, just handle duplicate and delete
            // In a real app, you'd show a ModalBottomSheet
        }
    }

    val onPostClick = { post: Post ->
        viewModel.selectPostForEdit(post)
        navState.value = MainViewModel.Tab.CREATE
    }

    val onPostLongClick = { post: Post ->
        showPostMenu.value = post
    }

    val onPostMenuClick = { post: Post ->
        showPostMenu.value = post
    }

    // Bottom navigation tabs
    val tabs = listOf(
        MainViewModel.Tab.CREATE to "إنشاء" to Icons.Default.Edit,
        MainViewModel.Tab.MY_POSTS to "منشوراتي" to Icons.Default.NoteAdd,
        MainViewModel.Tab.TEMPLATES to "قوالب" to Icons.Default.Palette,
        MainViewModel.Tab.SETTINGS to "إعدادات" to Icons.Default.Settings
    )

    androidx.compose.material3.Scaffold(
        bottomBar = {
            BottomNavigation(
                backgroundColor = PostCraftTheme.colorScheme.surfaceContainer
            ) {
                tabs.forEach { (tab, label, icon) ->
                    BottomNavigationItem(
                        icon = { Icon(icon, contentDescription = null, tint = if (navState.value == tab) PostCraftTheme.colorScheme.primary else PostCraftTheme.colorScheme.onSurfaceVariant) },
                        label = { Text(label, style = androidx.compose.material3.Typography.labelSmall) },
                        selected = navState.value == tab,
                        onClick = {
                            navState.value = tab
                            viewModel.selectTab(tab)
                        },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PostCraftTheme.colorScheme.background)
        ) {
            when (navState.value) {
                MainViewModel.Tab.CREATE -> {
                    if (showTemplatePicker.value) {
                        TemplatePickerScreen(
                            currentStyle = currentPost.style,
                            onStyleSelect = { style ->
                                viewModel.applyTemplateStyle(style)
                                showTemplatePicker.value = false
                            },
                            onClose = { showTemplatePicker.value = false }
                        )
                    } else {
                        EditorScreen(
                            post = currentPost,
                            onPostChange = viewModel::updateCurrentPost,
                            onSave = { viewModel.saveCurrentPost() },
                            onExportImage = { viewModel.exportAsImage(context, preferences.exportQuality) },
                            onExportText = { viewModel.exportAsText(context, preferences.exportFormat) },
                            onCopyToClipboard = { viewModel.copyToClipboard(context) },
                            showCharCount = preferences.showCharCount,
                            showWordCount = preferences.showWordCount,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                MainViewModel.Tab.MY_POSTS -> {
                    PostsListScreen(
                        posts = posts,
                        searchQuery = searchQuery,
                        onSearchChange = viewModel::searchPosts,
                        onPostClick = onPostClick,
                        onPostLongClick = onPostLongClick,
                        onNewPostClick = { viewModel.createNewPost(); navState.value = MainViewModel.Tab.CREATE },
                        onPostMenuClick = onPostMenuClick,
                        isLoading = isLoading
                    )
                }
                MainViewModel.Tab.TEMPLATES -> {
                    TemplatePickerScreen(
                        currentStyle = currentPost.style,
                        onStyleSelect = { style ->
                            viewModel.applyTemplateStyle(style)
                            navState.value = MainViewModel.Tab.CREATE
                        },
                        onClose = { navState.value = MainViewModel.Tab.CREATE }
                    )
                }
                MainViewModel.Tab.SETTINGS -> {
                    SettingsScreen(
                        preferences = preferences,
                        onClose = { navState.value = MainViewModel.Tab.CREATE }
                    )
                }
            }

            // Error snackbar
            errorMessage?.let { error ->
                androidx.compose.material3.SnackbarHost(
                    hostState = remember { androidx.compose.material3.SnackbarHostState() }
                ) {
                    androidx.compose.material3.Snackbar(
                        modifier = Modifier.fillMaxWidth(),
                        action = { Text("تجاهل", color = PostCraftTheme.colorScheme.onSurfaceVariant) },
                        dismissalAction = { viewModel.clearError() }
                    ) {
                        Text(error, style = androidx.compose.material3.Typography.bodyMedium)
                    }
                }
            }
        }
    }
}