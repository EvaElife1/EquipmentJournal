package ru.student.equipmentjournal.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class EquipmentRepository(private val dao: EquipmentDao) {
    val equipment: Flow<List<Equipment>> = dao.observeAll()
    fun equipmentById(id: Long) = dao.observeById(id)
    fun history(id: Long) = dao.observeOperations(id)

    suspend fun save(item: Equipment) {
        require(item.name.isNotBlank()) { "Введите название" }
        require(item.inventoryNumber.isNotBlank()) { "Введите инвентарный номер" }
        require(item.category.isNotBlank()) { "Выберите категорию" }
        require(item.condition.isNotBlank()) { "Выберите состояние" }
        val duplicate = dao.findByInventoryNumber(item.inventoryNumber.trim())
        require(duplicate == null || duplicate.id == item.id) { "Такой инвентарный номер уже существует" }
        if (item.id == 0L) dao.insert(item.copy(inventoryNumber = item.inventoryNumber.trim()))
        else dao.update(item.copy(inventoryNumber = item.inventoryNumber.trim()))
    }

    suspend fun issue(id: Long, recipient: String, issueDate: Long, dueDate: Long) {
        require(recipient.isNotBlank()) { "Укажите получателя" }
        require(dueDate >= issueDate) { "Срок возврата не может быть раньше даты выдачи" }
        val item = dao.getById(id) ?: error("Оборудование не найдено")
        dao.issue(item, EquipmentOperation(
            equipmentId = id, type = "Выдача", recipient = recipient.trim(),
            issueDate = issueDate, plannedReturnDate = dueDate
        ))
    }

    suspend fun returnItem(id: Long) = dao.returnItem(id, System.currentTimeMillis())
    suspend fun delete(item: Equipment) = dao.delete(item)
}
