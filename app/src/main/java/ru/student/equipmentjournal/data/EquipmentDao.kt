package ru.student.equipmentjournal.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Equipment>>

    @Query("SELECT * FROM equipment WHERE id = :id")
    fun observeById(id: Long): Flow<Equipment?>

    @Query("SELECT * FROM equipment WHERE id = :id")
    suspend fun getById(id: Long): Equipment?

    @Query("SELECT * FROM equipment WHERE inventoryNumber = :number LIMIT 1")
    suspend fun findByInventoryNumber(number: String): Equipment?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: Equipment): Long

    @Update
    suspend fun update(item: Equipment)

    @Delete
    suspend fun delete(item: Equipment)

    @Query("SELECT * FROM operations WHERE equipmentId = :equipmentId ORDER BY issueDate DESC")
    fun observeOperations(equipmentId: Long): Flow<List<EquipmentOperation>>

    @Query("SELECT * FROM operations WHERE equipmentId = :equipmentId AND actualReturnDate IS NULL ORDER BY issueDate DESC LIMIT 1")
    suspend fun activeOperation(equipmentId: Long): EquipmentOperation?

    @Insert
    suspend fun insertOperation(operation: EquipmentOperation): Long

    @Update
    suspend fun updateOperation(operation: EquipmentOperation)

    @Transaction
    suspend fun issue(item: Equipment, operation: EquipmentOperation) {
        val current = getById(item.id) ?: error("Оборудование не найдено")
        require(current.status == "Доступно") { "Оборудование недоступно для выдачи" }
        update(current.copy(status = "Выдано"))
        insertOperation(operation)
    }

    @Transaction
    suspend fun returnItem(itemId: Long, actualDate: Long) {
        val current = getById(itemId) ?: error("Оборудование не найдено")
        require(current.status == "Выдано") { "Нет активной выдачи" }
        val operation = activeOperation(itemId) ?: error("Активная операция не найдена")
        updateOperation(operation.copy(actualReturnDate = actualDate))
        update(current.copy(status = "Доступно"))
    }
}
