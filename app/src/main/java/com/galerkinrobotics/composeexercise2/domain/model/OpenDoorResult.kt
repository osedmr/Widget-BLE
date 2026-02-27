package com.galerkinrobotics.composeexercise2.domain.model

sealed class OpenDoorResult {
    data object Success : OpenDoorResult()
    data class Error(val message: String) : OpenDoorResult()
}