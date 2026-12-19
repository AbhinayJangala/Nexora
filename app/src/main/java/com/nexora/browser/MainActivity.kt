package com.nexora.browser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.nexora.browser.navigation.NavGraph
import com.nexora.browser.ui.theme.NEXORATheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NEXORATheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
