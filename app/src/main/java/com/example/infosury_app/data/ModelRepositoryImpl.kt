package com.example.infosury_app.data

import android.content.Context
import com.example.infosury_app.domain.repository.ModelRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ModelRepository {

    override fun getAvailableModels(): List<String> {
        return context.assets.list("models")?.toList() ?: emptyList()
    }

    override fun isAssetModel(modelName: String): Boolean {
        return try {
            context.assets.list("models")?.contains(modelName) ?: false
        } catch (_: Exception) {
            false
        }
    }

    override fun getModelPath(modelName: String): String {
        return "models/$modelName"
    }
}
