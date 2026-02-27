package com.galerkinrobotics.composeexercise2.core.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object BluetoothHelper {

    fun hasBluetoothConnectPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED

    fun isBluetoothEnabled(context: Context): Boolean =
        BluetoothAdapter.getDefaultAdapter()?.isEnabled == true
}