package com.iot.smarthome.smartacdevice.model

enum class AcMode {
    COOL,   // 制冷
    HEAT,   // 制热
    FAN,    // 送风
    DRY     // 除湿
}

enum class AcFanSpeed {
    AUTO,   // 自动
    LOW,    // 低风
    MEDIUM, // 中风
    HIGH    // 高风
}

data class AcCommand(
    val power: Boolean = false,
    val mode: AcMode = AcMode.COOL,
    val targetTemperature: Int = 26,
    val fanSpeed: AcFanSpeed = AcFanSpeed.AUTO
) {
    fun toJsonString(): String {
        return org.json.JSONObject().apply {
            put("type", "AC_CONTROL")
            put("power", power)
            put("mode", mode.name)
            put("targetTemperature", targetTemperature)
            put("fanSpeed", fanSpeed.name)
        }.toString()
    }

    companion object {
        fun fromJson(jsonStr: String): AcCommand? {
            return try {
                val obj = org.json.JSONObject(jsonStr)
                if (obj.optString("type") == "AC_CONTROL") {
                    AcCommand(
                        power = obj.optBoolean("power", false),
                        mode = runCatching { AcMode.valueOf(obj.getString("mode")) }.getOrDefault(AcMode.COOL),
                        targetTemperature = obj.optInt("targetTemperature", 26),
                        fanSpeed = runCatching { AcFanSpeed.valueOf(obj.getString("fanSpeed")) }.getOrDefault(AcFanSpeed.AUTO)
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}

data class AcStatus(
    val power: Boolean = false,
    val mode: AcMode = AcMode.COOL,
    val targetTemperature: Int = 26,
    val fanSpeed: AcFanSpeed = AcFanSpeed.AUTO,
    val roomTemperature: Float = 25.0f,
    val roomHumidity: Float = 50.0f
) {
    fun toJsonString(): String {
        return org.json.JSONObject().apply {
            put("type", "AC_STATUS")
            put("power", power)
            put("mode", mode.name)
            put("targetTemperature", targetTemperature)
            put("fanSpeed", fanSpeed.name)
            put("roomTemperature", roomTemperature.toDouble())
            put("roomHumidity", roomHumidity.toDouble())
        }.toString()
    }

    companion object {
        fun fromJson(jsonStr: String): AcStatus? {
            return try {
                val obj = org.json.JSONObject(jsonStr)
                if (obj.optString("type") == "AC_STATUS") {
                    AcStatus(
                        power = obj.optBoolean("power", false),
                        mode = runCatching { AcMode.valueOf(obj.getString("mode")) }.getOrDefault(AcMode.COOL),
                        targetTemperature = obj.optInt("targetTemperature", 26),
                        fanSpeed = runCatching { AcFanSpeed.valueOf(obj.getString("fanSpeed")) }.getOrDefault(AcFanSpeed.AUTO),
                        roomTemperature = obj.optDouble("roomTemperature", 25.0).toFloat(),
                        roomHumidity = obj.optDouble("roomHumidity", 50.0).toFloat()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}
