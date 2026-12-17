package com.shopapp.di

import com.shopapp.data.repository.AuthRepositoryImpl
import com.shopapp.data.repository.CategoryRepositoryImpl
import com.shopapp.data.repository.OrderRepositoryImpl
import com.shopapp.data.repository.ProductRepositoryImpl
import com.shopapp.domain.repository.AuthRepository
import com.shopapp.domain.repository.CategoryRepository
import com.shopapp.domain.repository.OrderRepository
import com.shopapp.domain.repository.ProductRepository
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
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
}
