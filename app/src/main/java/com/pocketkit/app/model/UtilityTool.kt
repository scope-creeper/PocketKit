package com.pocketkit.app.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(val label: String) {
    ALL("All"),
    CONVERT("Convert"),
    SENSORS("Sensors"),
    DEV_COLOR("Dev & Color"),
    EVERYDAY("Everyday")
}

enum class UtilityTool(
    val route: String,
    val title: String,
    val subtitle: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val accentColor: Color
) {
    UNIT_CONVERTER(
        route = "unit_converter",
        title = "Unit Converter",
        subtitle = "Length, mass, temp, data",
        category = ToolCategory.CONVERT,
        icon = Icons.Default.Straighten,
        accentColor = Color(0xFF2563EB)
    ),
    CURRENCY(
        route = "currency",
        title = "Currency",
        subtitle = "Live & offline FX rates",
        category = ToolCategory.CONVERT,
        icon = Icons.Default.AttachMoney,
        accentColor = Color(0xFF059669)
    ),
    COMPASS(
        route = "compass",
        title = "Compass",
        subtitle = "Heading & magnetic north",
        category = ToolCategory.SENSORS,
        icon = Icons.Default.Explore,
        accentColor = Color(0xFFDC2626)
    ),
    LAT_LONG(
        route = "lat_long",
        title = "Lat / Long GPS",
        subtitle = "Coordinates, DMS & maps",
        category = ToolCategory.SENSORS,
        icon = Icons.Default.MyLocation,
        accentColor = Color(0xFF0284C7)
    ),
    DATE_DIFF(
        route = "date_diff",
        title = "Days Between",
        subtitle = "Date span & add/sub days",
        category = ToolCategory.CONVERT,
        icon = Icons.Default.CalendarMonth,
        accentColor = Color(0xFFD97706)
    ),
    TIME_CONVERTER(
        route = "time_converter",
        title = "Time Converter",
        subtitle = "Timezones & Unix epoch",
        category = ToolCategory.CONVERT,
        icon = Icons.Default.Schedule,
        accentColor = Color(0xFF4F46E5)
    ),
    COLOR_PREVIEWER(
        route = "color_previewer",
        title = "Color Previewer",
        subtitle = "HEX, RGB, HSL & contrast",
        category = ToolCategory.DEV_COLOR,
        icon = Icons.Default.ColorLens,
        accentColor = Color(0xFFDB2777)
    ),
    HEX_BINARY_TEXT(
        route = "hex_binary_text",
        title = "Hex · Bin · Text",
        subtitle = "Text, Hex, Binary, Base64",
        category = ToolCategory.DEV_COLOR,
        icon = Icons.Default.Code,
        accentColor = Color(0xFF7C3AED)
    ),
    DECIBEL_METER(
        route = "decibel_meter",
        title = "Decibel Meter",
        subtitle = "Live mic sound level (dB)",
        category = ToolCategory.SENSORS,
        icon = Icons.Default.GraphicEq,
        accentColor = Color(0xFFEA580C)
    ),
    TIP_CALCULATOR(
        route = "tip_calculator",
        title = "Tip & Split",
        subtitle = "Quick bill splitter",
        category = ToolCategory.EVERYDAY,
        icon = Icons.Default.ReceiptLong,
        accentColor = Color(0xFF0D9488)
    ),
    BUBBLE_LEVEL(
        route = "bubble_level",
        title = "Bubble Level",
        subtitle = "2D surface spirit level",
        category = ToolCategory.SENSORS,
        icon = Icons.Default.Balance,
        accentColor = Color(0xFF16A34A)
    ),
    PASSWORD_GEN(
        route = "password_gen",
        title = "Password Gen",
        subtitle = "Secure random passwords",
        category = ToolCategory.DEV_COLOR,
        icon = Icons.Default.Password,
        accentColor = Color(0xFF9333EA)
    ),
    FLASHLIGHT(
        route = "flashlight",
        title = "Flashlight",
        subtitle = "Torch & SOS beacon",
        category = ToolCategory.EVERYDAY,
        icon = Icons.Default.FlashlightOn,
        accentColor = Color(0xFFCA8A04)
    ),
    PERCENTAGE(
        route = "percentage",
        title = "Percentage",
        subtitle = "Discounts & % changes",
        category = ToolCategory.EVERYDAY,
        icon = Icons.Default.Percent,
        accentColor = Color(0xFF0891B2)
    ),
    TEXT_COUNTER(
        route = "text_counter",
        title = "Text Counter",
        subtitle = "Words, chars & case tools",
        category = ToolCategory.EVERYDAY,
        icon = Icons.Default.TextFields,
        accentColor = Color(0xFF475569)
    )
}
