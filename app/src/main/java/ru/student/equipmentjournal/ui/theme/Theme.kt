package ru.student.equipmentjournal.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = Color(0xFF2457A7),
    secondary = Color(0xFF5279B8),
    background = Color(0xFFF5F7FB),
    surface = Color.White
)

@Composable
fun EquipmentTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
