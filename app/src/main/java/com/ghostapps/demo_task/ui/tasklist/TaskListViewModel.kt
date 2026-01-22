package com.ghostapps.demo_task.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghostapps.demo_task.domain.repository.TaskRepository
import com.ghostapps.demo_task.domain.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TaskListState())
    val state: StateFlow<TaskListState> = _state

    init {
        getTasks()
    }

    fun refreshTasks() {
        getTasks()
    }

    private fun getTasks() {
        taskRepository.getTasks().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = TaskListState(tasks = result.data ?: emptyList())
                }
                is Resource.Error -> {
                    _state.value = TaskListState(
                        error = result.message ?: "An unexpected error occurred"
                    )
                }
                is Resource.Loading -> {
                    _state.value = TaskListState(isLoading = true)
                }
            }
        }.launchIn(viewModelScope)
    }
}
