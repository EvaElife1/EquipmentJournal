package ru.student.equipmentjournal.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(tableName = "equipment")
data class Equipment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val inventoryNumber: String,
    val category: String,
    val condition: String,
    val status: String = "Доступно",
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "operations",
    foreignKeys = [ForeignKey(
        entity = Equipment::class,
        parentColumns = ["id"],
        childColumns = ["equipmentId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("equipmentId")]
)
data class EquipmentOperation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: Long,
    val type: String,
    val recipient: String,
    val issueDate: Long,
    val plannedReturnDate: Long,
    val actualReturnDate: Long? = null
)
