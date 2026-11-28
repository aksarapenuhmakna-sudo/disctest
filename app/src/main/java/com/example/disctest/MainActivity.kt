package com.example.disctest

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.disctest.ui.DiscTheme
import com.example.disctest.ui.HomeScreen
import com.example.disctest.ui.Palette
import com.example.disctest.ui.ProfileScreen
import com.example.disctest.ui.ResultScreen
import com.example.disctest.ui.TestScreen

class MainActivity : ComponentActivity() {

    private val vm: DiscViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            DiscTheme {
                AppRoot(vm)
            }
        }
    }
}

@Composable
private fun AppRoot(vm: DiscViewModel) {
    Box(Modifier.fillMaxSize().background(Palette.Background)) {
        when (vm.screen) {
            Screen.HOME -> HomeScreen(vm)
            Screen.PROFILE -> ProfileScreen(vm)
            Screen.TEST -> TestScreen(vm)
            Screen.RESULT -> ResultScreen(vm)
        }
    }
}
