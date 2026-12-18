package br.com.mural.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class TaskTest {
    private val today = LocalDate.of(2026, 12, 18)

    @Test fun priorityBoundariesAndOverdue() {
        listOf(-1 to 1, 2 to 1, 3 to 2, 7 to 2, 8 to 3, 10 to 3, 11 to 4, 15 to 4, 16 to 5).forEach { (days, expected) ->
            assertEquals(expected, priority(Task(title = "Atividade", project = "", due = today.plusDays(days.toLong())), today))
        }
        assertEquals(6, priority(Task(title = "Sem prazo", project = ""), today))
    }

    @Test fun sortingCrossesProjectsAndUsesDateThenTitle() {
        val a = Task(title = "A", project = "Z", due = today)
        val b = Task(title = "B", project = "A", due = today)
        val overdue = Task(title = "Z", project = "Z", due = today.minusDays(1))
        val undated = Task(title = "Sem data", project = "A")
        assertEquals(listOf(overdue, a, b, undated), orderedTasks(listOf(undated, b, a, overdue), today))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidCalendarDate() { validateTask("Teste", "", "2026-02-30", "") }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankActivity() { validateTask("  ", "", "", "") }
}
