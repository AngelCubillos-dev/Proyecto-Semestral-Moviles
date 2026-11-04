package com.example.proyectomastermartini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectomastermartini.ui.navigation.AppNavigation
import com.example.proyectomastermartini.ui.theme.MasterMartiniTheme
import com.example.proyectomastermartini.viewmodel.AppViewModel

/** Única Activity: toda la interfaz se dibuja con Jetpack Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = viewModel()
            val largeText by appViewModel.largeText.collectAsState()
            MasterMartiniTheme(largeText = largeText) {
                AppNavigation(appViewModel = appViewModel)
            }
        }
    }
}
