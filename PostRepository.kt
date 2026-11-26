package com.postcraft.app.data

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.postcraft.app.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PostRepository(private val dao: PostDao) {

    val allPosts: Flow<List<Post>> = dao.getAllPosts()
    val drafts: Flow<List<Post>> = dao.getDrafts()
    val published: Flow<List<Post>> = dao.getPublished()

    suspend fun insert(post: Post): Long = dao.insert(post)

    suspend fun insertAll(posts: List<Post>) = dao.insertAll(posts)

    suspend fun update(post: Post) = dao.update(post)

    suspend fun delete(post: Post) = dao.delete(post)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun getPostById(id: Long): Post? = dao.getPostById(id)

    fun searchPosts(query: String): Flow<List<Post>> = dao.searchPosts(query)

    suspend fun getTotalCount(): Int = dao.getTotalCount()

    suspend fun getDraftCount(): Int = dao.getDraftCount()

    // Helper to create a new post with defaults
    suspend fun createNewPost(): Post = Post.createNew().also { insert(it) }

    // Duplicate a post
    suspend fun duplicatePost(post: Post): Long {
        val newPost = post.copyWith(
            title = "${post.title} (نسخة)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            exportedImagePath = null,
            isDraft = true
        )
        return insert(newPost)
    }
}

class PostRepositoryProvider(private val application: Application) {
    private val database = PostDatabase.getDatabase(application)
    val repository = PostRepository(database.postDao())
}