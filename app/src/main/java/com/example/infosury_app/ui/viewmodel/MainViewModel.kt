package com.example.infosury_app.ui.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import com.example.infosury_app.domain.repository.ModelRepository
import com.example.infosury_app.domain.model.ModelContainerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: ModelRepository
) : ViewModel() {

    private val _activeModels = MutableStateFlow<List<ModelContainerState>>(emptyList())
    val activeModels: StateFlow<List<ModelContainerState>> = _activeModels.asStateFlow()

    private val _availableModels = MutableStateFlow<List<String>>(emptyList())
    val availableModels: StateFlow<List<String>> = _availableModels.asStateFlow()

    init {
        _availableModels.value = repository.getAvailableModels()
    }

    fun spawnModel(modelName: String) {
        val count = _activeModels.value.size
        val col = count % 3
        val row = count / 3
        val x = 50f + col * 320f
        val y = 50f + row * 360f
        val newState = ModelContainerState(
            id = UUID.randomUUID().toString(),
            modelName = modelName,
            modelPath = repository.getModelPath(modelName),
            isFromAssets = repository.isAssetModel(modelName),
            position = Offset(x, y)
        )
        _activeModels.update { it + newState }
    }

    fun removeModel(id: String) {
        _activeModels.update { it.filter { model -> model.id != id } }
    }

    fun toggleInteractionMode(id: String) {
        _activeModels.update { list ->
            list.map { model ->
                if (model.id == id) {
                    model.copy(isInteractionMode = !model.isInteractionMode)
                } else {
                    model
                }
            }
        }
    }

    fun updateContainerPosition(id: String, delta: Offset) {
        _activeModels.update { list ->
            list.map { model ->
                if (model.id == id && !model.isInteractionMode) {
                    model.copy(position = model.position + delta)
                } else {
                    model
                }
            }
        }
    }

    fun updateContainerScale(id: String, scaleFactor: Float) {
        _activeModels.update { list ->
            list.map { model ->
                if (model.id == id && !model.isInteractionMode) {
                    val newScale = (model.scale * scaleFactor).coerceIn(0.3f, 3.0f)
                    model.copy(scale = newScale)
                } else {
                    model
                }
            }
        }
    }

    fun update3DRotation(id: String, dx: Float, dy: Float) {
        _activeModels.update { list ->
            list.map { model ->
                if (model.id == id && model.isInteractionMode) {
                    model.copy(
                        rotationY = model.rotationY + dx,
                        rotationX = model.rotationX + dy
                    )
                } else {
                    model
                }
            }
        }
    }

    fun update3DZoom(id: String, zoomFactor: Float) {
        _activeModels.update { list ->
            list.map { model ->
                if (model.id == id && model.isInteractionMode) {
                    val newZoom = (model.zoom * zoomFactor).coerceIn(0.1f, 5.0f)
                    model.copy(zoom = newZoom)
                } else {
                    model
                }
            }
        }
    }
}
