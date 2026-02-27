package com.galerkinrobotics.composeexercise2.di

import android.content.Context
import com.galerkinrobotics.composeexercise2.data.ble.BleGattRepository
import com.galerkinrobotics.composeexercise2.domain.repository.OpenDoorRepository
import com.galerkinrobotics.composeexercise2.domain.usecase.OpenDoorUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOpenDoorRepository(
        @ApplicationContext context: Context
    ): OpenDoorRepository = BleGattRepository(context)

    @Provides
    @Singleton
    fun provideOpenDoorUseCase(repository: OpenDoorRepository): OpenDoorUseCase =
        OpenDoorUseCase(repository)
}