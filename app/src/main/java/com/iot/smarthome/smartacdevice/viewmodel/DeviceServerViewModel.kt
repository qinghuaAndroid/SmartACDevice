package com.iot.smarthome.smartacdevice.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iot.smarthome.smartacdevice.model.AcCommand
import com.iot.smarthome.smartacdevice.model.AcStatus
import com.iot.smarthome.smartacdevice.network.BluetoothServer
import com.iot.smarthome.smartacdevice.network.TcpServer
import com.iot.smarthome.smartacdevice.network.UdpServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.InetAddress
import java.net.NetworkInterface

data class DeviceUiState(
    val localIp: String = "127.0.0.1",
    val isServerRunning: Boolean = false,
    val isConnected: Boolean = false, // Wi-Fi TCP Connected
    val connectedIp: String? = null,
    val isBluetoothConnected: Boolean = false, // Bluetooth Connected
    val bluetoothConnectedName: String? = null,
    val acStatus: AcStatus = AcStatus(),
    val logs: List<String> = emptyList()
)

class DeviceServerViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(DeviceUiState())
    val uiState: StateFlow<DeviceUiState> = _uiState.asStateFlow()

    private var udpServer: UdpServer? = null
    private var tcpServer: TcpServer? = null
    private var bluetoothServer: BluetoothServer? = null
    private var simulationJob: Job? = null

    init {
        val ip = getLocalIpAddress()
        _uiState.update { it.copy(localIp = ip) }
        startServer()
        startEnvironmentSimulation()
    }

    fun startServer() {
        if (_uiState.value.isServerRunning) return

        addLog("正在启动设备端服务 (Wi-Fi & 蓝牙双通道)...")

        udpServer = UdpServer(onLog = { log -> addLog(log) }).apply {
            start()
        }

        tcpServer = TcpServer(
            port = 8888,
            onLog = { log -> addLog(log) },
            onConnectionChanged = { connected, ip ->
                _uiState.update { it.copy(isConnected = connected, connectedIp = ip) }
                if (connected) {
                    tcpServer?.sendStatus(_uiState.value.acStatus)
                }
            },
            onCommandReceived = { command ->
                handleCommand(command)
            }
        ).apply {
            start()
        }

        addLog("Wi-Fi 服务已启动；等待蓝牙权限授权后启动蓝牙服务")

        _uiState.update { it.copy(isServerRunning = true) }
        addLog("设备端服务启动成功 (Wi-Fi UDP:8889/TCP:8888)")
    }

    /** Starts or restarts only the Bluetooth SPP server after Bluetooth permissions are granted. */
    fun startBluetoothServer() {
        bluetoothServer?.stop()
        bluetoothServer = BluetoothServer(
            onLog = { log -> addLog(log) },
            onConnectionChanged = { connected, name ->
                _uiState.update { it.copy(isBluetoothConnected = connected, bluetoothConnectedName = name) }
                if (connected) {
                    bluetoothServer?.sendStatus(_uiState.value.acStatus)
                }
            },
            onCommandReceived = ::handleCommand
        ).apply {
            start()
        }
    }

    fun stopServer() {
        udpServer?.stop()
        tcpServer?.stop()
        bluetoothServer?.stop()
        udpServer = null
        tcpServer = null
        bluetoothServer = null
        _uiState.update {
            it.copy(
                isServerRunning = false,
                isConnected = false,
                connectedIp = null,
                isBluetoothConnected = false,
                bluetoothConnectedName = null
            )
        }
        addLog("双通道设备服务已停止")
    }

    private fun handleCommand(command: AcCommand) {
        val currentStatus = _uiState.value.acStatus
        val newStatus = currentStatus.copy(
            power = command.power,
            mode = command.mode,
            targetTemperature = command.targetTemperature,
            fanSpeed = command.fanSpeed
        )
        _uiState.update { it.copy(acStatus = newStatus) }
        addLog("空调状态已更新: Power=${newStatus.power}, Mode=${newStatus.mode}, Temp=${newStatus.targetTemperature}℃, Fan=${newStatus.fanSpeed}")

        // 同步给所有已连接的通道 (Wi-Fi & 蓝牙)
        tcpServer?.sendStatus(newStatus)
        bluetoothServer?.sendStatus(newStatus)
    }

    private fun startEnvironmentSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(3000)
                val state = _uiState.value
                val status = state.acStatus
                var roomTemp = status.roomTemperature

                if (status.power) {
                    val target = status.targetTemperature.toFloat()
                    if (roomTemp > target + 0.1f) {
                        roomTemp -= 0.2f
                    } else if (roomTemp < target - 0.1f) {
                        roomTemp += 0.2f
                    }
                } else {
                    val naturalTemp = 26.0f
                    if (roomTemp > naturalTemp + 0.1f) {
                        roomTemp -= 0.1f
                    } else if (roomTemp < naturalTemp - 0.1f) {
                        roomTemp += 0.1f
                    }
                }

                if (roomTemp != status.roomTemperature) {
                    val updated = status.copy(roomTemperature = String.format(java.util.Locale.US, "%.1f", roomTemp).toFloat())
                    _uiState.update { it.copy(acStatus = updated) }
                    if (state.isConnected) {
                        tcpServer?.sendStatus(updated)
                    }
                    if (state.isBluetoothConnected) {
                        bluetoothServer?.sendStatus(updated)
                    }
                }
            }
        }
    }

    private fun addLog(message: String) {
        val timestamp = android.text.format.DateFormat.format("HH:mm:ss", System.currentTimeMillis()).toString()
        val logLine = "[$timestamp] $message"
        _uiState.update { state ->
            val newLogs = (listOf(logLine) + state.logs).take(100)
            state.copy(logs = newLogs)
        }
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val intf = interfaces.nextElement()
                val addrs = intf.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress && addr is InetAddress && addr.hostAddress?.indexOf(':') == -1) {
                        return addr.hostAddress ?: "127.0.0.1"
                    }
                }
            }
        } catch (e: Exception) {
            // ignore
        }
        return "127.0.0.1"
    }

    override fun onCleared() {
        super.onCleared()
        stopServer()
        simulationJob?.cancel()
    }
}
