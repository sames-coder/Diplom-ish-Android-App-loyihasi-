package dev.samandar.uzpostCourier.di


import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.uzpostCourier.data.CourierRepositoryImpl
import dev.samandar.uzpostCourier.domain.CourierRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCourierRepository(
        impl: CourierRepositoryImpl
    ): CourierRepository
}