package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.SuperAppScaffold
import com.example.ui.theme.YourBrandTheme
import com.example.viewmodel.SuperAppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YourBrandTheme {
                val vm: SuperAppViewModel = viewModel()
                SuperAppScaffold(viewModel = vm)
            }
        }
    }
}
