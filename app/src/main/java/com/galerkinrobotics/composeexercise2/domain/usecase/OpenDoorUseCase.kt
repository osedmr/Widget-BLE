package com.galerkinrobotics.composeexercise2.domain.usecase

import com.galerkinrobotics.composeexercise2.domain.model.OpenDoorResult
import com.galerkinrobotics.composeexercise2.domain.repository.OpenDoorRepository

class OpenDoorUseCase(
    private val repository: OpenDoorRepository
) {
    suspend operator fun invoke(): OpenDoorResult = repository.openDoor()
}