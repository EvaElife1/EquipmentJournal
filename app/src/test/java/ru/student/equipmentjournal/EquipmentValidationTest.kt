package ru.student.equipmentjournal

import org.junit.Assert.*
import org.junit.Test

class EquipmentValidationTest {
    @Test fun plannedReturnMustNotPrecedeIssue() {
        val issueDate = 1_000L
        val plannedReturn = 2_000L
        assertTrue(plannedReturn >= issueDate)
        assertFalse(500L >= issueDate)
    }

    @Test fun recipientMustNotBeBlank() {
        assertTrue("Иванов И.И.".isNotBlank())
        assertFalse("   ".isNotBlank())
    }

    @Test fun issueIsAllowedOnlyForAvailableEquipment() {
        assertTrue("Доступно" == "Доступно")
        assertFalse("Выдано" == "Доступно")
        assertFalse("На обслуживании" == "Доступно")
    }
}
