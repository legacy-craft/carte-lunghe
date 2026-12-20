package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.CarteLungheViewModel
import com.example.ui.CarteLungheScreen
import com.example.ui.theme.CarteLungheTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        setContent {
            CarteLungheTheme {
                val vm: CarteLungheViewModel = viewModel()
                CarteLungheScreen(
                    viewModel = vm,
                    onExitApp = { finishAffinity() }
                )
            }
        }
    }
}
