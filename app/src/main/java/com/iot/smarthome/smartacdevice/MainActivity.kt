package com.iot.smarthome.smartacdevice

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iot.smarthome.smartacdevice.ui.AirConditionerDeviceScreen
import com.iot.smarthome.smartacdevice.ui.theme.SmartACDeviceTheme
import com.iot.smarthome.smartacdevice.viewmodel.DeviceServerViewModel

class MainActivity : ComponentActivity() {
    private var deviceViewModel: DeviceServerViewModel? = null

    private val discoverableLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode > 0) {
                deviceViewModel?.startBluetoothServer()
                Toast.makeText(this, "设备端蓝牙服务已就绪，等待控制端连接", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "未允许设备被发现，控制端可能无法搜索到本机", Toast.LENGTH_LONG).show()
            }
        }

    private val enableBluetoothLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                requestDiscoverableMode()
            } else {
                Toast.makeText(this, "蓝牙未开启，无法启动设备端蓝牙服务", Toast.LENGTH_LONG).show()
            }
        }

    private val bluetoothPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            if (grants.values.all { it }) {
                ensureBluetoothEnabled()
            } else {
                Toast.makeText(this, "需要附近设备权限才能接受控制端的蓝牙连接", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartACDeviceTheme {
                val viewModel: DeviceServerViewModel = viewModel()
                deviceViewModel = viewModel
                AirConditionerDeviceScreen(viewModel = viewModel)
            }
        }
        prepareBluetoothDeviceServer()
    }

    private fun prepareBluetoothDeviceServer() {
        val permissions = requiredBluetoothPermissions()
        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            ensureBluetoothEnabled()
        } else {
            bluetoothPermissionsLauncher.launch(permissions)
        }
    }

    private fun ensureBluetoothEnabled() {
        val adapter = getSystemService(BluetoothManager::class.java)?.adapter
        when {
            adapter == null -> Toast.makeText(this, "此设备不支持经典蓝牙", Toast.LENGTH_LONG).show()
            adapter.isEnabled -> requestDiscoverableMode()
            else -> enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        }
    }

    private fun requestDiscoverableMode() {
        discoverableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
        })
    }

    private fun requiredBluetoothPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            emptyArray()
        }
}
