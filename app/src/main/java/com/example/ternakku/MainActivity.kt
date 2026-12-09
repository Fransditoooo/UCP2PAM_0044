package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.navigation.TernakKuNavHost
import com.example.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakKuApplication).container

        setContent {
            TernakKUTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TernakKuNavHost(container = container)
                }
            }
        }
    }
}