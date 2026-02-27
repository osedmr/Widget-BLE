package com.galerkinrobotics.composeexercise2.core.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.galerkinrobotics.composeexercise2.core.bluetooth.BluetoothHelper
import com.galerkinrobotics.composeexercise2.core.notification.NotificationHelper
import com.galerkinrobotics.composeexercise2.domain.model.OpenDoorResult
import com.galerkinrobotics.composeexercise2.domain.usecase.OpenDoorUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BleOperationService : Service() {

    @Inject
    lateinit var openDoorUseCase: OpenDoorUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!BluetoothHelper.hasBluetoothConnectPermission(this)) {
            NotificationHelper.showResultNotification(this, false, "Bluetooth izni gerekli")
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }
        if (!BluetoothHelper.isBluetoothEnabled(this)) {
            NotificationHelper.showResultNotification(this, false, "Bluetooth kapalı")
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        val notification = NotificationHelper.createForegroundNotification(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.FOREGROUND_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            )
        } else {
            startForeground(NotificationHelper.FOREGROUND_NOTIFICATION_ID, notification)
        }

        serviceScope.launch {
            val result = openDoorUseCase.invoke()
            val (success, message) = when (result) {
                is OpenDoorResult.Success -> true to "Kapı açıldı."
                is OpenDoorResult.Error -> false to result.message
            }
            NotificationHelper.showResultNotification(this@BleOperationService, success, message)
            stopForegroundAndSelf()
        }

        return START_NOT_STICKY
    }

    private fun stopForegroundAndSelf() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
}