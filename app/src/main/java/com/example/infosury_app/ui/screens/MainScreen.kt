package com.example.infosury_app.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.infosury_app.ui.components.ModelContainer
import com.example.infosury_app.ui.viewmodel.MainViewModel
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader

private fun displayName(modelName: String): String {
    val base = modelName.removeSuffix(".glb")
    return MODEL_LABELS[base] ?: base
        .split("_")
        .joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        }
}

private val MODEL_LABELS = mapOf(
    "pony_cartoon" to "Pony Cartoon",
    "che" to "Che",
    "gmc_motorhome" to "Gmc Motorhome"
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val activeModels by viewModel.activeModels.collectAsState()
    val availableModels by viewModel.availableModels.collectAsState()

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight

        activeModels.forEach { modelState ->
            key(modelState.id) {
                ModelContainer(
                    state = modelState,
                    engine = engine,
                    modelLoader = modelLoader,
                    onClose = { viewModel.removeModel(modelState.id) },
                    onToggleInteract = { viewModel.toggleInteractionMode(modelState.id) },
                    onDrag = { delta -> viewModel.updateContainerPosition(modelState.id, delta) },
                    onScale = { zoom -> viewModel.updateContainerScale(modelState.id, zoom) },
                    onRotate = { dx, dy -> viewModel.update3DRotation(modelState.id, dx, dy) },
                    onZoom = { zoom -> viewModel.update3DZoom(modelState.id, zoom) }
                )
            }
        }

        if (activeModels.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "\uD83D\uDC3B",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "No model selected",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Tap a model below to place it on the scene",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        if (isLandscape) {
            LandscapeControls(
                modifier = Modifier.align(Alignment.CenterEnd),
                availableModels = availableModels,
                onSelectModel = viewModel::spawnModel,
                activeCount = activeModels.size
            )
        } else {
            PortraitControls(
                modifier = Modifier.align(Alignment.BottomCenter),
                availableModels = availableModels,
                onSelectModel = viewModel::spawnModel,
                activeCount = activeModels.size
            )
        }
    }
}

@Composable
private fun PortraitControls(
    modifier: Modifier = Modifier,
    availableModels: List<String>,
    onSelectModel: (String) -> Unit,
    activeCount: Int
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Select Model",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (availableModels.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "\u26A0\uFE0F",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "No models found in assets/models/",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(availableModels, key = { it }) { modelName ->
                        SuggestionChip(
                            onClick = { onSelectModel(modelName) },
                            label = {
                                Text(
                                    text = displayName(modelName),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LandscapeControls(
    modifier: Modifier = Modifier,
    availableModels: List<String>,
    onSelectModel: (String) -> Unit,
    activeCount: Int
) {
    Surface(
        modifier = modifier
            .width(200.dp)
            .fillMaxHeight()
            .padding(8.dp),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "\uD83D\uDEE0\uFE0F",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Models",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (availableModels.isNotEmpty()) {
                Text(
                    text = " active",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (availableModels.isEmpty()) {
                Text(
                    text = "\u26A0\uFE0F No models found",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(availableModels, key = { it }) { modelName ->
                        SuggestionChip(
                            onClick = { onSelectModel(modelName) },
                            label = {
                                Text(
                                    text = displayName(modelName),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
