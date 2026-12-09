package dev.samandar.uzpost.smart_safe_drop_feature.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.uzpost.smart_safe_drop_feature.data.repository.OrderRepositoryImpl
import dev.samandar.uzpost.smart_safe_drop_feature.domain.repository.OrderRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        orderRepositoryImpl: OrderRepositoryImpl
    ): OrderRepository
}