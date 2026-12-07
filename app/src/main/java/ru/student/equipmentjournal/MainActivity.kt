package ru.student.equipmentjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.student.equipmentjournal.ui.EquipmentApp
import ru.student.equipmentjournal.ui.EquipmentViewModel
import ru.student.equipmentjournal.ui.theme.EquipmentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EquipmentTheme {
                val vm: EquipmentViewModel = viewModel()
                EquipmentApp(vm)
            }
        }
    }
}
