package com.rocha.shopapp_mp.di

import com.rocha.shopapp_mp.data.repository.AuthRepositoryImpl
import com.rocha.shopapp_mp.data.repository.CategoryRepositoryImpl
import com.rocha.shopapp_mp.domain.repository.AuthRepository
import com.rocha.shopapp_mp.domain.repository.CategoryRepository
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