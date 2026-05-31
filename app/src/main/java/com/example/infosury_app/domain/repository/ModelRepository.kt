package com.example.infosury_app.domain.repository

interface ModelRepository {
    fun getAvailableModels(): List<String>
    fun isAssetModel(modelName: String): Boolean
    fun getModelPath(modelName: String): String
}
