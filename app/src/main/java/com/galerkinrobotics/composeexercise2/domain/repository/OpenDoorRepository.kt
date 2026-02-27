package com.galerkinrobotics.composeexercise2.domain.repository

import com.galerkinrobotics.composeexercise2.domain.model.OpenDoorResult

interface OpenDoorRepository {
    suspend fun openDoor(): OpenDoorResult
}