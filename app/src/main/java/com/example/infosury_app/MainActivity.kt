package com.example.infosury_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.infosury_app.ui.screens.MainScreen
import com.example.infosury_app.ui.theme.Infosury_AppTheme
import com.example.infosury_app.ui.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Infosury_AppTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}