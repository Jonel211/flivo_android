package com.flivo.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.flivo.core.designsystem.theme.FlivoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as FlivoApplication).container
        setContent {
            FlivoTheme {
                FlivoAppRoot(container = container)
            }
        }
    }
}
