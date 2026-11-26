package com.postcraft.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.postcraft.app.model.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: Post): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<Post>): List<Long>

    @Update
    suspend fun update(post: Post): Int

    @Delete
    suspend fun delete(post: Post): Int

    @Query("DELETE FROM posts WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM posts ORDER BY updatedAt DESC")
    fun getAllPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE id = :id")
    suspend fun getPostById(id: Long): Post?

    @Query("SELECT * FROM posts WHERE isDraft = 1 ORDER BY updatedAt DESC")
    fun getDrafts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE isDraft = 0 ORDER BY updatedAt DESC")
    fun getPublished(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE content LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchPosts(query: String): Flow<List<Post>>

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM posts WHERE isDraft = 1")
    suspend fun getDraftCount(): Int
}