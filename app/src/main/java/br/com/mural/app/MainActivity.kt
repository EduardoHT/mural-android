package br.com.mural.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { MuralScreen() } }
    }
}

@Composable
private fun MuralScreen(model: MuralViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Todas") }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editedId by rememberSaveable { mutableStateOf<String?>(null) }
    var agenda by rememberSaveable { mutableStateOf(false) }
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    val today = LocalDate.now()
    val firstDay = today.minusDays((today.dayOfWeek.value - 1).toLong()).plusWeeks(weekOffset.toLong())
    val tasks = orderedTasks(state.tasks, today).filter { task ->
        (filter == "Todas" || task.status.label == filter) &&
            (task.title + " " + task.project).contains(query, ignoreCase = true)
    }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editedId = null; editorOpen = true },
                modifier = Modifier.navigationBarsPadding()
            ) { Text("+ Atividade", Modifier.padding(12.dp)) }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Meu mural", style = MaterialTheme.typography.headlineLarge)
            Text("Uma coisa de cada vez.", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { agenda = false }) { Text("Atividades") }
                TextButton(onClick = { agenda = true }) { Text("Agenda semanal") }
            }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
                if (!state.loading) TextButton(onClick = model::reload) { Text("Tentar leitura novamente") }
            }
            if (agenda) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { weekOffset-- }) { Text("Anterior") }
                    TextButton(onClick = { weekOffset = 0 }) { Text("Hoje") }
                    TextButton(onClick = { weekOffset++ }) { Text("Próxima") }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(7) { index ->
                        val day = firstDay.plusDays(index.toLong())
                        Text(day.format(DateTimeFormatter.ofPattern("EEEE, dd/MM")), style = MaterialTheme.typography.titleMedium)
                        val dayTasks = orderedTasks(state.tasks.filter { it.due == day }, today)
                        if (dayTasks.isEmpty()) Text("Sem atividades com prazo neste dia.")
                        dayTasks.forEach { task ->
                            TaskCard(task, today, state.saving || state.loading,
                                onEdit = { editedId = task.id; editorOpen = true },
                                onStatus = { model.save(task.copy(status = it)) })
                        }
                    }
                    item { Spacer(Modifier.height(90.dp)) }
                }
            } else {
                OutlinedTextField(
                    query, { query = it }, label = { Text("Buscar atividade ou projeto") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(filter == "Todas", { filter = "Todas" }, label = { Text("Todas") })
                    FilterChip(filter == "Pendente", { filter = "Pendente" }, label = { Text("Pendentes") })
                    FilterChip(filter == "Concluída", { filter = "Concluída" }, label = { Text("Concluídas") })
                }
                if (!state.loading && tasks.isEmpty()) Text("Nenhuma atividade. Use + Atividade para começar.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(tasks, key = { it.id }) { task ->
                        TaskCard(task, today, state.saving || state.loading,
                            onEdit = { editedId = task.id; editorOpen = true },
                            onStatus = { model.save(task.copy(status = it)) })
                    }
                    item { Spacer(Modifier.height(90.dp)) }
                }
            }
        }
        if (editorOpen) {
            val existing = state.tasks.find { it.id == editedId }
            TaskEditor(existing, state.saving, state.error,
                onDismiss = { editorOpen = false },
                onSave = { model.save(it) { editorOpen = false } })
        }
    }
}

@Composable
private fun TaskCard(task: Task, today: LocalDate, busy: Boolean, onEdit: () -> Unit, onStatus: (TaskStatus) -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            Text(task.project.ifBlank { "Sem projeto" })
            val priority = priority(task, today)
            Text(if (priority == 6) "Sem data" else "Prioridade $priority · " + task.due!!.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
            Text(task.status.label)
            if (task.note.isNotBlank()) Text(task.note)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit, enabled = !busy) { Text("Editar") }
                TextButton(onClick = {
                    onStatus(when (task.status) {
                        TaskStatus.TODO -> TaskStatus.DOING
                        TaskStatus.DOING -> TaskStatus.DONE
                        TaskStatus.DONE -> TaskStatus.TODO
                    })
                }, enabled = !busy) {
                    Text(when (task.status) {
                        TaskStatus.TODO -> "Iniciar"
                        TaskStatus.DOING -> "Concluir"
                        TaskStatus.DONE -> "Reabrir"
                    })
                }
            }
        }
    }
}

@Composable
private fun TaskEditor(existing: Task?, saving: Boolean, saveError: String?, onDismiss: () -> Unit, onSave: (Task) -> Unit) {
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var project by rememberSaveable(existing?.id) { mutableStateOf(existing?.project ?: "") }
    var due by rememberSaveable(existing?.id) { mutableStateOf(existing?.due?.toString() ?: "") }
    var note by rememberSaveable(existing?.id) { mutableStateOf(existing?.note ?: "") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (existing == null) "Nova atividade" else "Editar atividade") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(title, { title = it }, label = { Text("Atividade") }, modifier = Modifier.testTag("task-title")) }
                item { OutlinedTextField(project, { project = it }, label = { Text("Projeto") }, modifier = Modifier.testTag("task-project")) }
                item { OutlinedTextField(due, { due = it }, label = { Text("Prazo AAAA-MM-DD (opcional)") }, singleLine = true, modifier = Modifier.testTag("task-due")) }
                item { OutlinedTextField(note, { note = it }, label = { Text("Observações") }) }
                item { error?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
                item { saveError?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                try {
                    val validated = validateTask(title, project, due, note)
                    onSave(existing?.copy(title = validated.title, project = validated.project, due = validated.due, note = validated.note) ?: validated)
                } catch (failure: IllegalArgumentException) {
                    error = failure.message
                }
            }) { Text(if (saving) "Salvando…" else "Salvar") }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text("Cancelar") } }
    )
}
