package com.postcraft.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Add
import androidx.compose.material3.icons.filled.ContentCopy
import androidx.compose.material3.icons.filled.Delete
import androidx.compose.material3.icons.filled.Edit
import androidx.compose.material3.icons.filled.Image
import androidx.compose.material3.icons.filled.MoreVert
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.postcraft.app.R
import com.postcraft.app.model.Post
import com.postcraft.app.ui.components.CharCountIndicator
import com.postcraft.app.ui.components.EmptyState
import com.postcraft.app.ui.components.PostCard
import com.postcraft.app.ui.components.PostCraftAppBar
import com.postcraft.app.ui.components.SearchBar
import com.postcraft.app.ui.theme.PostCraftTheme

@Composable
fun PostsListScreen(
    posts: List<Post>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onPostClick: (Post) -> Unit,
    onPostLongClick: (Post) -> Unit,
    onNewPostClick: () -> Unit,
    onPostMenuClick: (Post) -> Unit,
    isLoading: Boolean = false,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val colors = PostCraftTheme.colorScheme
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxSize().background(colors.background),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // App Bar with search
        PostCraftAppBar(
            title = "منشوراتي",
            actions = {
                IconButton(onClick = onNewPostClick) {
                    Icon(Icons.Default.Add, contentDescription = "منشور جديد", tint = colors.onSurface)
                }
            }
        )

        // Search bar
        SearchBar(
            query = searchQuery,
            onQueryChange = onSearchChange,
            onClear = { onSearchChange("") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Divider(color = colors.outlineVariant, thickness = 0.5.dp)

        // Posts list
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator(color = colors.primary)
            }
        } else if (posts.isEmpty()) {
            EmptyState(
                icon = Icons.Default.NoteAdd,
                title = stringResource(R.string.no_posts_yet),
                subtitle = stringResource(R.string.create_first_post),
                actionText = "إنشاء منشور",
                onAction = onNewPostClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(posts) { post ->
                    PostCard(
                        post = post,
                        onClick = { onPostClick(post) },
                        onLongClick = { onPostLongClick(post) },
                        onMenuClick = { onPostMenuClick(post) }
                    )
                }
            }
        }
    }
}