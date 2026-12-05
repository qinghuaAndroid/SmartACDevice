package com.iot.smarthome.smartacdevice.network

import android.util.Log
import com.iot.smarthome.smartacdevice.model.AcCommand
import com.iot.smarthome.smartacdevice.model.AcStatus
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean

class TcpServer(
    private val port: Int = 8888,
    private val onLog: (String) -> Unit,
    private val onConnectionChanged: (Boolean, String?) -> Unit,
    private val onCommandReceived: (AcCommand) -> Unit
) {
    private val TAG = "TcpServer"
    private var serverSocket: ServerSocket? = null
    private val isRunning = AtomicBoolean(false)

    private var clientSocket: Socket? = null
    private var writer: BufferedWriter? = null
    private var reader: BufferedReader? = null
    private val isClientConnected = AtomicBoolean(false)

    fun start() {
        if (isRunning.get()) return
        isRunning.set(true)
        kotlin.concurrent.thread(start = true, name = "TcpServerThread") {
            try {
                serverSocket = ServerSocket(port)
                onLog("TCP 服务端已启动，监听端口: $port")

                while (isRunning.get()) {
                    try {
                        onLog("等待控制端连接...")
                        val sock = serverSocket?.accept() ?: break
                        val clientIp = sock.inetAddress?.hostAddress
                        onLog("控制端已连接: $clientIp")

                        // 断开旧连接（如果有的话）
                        closeClient()

                        clientSocket = sock
                        writer = BufferedWriter(OutputStreamWriter(sock.getOutputStream(), Charsets.UTF_8))
                        reader = BufferedReader(InputStreamReader(sock.getInputStream(), Charsets.UTF_8))
                        isClientConnected.set(true)
                        onConnectionChanged(true, clientIp)

                        // 读取循环
                        handleClient()
                    } catch (e: Exception) {
                        if (!isRunning.get()) break
                        Log.e(TAG, "TCP accept error", e)
                        onLog("TCP 连接异常: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                onLog("TCP 服务端启动失败: ${e.message}")
                Log.e(TAG, "TcpServer start error", e)
            } finally {
                stop()
            }
        }
    }

    private fun handleClient() {
        try {
            while (isClientConnected.get()) {
                val line = reader?.readLine() ?: break
                onLog("收到控制指令: $line")
                val command = AcCommand.fromJson(line)
                if (command != null) {
                    onCommandReceived(command)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "TCP client read error", e)
            onLog("控制端连接断开: ${e.message}")
        } finally {
            closeClient()
        }
    }

    fun sendStatus(status: AcStatus) {
        if (!isClientConnected.get()) return
        kotlin.concurrent.thread(start = true, name = "TcpSendThread") {
            try {
                val jsonStr = status.toJsonString() + "\n"
                writer?.write(jsonStr)
                writer?.flush()
                onLog("已下发空调状态更新: $jsonStr")
            } catch (e: Exception) {
                Log.e(TAG, "TCP send error", e)
                onLog("状态发送失败: ${e.message}")
                closeClient()
            }
        }
    }

    private fun closeClient() {
        isClientConnected.set(false)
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
        onLog("客户端连接已关闭")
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
        onLog("TCP 服务端已停止")
    }
}
