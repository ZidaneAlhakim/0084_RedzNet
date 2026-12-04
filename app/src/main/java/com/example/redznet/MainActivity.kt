package com.example.redznet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.redznet.ui.navigation.RedzNetNavGraph
import com.example.redznet.ui.theme.RedzNetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RedzNetTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RedzNetNavGraph()
                }
            }
        }
    }
}
