package br.com.mural.app

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

enum class TaskStatus(val label: String) {
    TODO("Pendente"), DOING("Executando"), DONE("Concluída")
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val project: String,
    val due: LocalDate? = null,
    val status: TaskStatus = TaskStatus.TODO,
    val note: String = ""
)

fun priority(task: Task, today: LocalDate): Int {
    val days = task.due?.let { ChronoUnit.DAYS.between(today, it) } ?: return 6
    return when {
        days <= 2 -> 1
        days <= 7 -> 2
        days <= 10 -> 3
        days <= 15 -> 4
        else -> 5
    }
}

fun orderedTasks(tasks: List<Task>, today: LocalDate): List<Task> =
    tasks.sortedWith(compareBy<Task> { priority(it, today) }
        .thenBy { it.due ?: LocalDate.MAX }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title })

fun validateTask(title: String, project: String, date: String, note: String): Task {
    require(title.trim().isNotEmpty() && title.length <= 300) { "Informe uma atividade de até 300 caracteres." }
    require(project.length <= 100) { "O projeto deve ter até 100 caracteres." }
    require(note.length <= 1500) { "As observações devem ter até 1500 caracteres." }
    val due = if (date.isBlank()) null else runCatching { LocalDate.parse(date) }
        .getOrElse { throw IllegalArgumentException("Use uma data válida no formato AAAA-MM-DD.") }
    return Task(title = title.trim(), project = project.trim(), due = due, note = note.trim())
}
