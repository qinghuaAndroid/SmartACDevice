package com.iot.smarthome.smartacdevice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.iot.smarthome.smartacdevice.model.AcFanSpeed
import com.iot.smarthome.smartacdevice.model.AcMode
import com.iot.smarthome.smartacdevice.viewmodel.DeviceServerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirConditionerDeviceScreen(viewModel: DeviceServerViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogsSheet by remember { mutableStateOf(false) }

    val backgroundColor = Color(0xFFF8FAFC)
    val cardBackgroundColor = Color.White
    val borderColor = Color(0xFFE2E8F0)

    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            Surface(
                shadowElevation = 3.dp,
                color = Color.White
            ) {
                Column {
                    TopAppBar(
                        title = { Text("智能空调设备端", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                            titleContentColor = Color(0xFF0F172A)
                        ),
                        actions = {
                            TextButton(
                                onClick = { showLogsSheet = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF2563EB))
                            ) {
                                Text("日志 (${uiState.logs.size})", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(12.dp)
                                    .background(
                                        if (uiState.isServerRunning) Color(0xFF10B981) else Color(0xFFEF4444),
                                        shape = CircleShape
                                    )
                            )
                        }
                    )
                    HorizontalDivider(color = borderColor, thickness = 1.dp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 网络与连接状态卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        Text("设备网络状态", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                        FilledTonalButton(
                            onClick = {
                                if (uiState.isServerRunning) {
                                    viewModel.stopServer()
                                } else {
                                    viewModel.startServer()
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (uiState.isServerRunning) Color(0xFFFEE2E2) else Color(0xFFDBEAFE),
                                contentColor = if (uiState.isServerRunning) Color(0xFF991B1B) else Color(0xFF1E40AF)
                            )
                        ) {
                            Text(if (uiState.isServerRunning) "停止服务" else "启动服务", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("本机IP地址: ${uiState.localIp}", fontSize = 14.sp, color = Color(0xFF334155))
                    Text("UDP端口: 8889 (设备发现)", fontSize = 13.sp, color = Color(0xFF64748B))
                    Text("TCP端口: 8888 (指令控制)", fontSize = 13.sp, color = Color(0xFF64748B))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    if (uiState.isConnected) Color(0xFF10B981) else Color(0xFF94A3B8),
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (uiState.isConnected) "已连接控制端 (${uiState.connectedIp})" else "等待控制端连接...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (uiState.isConnected) Color(0xFF047857) else Color(0xFF64748B)
                        )
                    }
                }
            }

            // 2. 空调设备实时状态面板
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("模拟空调运行状态", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF0F172A))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("模拟室温", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text("${uiState.acStatus.roomTemperature} ℃", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("模拟湿度", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text("${uiState.acStatus.roomHumidity} %", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D9488))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = borderColor)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusItem(
                            label = "电源状态",
                            value = if (uiState.acStatus.power) "开启" else "关闭",
                            highlight = uiState.acStatus.power,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        StatusItem(
                            label = "设定温度",
                            value = "${uiState.acStatus.targetTemperature} ℃",
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusItem(
                            label = "运行模式",
                            value = when (uiState.acStatus.mode) {
                                AcMode.COOL -> "制冷"
                                AcMode.HEAT -> "制热"
                                AcMode.FAN -> "送风"
                                AcMode.DRY -> "除湿"
                            },
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        StatusItem(
                            label = "风速调节",
                            value = when (uiState.acStatus.fanSpeed) {
                                AcFanSpeed.AUTO -> "自动"
                                AcFanSpeed.LOW -> "低风"
                                AcFanSpeed.MEDIUM -> "中风"
                                AcFanSpeed.HIGH -> "高风"
                            },
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. 交互日志二级页面入口按钮
            OutlinedButton(
                onClick = { showLogsSheet = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = cardBackgroundColor),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
            ) {
                Text("📋 查看设备端交互日志 (${uiState.logs.size} 条)", color = Color(0xFF334155), fontWeight = FontWeight.Medium)
            }
        }
    }

    // 3. 二级页面: 交互日志 ModalBottomSheet
    if (showLogsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLogsSheet = false },
            containerColor = Color.White,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "设备端交互日志",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        "共 ${uiState.logs.size} 条记录",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.logs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("暂无日志记录", color = Color(0xFF64748B), fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(uiState.logs) { log ->
                            Text(
                                text = log,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusItem(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (highlight) Color(0xFFECFDF5) else Color(0xFFF8FAFC)
    val stroke = if (highlight) Color(0xFFA7F3D0) else Color(0xFFE2E8F0)
    val textColor = if (highlight) Color(0xFF047857) else Color(0xFF0F172A)

    Column(
        modifier = modifier
            .background(color = bg, shape = RoundedCornerShape(12.dp))
            .border(1.dp, stroke, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = label, fontSize = 12.sp, color = Color(0xFF64748B))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
