package com.example.infosury_app.data.di

import com.example.infosury_app.data.ModelRepositoryImpl
import com.example.infosury_app.domain.repository.ModelRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindModelRepository(
        impl: ModelRepositoryImpl
    ): ModelRepository
}
