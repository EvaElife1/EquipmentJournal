package ru.student.equipmentjournal.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ru.student.equipmentjournal.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EquipmentViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = EquipmentRepository(AppDatabase.get(app).equipmentDao())
    val equipment = repository.equipment.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() { _message.value = null }
    fun save(item: Equipment, onDone: () -> Unit = {}) = runAction(onDone) { repository.save(item) }
    fun issue(id: Long, recipient: String, dueDays: Int, onDone: () -> Unit = {}) =
        runAction(onDone) {
            val now = System.currentTimeMillis()
            repository.issue(id, recipient, now, now + dueDays * 86_400_000L)
        }
    fun returnItem(id: Long, onDone: () -> Unit = {}) = runAction(onDone) { repository.returnItem(id) }
    fun delete(item: Equipment, onDone: () -> Unit = {}) = runAction(onDone) { repository.delete(item) }
    fun history(id: Long) = repository.history(id)

    private fun runAction(onDone: () -> Unit, action: suspend () -> Unit) {
        viewModelScope.launch {
            try { action(); _message.value = "Операция успешно выполнена"; onDone() }
            catch (e: Exception) { _message.value = e.message ?: "Не удалось выполнить операцию" }
        }
    }
}
