// di/RepositoryModule.kt
package com.rocha.shopapp.di

import com.rocha.shopapp.data.repository.AuthRepositoryImpl
import com.rocha.shopapp.data.repository.CategoryRepositoryImpl
import com.rocha.shopapp.domain.repository.AuthRepository
import com.rocha.shopapp.domain.repository.CategoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository
}