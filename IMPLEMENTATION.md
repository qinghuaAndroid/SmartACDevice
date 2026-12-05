# 智能空调设备端（手机B）实现方案与蓝牙双通道支持

本方案针对双手机物联网入门方案中的 **手机B（模拟空调设备端）** 进行了全面升级，支持 **Wi-Fi 与 蓝牙（Bluetooth RFCOMM）双通道同时等待连接**。

## 1. 架构与双通道通信协议设计

手机B在启动服务时，同时运行以下底层通信服务，满足不同场景下的连接需求：
1. **Wi-Fi 通道 (UDP 8889 + TCP 8888)**：
   - UDP 广播发现（端口 8889）
   - TCP 指令控制与状态同步（端口 8888）
2. **蓝牙通道 (Bluetooth RFCOMM Server)**：
   - 采用标准蓝牙 RFCOMM 串口协议（SPP UUID: `fa87c0d0-afac-11de-8a39-0800200c9a66`）。
   - 手机开启蓝牙后，自动在后台监听蓝牙客户端的配对与连接请求。
   - 无论通过 Wi-Fi 还是蓝牙连接，两端均使用统一的 JSON 协议（`AcCommand` 控制指令与 `AcStatus` 状态反馈），实现无缝的双通道指令同步与状态下发。

---

## 2. 核心代码模块更新

- **`AndroidManifest.xml`**: 增补了蓝牙相关权限 (`BLUETOOTH`, `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`, `BLUETOOTH_SCAN`, 位置权限等)。
- **`com.iot.smarthome.smartacdevice.network.BluetoothServer`**: 新增蓝牙 RFCOMM 服务端，管理蓝牙客户端连接、流读取与状态下发。
- **`com.iot.smarthome.smartacdevice.viewmodel.DeviceServerViewModel`**: 扩展状态管理，同时初始化并维护 Wi-Fi 和蓝牙两个通道的连接状态，指令下发时双通道广播同步。
- **`com.iot.smarthome.smartacdevice.ui.AirConditionerDeviceScreen`**: 优化 UI，在网络状态卡片中同时实时展示 **Wi-Fi 连接状态** 与 **蓝牙连接状态**。

---

## 3. 验证结果

- **构建状态**: `Build finished successfully.` (通过 `app:assembleDebug` 编译验证)
