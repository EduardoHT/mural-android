package br.com.mural.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

data class MuralState(
    val tasks: List<Task> = emptyList(),
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null
)

class MuralViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TaskRepository(application)
    private val mutableState = MutableStateFlow(MuralState())
    val state = mutableState.asStateFlow()
    private var readJob: Job? = null

    init { reload() }

    fun reload() {
        readJob?.cancel()
        readJob = viewModelScope.launch {
            mutableState.value = mutableState.value.copy(loading = true, error = null)
            try {
                repository.tasks.collect { tasks ->
                    mutableState.value = mutableState.value.copy(tasks = tasks, loading = false)
                }
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                mutableState.value = mutableState.value.copy(loading = false, error = "Não foi possível ler o mural.")
            }
        }
    }

    fun save(task: Task, onSaved: () -> Unit = {}) {
        if (mutableState.value.loading || mutableState.value.saving) return
        mutableState.value = mutableState.value.copy(saving = true, error = null)
        viewModelScope.launch {
            try {
                repository.save(task)
                onSaved()
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                mutableState.value = mutableState.value.copy(error = "Falha ao salvar. Tente novamente.")
            } finally {
                mutableState.value = mutableState.value.copy(saving = false)
            }
        }
    }
}
