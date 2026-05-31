package com.example.infosury_app.domain.model

import androidx.compose.ui.geometry.Offset

data class ModelContainerState(
    val id: String,
    val modelName: String,
    val modelPath: String,
    val isFromAssets: Boolean = true,
    val isInteractionMode: Boolean = false,
    val position: Offset = Offset.Zero,
    val size: Float = 250f,
    val scale: Float = 1f,
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
    val zoom: Float = 1f
)
