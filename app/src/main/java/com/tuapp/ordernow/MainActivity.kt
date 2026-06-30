package com.tuapp.ordernow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.tuapp.ordernow.ui.navigation.OrderNowNavGraph
import com.tuapp.ordernow.ui.theme.OrderNowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as OrderNowApp
        setContent {
            OrderNowTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    OrderNowNavGraph(navController = navController, container = app.container)
                }
            }
        }
    }
}