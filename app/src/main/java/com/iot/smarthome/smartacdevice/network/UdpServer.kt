package com.iot.smarthome.smartacdevice.network

import android.util.Log
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.util.concurrent.atomic.AtomicBoolean

class UdpServer(private val onLog: (String) -> Unit) {
    private val TAG = "UdpServer"

    private var udpSocket: DatagramSocket? = null
    private val isRunning = AtomicBoolean(false)

    fun start() {
        if (isRunning.get()) return
        isRunning.set(true)
        kotlin.concurrent.thread(start = true, name = "UdpServerThread") {
            try {
                udpSocket = DatagramSocket(DISCOVERY_PORT).apply {
                    broadcast = true
                }
                onLog("UDP 广播监听服务已启动，端口: $DISCOVERY_PORT")
                val buffer = ByteArray(1024)
                while (isRunning.get()) {
                    val packet = DatagramPacket(buffer, buffer.size)
                    try {
                        udpSocket?.receive(packet)
                        val message = String(packet.data, 0, packet.length, Charsets.UTF_8)
                        onLog("收到UDP消息: $message 来自 ${packet.address.hostAddress}:${packet.port}")

                        if (message == DISCOVER_MESSAGE) {
                            val responseStr = DEVICE_RESPONSE_PREFIX + "AC_DEVICE"
                            val responseData = responseStr.toByteArray(Charsets.UTF_8)
                            val responsePacket = DatagramPacket(
                                responseData,
                                responseData.size,
                                packet.address,
                                packet.port
                            )
                            udpSocket?.send(responsePacket)
                            onLog("已发送设备响应到 ${packet.address.hostAddress}:${packet.port}")
                        }
                    } catch (e: Exception) {
                        if (!isRunning.get()) break
                        Log.e(TAG, "UDP receive error", e)
                    }
                }
            } catch (e: Exception) {
                onLog("UDP服务启动失败: ${e.message}")
                Log.e(TAG, "UdpServer start error", e)
            } finally {
                stop()
            }
        }
    }

    fun stop() {
        isRunning.set(false)
        try {
            udpSocket?.close()
        } catch (e: Exception) {
            // ignore
        }
        udpSocket = null
        onLog("UDP 服务已停止")
    }

    companion object {
        private const val DISCOVERY_PORT = 8889
        private const val DISCOVER_MESSAGE = "SMART_HOME_DISCOVER_AC"
        private const val DEVICE_RESPONSE_PREFIX = "SMART_HOME_DEVICE_HERE:"
    }
}
