package com.galerkinrobotics.composeexercise2.data.ble

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.galerkinrobotics.composeexercise2.core.config.BleConfig
import com.galerkinrobotics.composeexercise2.domain.model.OpenDoorResult
import com.galerkinrobotics.composeexercise2.domain.repository.OpenDoorRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.resume

class BleGattRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : OpenDoorRepository {

    companion object {
        private const val GATT_TIMEOUT_MS = 20_000L
    }

    override suspend fun openDoor(): OpenDoorResult = withContext(Dispatchers.Main.immediate) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return@withContext OpenDoorResult.Error("Bluetooth izni gerekli")
            }
        }
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return@withContext OpenDoorResult.Error("Bluetooth yok")
        val device = try {
            adapter.getRemoteDevice(BleConfig.DEVICE_MAC)
        } catch (e: IllegalArgumentException) {
            return@withContext OpenDoorResult.Error("Geçersiz MAC: ${BleConfig.DEVICE_MAC}")
        } catch (e: SecurityException) {
            return@withContext OpenDoorResult.Error("Bluetooth izni reddedildi")
        }

        withTimeoutOrNull(GATT_TIMEOUT_MS) {
            suspendConnectAndWrite(device)
        } ?: OpenDoorResult.Error("Zaman aşımı")
    }

    @SuppressLint("MissingPermission")
    private suspend fun suspendConnectAndWrite(device: BluetoothDevice): OpenDoorResult =
        suspendCancellableCoroutine<OpenDoorResult> { cont ->
            var gatt: BluetoothGatt? = null
            var resumed = false
            fun safeResume(result: OpenDoorResult) {
                if (!resumed && cont.context.isActive) {
                    resumed = true
                    cont.resume(result)
                }
            }
            cont.invokeOnCancellation { gatt?.close() }

            val callback = object : BluetoothGattCallback() {
                @SuppressLint("MissingPermission")
                override fun onConnectionStateChange(g: BluetoothGatt?, status: Int, newState: Int) {
                    if (newState != BluetoothProfile.STATE_CONNECTED) {
                        if (status != 0) g?.close()
                        safeResume(OpenDoorResult.Error("Bağlantı: $status"))
                        return
                    }
                    g?.discoverServices()
                }

                @SuppressLint("MissingPermission")
                override fun onServicesDiscovered(g: BluetoothGatt?, status: Int) {
                    if (status != BluetoothGatt.GATT_SUCCESS || g == null) {
                        g?.close()
                        safeResume(OpenDoorResult.Error("Servis keşfi: $status"))
                        return
                    }
                    gatt = g
                    val service = g.getService(BleConfig.SERVICE_UUID)
                        ?: run {
                            g.close()
                            safeResume(OpenDoorResult.Error("Servis bulunamadı"))
                            return
                        }
                    val characteristic = service.getCharacteristic(BleConfig.WRITE_CHARACTERISTIC_UUID)
                        ?: run {
                            g.close()
                            safeResume(OpenDoorResult.Error("Characteristic bulunamadı"))
                            return
                        }
                    characteristic.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                    characteristic.value = BleConfig.OPEN_COMMAND.toByteArray(Charsets.UTF_8)
                    val written = g.writeCharacteristic(characteristic)
                    if (!written) {
                        g.close()
                        safeResume(OpenDoorResult.Error("Yazma başarısız"))
                        return
                    }
                    // Sonuç sadece onCharacteristicWrite'ta döndürülecek (çift resume önlenir)
                }

                @SuppressLint("MissingPermission")
                override fun onCharacteristicWrite(g: BluetoothGatt?, c: BluetoothGattCharacteristic?, status: Int) {
                    g?.close()
                    safeResume(
                        if (status == BluetoothGatt.GATT_SUCCESS) OpenDoorResult.Success
                        else OpenDoorResult.Error("Yazma cevabı: $status")
                    )
                }
            }

            gatt = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
                } else {
                    @Suppress("DEPRECATION")
                    device.connectGatt(context, false, callback)
                }
            } catch (e: SecurityException) {
                safeResume(OpenDoorResult.Error("Bluetooth izni reddedildi"))
                null
            }
            if (gatt == null) safeResume(OpenDoorResult.Error("connectGatt null"))
        }
}