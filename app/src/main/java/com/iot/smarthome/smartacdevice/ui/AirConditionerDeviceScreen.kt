package com.iot.smarthome.smartacdevice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.smarthome.smartacdevice.viewmodel.DeviceServerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirConditionerDeviceScreen(viewModel: DeviceServerViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("智能空调设备端 (手机B模拟器)") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = {
                        if (uiState.isServerRunning) {
                            viewModel.stopServer()
                        } else {
                            viewModel.startServer()
                        }
                    }) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(
                                    if (uiState.isServerRunning) Color.Green else Color.Red,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 网络与连接状态卡片
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("设备网络状态", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("本机IP地址: ${uiState.localIp}", fontSize = 14.sp)
                        Text("UDP监听端口: 8889 (设备发现)", fontSize = 14.sp)
                        Text("TCP监听端口: 8888 (指令控制)", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            if (uiState.isConnected) Color.Green else Color.Gray,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (uiState.isConnected) "已连接控制端 (${uiState.connectedIp})" else "等待控制端连接...",
                                    fontSize = 14.sp,
                                    color = if (uiState.isConnected) Color(0xFF2E7D32) else Color.Gray
                                )
                            }
                            Button(
                                onClick = {
                                    if (uiState.isServerRunning) {
                                        viewModel.stopServer()
                                    } else {
                                        viewModel.startServer()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.isServerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(if (uiState.isServerRunning) "停止服务" else "启动服务")
                            }
                        }
                    }
                }
            }

            // 2. 空调设备实时状态面板
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("模拟空调当前状态", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // 环境温湿度展示
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("模拟室温", fontSize = 12.sp, color = Color.Gray)
                                Text("${uiState.acStatus.roomTemperature} ℃", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("模拟湿度", fontSize = 12.sp, color = Color.Gray)
                                Text("${uiState.acStatus.roomHumidity} %", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        // 状态概要
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("电源: ${if (uiState.acStatus.power) "开" else "关"}", fontWeight = FontWeight.Medium)
                            Text("设定温度: ${uiState.acStatus.targetTemperature} ℃", fontWeight = FontWeight.Medium)
                            Text("模式: ${uiState.acStatus.mode.name}", fontWeight = FontWeight.Medium)
                            Text("风速: ${uiState.acStatus.fanSpeed.name}", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // 3. 运行日志
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("设备端交互日志", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${uiState.logs.size} 条日志", fontSize = 12.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(uiState.logs) { log ->
                                Text(log, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}
