package dev.samandar.uzpost.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.uzpost.calculator_feature.data.ParcelRepositoryImpl
import dev.samandar.uzpost.calculator_feature.domain.repository.ParcelRepository
import dev.samandar.uzpost.data.FinanceRepositoryImpl
import dev.samandar.uzpost.data.TrackingRepositoryImpl
import dev.samandar.uzpost.domain.FinanceRepository
import dev.samandar.uzpost.domain.TrackingRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindTrackingRepository(impl: TrackingRepositoryImpl): TrackingRepository

    @Binds @Singleton
    abstract fun bindParcelRepository(impl: ParcelRepositoryImpl): ParcelRepository

    @Binds @Singleton
    abstract fun bindFinanceRepository(impl: FinanceRepositoryImpl): FinanceRepository
}