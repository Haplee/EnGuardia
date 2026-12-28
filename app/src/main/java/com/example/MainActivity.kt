package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.EnGuardiaContainer
import com.example.ui.EnGuardiaApp
import com.example.ui.EnGuardiaViewModel
import com.example.ui.theme.EnGuardiaTheme
import com.example.ui.theme.PetroleumBgDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkScrim = PetroleumBgDark.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkScrim),
            navigationBarStyle = SystemBarStyle.dark(darkScrim)
        )
        val container = EnGuardiaContainer.get(applicationContext)
        setContent {
            EnGuardiaTheme {
                val enGuardiaViewModel: EnGuardiaViewModel = viewModel(
                    factory = EnGuardiaViewModel.provideFactory(container)
                )
                EnGuardiaApp(viewModel = enGuardiaViewModel)
            }
        }
    }
}
