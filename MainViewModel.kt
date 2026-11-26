package com.postcraft.app.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.postcraft.app.data.PostRepository
import com.postcraft.app.model.Post
import com.postcraft.app.model.Platform
import com.postcraft.app.model.TemplateStyle
import com.postcraft.app.util.ExportUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class MainViewModel(private val repository: PostRepository) : ViewModel() {

    // UI State
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts = _posts.distinctUntilChanged()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.distinctUntilChanged()

    private val _selectedTab = MutableStateFlow(Tab.CREATE)
    val selectedTab = _selectedTab.distinctUntilChanged()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.distinctUntilChanged()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.distinctUntilChanged()

    enum class Tab { CREATE, MY_POSTS, TEMPLATES, SETTINGS }

    // Current editing post
    private val _currentPost = MutableStateFlow<Post>(Post.createNew())
    val currentPost = _currentPost.distinctUntilChanged()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.allPosts.collect { posts ->
                    _posts.value = posts
                    _isLoading.value = false
                }.await()
            } catch (e: Exception) {
                _errorMessage.value = "خطأ في تحميل المنشورات: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun searchPosts(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            loadPosts()
        } else {
            viewModelScope.launch {
                _isLoading.value = true
                try {
                    repository.searchPosts(query).collect { posts ->
                        _posts.value = posts
                        _isLoading.value = false
                    }.await()
                } catch (e: Exception) {
                    _errorMessage.value = "خطأ في البحث: ${e.message}"
                    _isLoading.value = false
                }
            }
        }
    }

    fun selectTab(tab: Tab) {
        _selectedTab.value = tab
        if (tab == Tab.CREATE && _currentPost.value.id == 0) {
            // Start new post
            _currentPost.value = Post.createNew()
        }
    }

    fun selectPostForEdit(post: Post) {
        _currentPost.value = post
        _selectedTab.value = Tab.CREATE
    }

    fun createNewPost() {
        _currentPost.value = Post.createNew()
        _selectedTab.value = Tab.CREATE
    }

    fun updateCurrentPost(
        title: String? = null,
        content: String? = null,
        markdownContent: String? = null,
        style: TemplateStyle? = null,
        platform: Platform? = null,
        customCharLimit: Int? = null,
        isDraft: Boolean? = null,
        tags: String? = null
    ) {
        val current = _currentPost.value
        _currentPost.value = current.copyWith(
            title = title,
            content = content,
            markdownContent = markdownContent,
            style = style,
            platform = platform,
            customCharLimit = customCharLimit,
            isDraft = isDraft,
            tags = tags
        )
    }

    fun applyTemplateStyle(style: TemplateStyle) {
        val current = _currentPost.value
        _currentPost.value = current.copyWith(style = style)
    }

    fun saveCurrentPost(): Post {
        val post = _currentPost.value
        if (post.id == 0) {
            viewModelScope.launch {
                val id = repository.insert(post)
                _currentPost.value = post.copyWith()
                loadPosts()
            }
        } else {
            viewModelScope.launch {
                repository.update(post)
                loadPosts()
            }
        }
        return _currentPost.value
    }

    fun deletePost(post: Post) {
        viewModelScope.launch {
            repository.delete(post)
            loadPosts()
            if (_currentPost.value.id == post.id) {
                _currentPost.value = Post.createNew()
            }
        }
    }

    fun duplicatePost(post: Post) {
        viewModelScope.launch {
            repository.duplicatePost(post)
            loadPosts()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearCurrentPost() {
        _currentPost.value = Post.createNew()
    }

    // Export functions
    fun exportAsImage(context: Context, quality: String = "high") {
        val post = _currentPost.value
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val uri = ExportUtils.exportAsImage(context, post, quality)
                if (uri != null) {
                    _errorMessage.value = "تم تصدير الصورة بنجاح"
                    // Update post with exported image path
                    _currentPost.value = post.copyWith(exportedImagePath = uri.toString())
                    repository.update(_currentPost.value)
                } else {
                    _errorMessage.value = "فشل في تصدير الصورة"
                }
            } catch (e: Exception) {
                _errorMessage.value = "خطأ في التصدير: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exportAsText(context: Context, format: String = "txt") {
        val post = _currentPost.value
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val uri = ExportUtils.exportAsText(context, post, format)
                if (uri != null) {
                    _errorMessage.value = "تم تصدير النص بنجاح"
                } else {
                    _errorMessage.value = "فشل في تصدير النص"
                }
            } catch (e: Exception) {
                _errorMessage.value = "خطأ في التصدير: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun copyToClipboard(context: Context) {
        val post = _currentPost.value
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("PostCraft", post.content)
        clipboard.setPrimaryClip(clip)
        _errorMessage.value = "تم النسخ إلى الحافظة"
    }
}