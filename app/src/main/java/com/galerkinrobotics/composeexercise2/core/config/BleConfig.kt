package com.galerkinrobotics.composeexercise2.core.config

import java.util.UUID

object BleConfig {
    const val DEVICE_MAC = "20:E7:C8:59:68:36"

    val SERVICE_UUID: UUID = UUID.fromString("257a8466-b9f8-54ff-80c2-37d425d4c082")
    val WRITE_CHARACTERISTIC_UUID: UUID = UUID.fromString("f3769d7d-107f-4a79-9217-ed3b99bde081")

    val OPEN_COMMAND: String = "${WRITE_CHARACTERISTIC_UUID}|OPEN"
}