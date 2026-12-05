# 智能空调设备端（手机B）实现方案

本方案针对双手机物联网入门方案中的 **手机B（模拟空调设备端）** 进行了完整实现，与控制端（手机A）完全对齐协议与交互逻辑。

## 1. 架构与通信协议设计

手机B作为服务端运行在局域网内，主要包含两个核心网络服务：
- **UDP 设备发现服务 (端口 8889)**：
  - 监听控制端发送的广播消息 `"SMART_HOME_DISCOVER_AC"`。
  - 收到后自动回传 `"SMART_HOME_DEVICE_HERE:AC_DEVICE"`，使控制端能够自动扫描并发现手机B的 IP 地址。
- **TCP 指令控制服务 (端口 8888)**：
  - 监听并接收控制端建立的 TCP 连接。
  - 接收控制端下发的 `AcCommand` JSON 指令，实时改变模拟空调状态。
  - 状态更新时向控制端回传 `AcStatus` JSON 数据，实现双向实时同步。

---

## 2. 核心代码模块

- **`com.iot.smarthome.smartacdevice.model.AcModel`**: 定义了空调运行模式 (`AcMode`)、风速 (`AcFanSpeed`)、控制指令 (`AcCommand`) 及状态反馈 (`AcStatus`)。
- **`com.iot.smarthome.smartacdevice.network.UdpServer`**: 局域网 UDP 广播发现服务。
- **`com.iot.smarthome.smartacdevice.network.TcpServer`**: TCP 指令接收与状态下发服务端。
- **`com.iot.smarthome.smartacdevice.viewmodel.DeviceServerViewModel`**: 业务状态管理、环境温湿度仿真及交互日志记录。
- **`com.iot.smarthome.smartacdevice.ui.AirConditionerDeviceScreen`**: Jetpack Compose 编写的设备端控制台 UI（显示 IP、连接状态、空调状态与实时日志）。

---

## 3. 验证结果

- **构建状态**: `Build finished successfully.` (通过 `app:assembleDebug` 编译验证)
