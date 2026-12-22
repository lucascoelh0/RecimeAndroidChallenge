package com.lcoelho.recime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lcoelho.recime.ui.navigation.RecimeNavHost
import com.lcoelho.recime.ui.theme.RecimeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecimeTheme {
                RecimeNavHost()
            }
        }
    }
}
