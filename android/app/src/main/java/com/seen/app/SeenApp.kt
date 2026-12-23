package com.seen.app

import android.app.Application
import com.seen.app.data.api.RetrofitClient
import com.seen.app.util.TokenManager

class SeenApp : Application() {

    lateinit var tokenManager: TokenManager
        private set

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        RetrofitClient.init(tokenManager)
    }
}
