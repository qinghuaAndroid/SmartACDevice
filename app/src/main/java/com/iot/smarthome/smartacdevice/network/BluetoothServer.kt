package com.iot.smarthome.smartacdevice.network

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.util.Log
import com.iot.smarthome.smartacdevice.model.AcCommand
import com.iot.smarthome.smartacdevice.model.AcStatus
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

class BluetoothServer(
    private val onLog: (String) -> Unit,
    private val onConnectionChanged: (Boolean, String?) -> Unit,
    private val onCommandReceived: (AcCommand) -> Unit
) {
    private val TAG = "BluetoothServer"
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var serverSocket: BluetoothServerSocket? = null
    private var clientSocket: BluetoothSocket? = null
    private var writer: BufferedWriter? = null
    private var reader: BufferedReader? = null
    private val isRunning = AtomicBoolean(false)
    private val isConnected = AtomicBoolean(false)

    companion object {
        // Must match the controller's standard Serial Port Profile UUID.
        val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        const val SERVICE_NAME = "SmartACDevice"
    }

    @SuppressLint("MissingPermission")
    fun start() {
        if (isRunning.get()) return
        if (bluetoothAdapter == null) {
            onLog("该设备不支持蓝牙")
            return
        }
        if (!bluetoothAdapter.isEnabled) {
            onLog("蓝牙未开启，请先开启蓝牙")
            return
        }

        isRunning.set(true)
        kotlin.concurrent.thread(start = true, name = "BluetoothServerThread") {
            try {
                serverSocket = bluetoothAdapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, MY_UUID)
                onLog("蓝牙 RFCOMM 服务端已启动")

                while (isRunning.get()) {
                    try {
                        onLog("等待蓝牙控制端连接...")
                        val sock = serverSocket?.accept() ?: break
                        val deviceName = sock.remoteDevice?.name ?: "未知设备"
                        val deviceAddress = sock.remoteDevice?.address ?: ""
                        onLog("蓝牙控制端已连接: $deviceName ($deviceAddress)")

                        closeClient()

                        clientSocket = sock
                        writer = BufferedWriter(OutputStreamWriter(sock.outputStream, Charsets.UTF_8))
                        reader = BufferedReader(InputStreamReader(sock.inputStream, Charsets.UTF_8))
                        isConnected.set(true)
                        onConnectionChanged(true, deviceName)

                        handleClient()
                    } catch (e: Exception) {
                        if (!isRunning.get()) break
                        Log.e(TAG, "BT accept error", e)
                        onLog("蓝牙连接异常: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                onLog("蓝牙服务端启动失败: ${e.message}")
                Log.e(TAG, "BluetoothServer start error", e)
            } finally {
                stop()
            }
        }
    }

    private fun handleClient() {
        try {
            while (isConnected.get()) {
                val line = reader?.readLine() ?: break
                onLog("收到蓝牙控制指令: $line")
                val command = AcCommand.fromJson(line)
                if (command != null) {
                    onCommandReceived(command)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "BT client read error", e)
            onLog("蓝牙控制端断开连接: ${e.message}")
        } finally {
            closeClient()
        }
    }

    fun sendStatus(status: AcStatus) {
        if (!isConnected.get()) return
        kotlin.concurrent.thread(start = true, name = "BluetoothSendThread") {
            try {
                val jsonStr = status.toJsonString() + "\n"
                writer?.write(jsonStr)
                writer?.flush()
                onLog("已通过蓝牙下发状态: $jsonStr")
            } catch (e: Exception) {
                Log.e(TAG, "BT send error", e)
                onLog("蓝牙状态发送失败: ${e.message}")
                closeClient()
            }
        }
    }

    private fun closeClient() {
        isConnected.set(false)
        try {
            writer?.close()
            reader?.close()
            clientSocket?.close()
        } catch (e: Exception) {
            // ignore
        }
        writer = null
        reader = null
        clientSocket = null
        onConnectionChanged(false, null)
        onLog("蓝牙客户端连接已关闭")
    }

    fun stop() {
        isRunning.set(false)
        closeClient()
        try {
            serverSocket?.close()
        } catch (e: Exception) {
            // ignore
        }
        serverSocket = null
        onLog("蓝牙服务端已停止")
    }

    fun isConnectionActive(): Boolean = isConnected.get()
}
