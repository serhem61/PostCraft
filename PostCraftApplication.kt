package com.postcraft.app

import android.app.Application
import com.postcraft.app.data.PostRepositoryProvider
import com.postcraft.app.util.PreferencesManager

class PostCraftApplication : Application() {

    private var repositoryProvider: PostRepositoryProvider? = null
    private var preferencesManager: PreferencesManager? = null

    override fun onCreate() {
        super.onCreate()
        repositoryProvider = PostRepositoryProvider(this)
        preferencesManager = PreferencesManager(this)
    }

    val repository: PostRepositoryProvider
        get() = repositoryProvider!!

    val preferences: PreferencesManager
        get() = preferencesManager!!

    companion object {
        @Suppress("UNUSED_PARAMETER")
        fun getInstance(context: Application): PostCraftApplication =
            context as PostCraftApplication
    }
}