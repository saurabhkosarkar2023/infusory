package com.example.infosury_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.infosury_app.domain.model.ModelContainerState
import io.github.sceneview.Scene
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.rememberNode
import com.google.android.filament.Engine
import java.io.File
import kotlin.math.roundToInt

private const val ROTATION_SPEED = 0.4f

@Composable
fun ModelContainer(
    state: ModelContainerState,
    engine: Engine,
    modelLoader: ModelLoader,
    onClose: () -> Unit,
    onToggleInteract: () -> Unit,
    onDrag: (Offset) -> Unit,
    onScale: (Float) -> Unit,
    onRotate: (Float, Float) -> Unit,
    onZoom: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val modelInstance = remember(state.modelPath) {
        if (state.isFromAssets) {
            modelLoader.createModelInstance(state.modelPath)
        } else {
            modelLoader.createModelInstance(File(state.modelPath))
        }
    }

    val modelNode = rememberNode {
        ModelNode(
            modelInstance = modelInstance,
            autoAnimate = false,
            scaleToUnits = 1.0f
        )
    }

    val isInteraction = state.isInteractionMode

    LaunchedEffect(state.rotationX, state.rotationY) {
        modelNode.rotation = Rotation(x = state.rotationX, y = state.rotationY, z = 0f)
    }

    LaunchedEffect(state.zoom) {
        modelNode.scale = Scale(state.zoom)
    }

    val childNodes = remember(modelNode) { listOf(modelNode) }

    DisposableEffect(state.modelPath) {
        onDispose { modelNode.destroy() }
    }

    Box(
        modifier = modifier
            .offset {
                IntOffset(state.position.x.roundToInt(), state.position.y.roundToInt())
            }
            .size((state.size * state.scale).dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.DarkGray.copy(alpha = 0.4f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isInteraction, state.id) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val panDelta = event.calculatePan()
                            val zoomDelta = event.calculateZoom()
                            event.changes.forEach { it.consume() }

                            if (isInteraction) {
                                if (panDelta != Offset.Zero) {
                                    onRotate(
                                        panDelta.x * ROTATION_SPEED,
                                        panDelta.y * ROTATION_SPEED
                                    )
                                }
                                if (zoomDelta != 1f) {
                                    onZoom(zoomDelta)
                                }
                            } else {
                                if (panDelta != Offset.Zero) {
                                    onDrag(panDelta)
                                }
                                if (zoomDelta != 1f) {
                                    onScale(zoomDelta)
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
        ) {
            Scene(
                modifier = Modifier.fillMaxSize(),
                engine = engine,
                modelLoader = modelLoader,
                childNodes = childNodes,
                cameraManipulator = null
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilledTonalButton(
                onClick = onToggleInteract,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isInteraction)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = if (isInteraction) "Model" else "Interact",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            FilledTonalButton(
                onClick = onClose,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
