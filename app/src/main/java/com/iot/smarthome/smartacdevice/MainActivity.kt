package com.iot.smarthome.smartacdevice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iot.smarthome.smartacdevice.ui.AirConditionerDeviceScreen
import com.iot.smarthome.smartacdevice.ui.theme.SmartACDeviceTheme
import com.iot.smarthome.smartacdevice.viewmodel.DeviceServerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartACDeviceTheme {
                val viewModel: DeviceServerViewModel = viewModel()
                AirConditionerDeviceScreen(viewModel = viewModel)
            }
        }
    }
}
