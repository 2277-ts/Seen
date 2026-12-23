package com.seen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.seen.app.data.api.RetrofitClient
import com.seen.app.navigation.SeenNavHost
import com.seen.app.ui.theme.SeenTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as SeenApp
        val tokenManager = app.tokenManager

        setContent {
            SeenTheme {
                SeenNavHost(
                    startDestination = if (tokenManager.isLoggedIn()) "home" else "login",
                    onLogout = {
                        tokenManager.clear()
                        RetrofitClient.rebuild()
                    }
                )
            }
        }
    }
}
