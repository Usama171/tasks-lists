package com.ghostapps.demo_task.ui.taskdetail

import androidx.lifecycle.SavedStateHandle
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
class TaskDetailViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(TaskDetailState())
    val state: StateFlow<TaskDetailState> = _state

    init {
        savedStateHandle.get<Int>("taskId")?.let {
            getTask(it)
        }
    }

    private fun getTask(taskId: Int) {
        taskRepository.getTasks().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = TaskDetailState(
                        task = result.data?.find { it.id == taskId })
                }
                is Resource.Error -> {
                    _state.value = TaskDetailState(
                        error = result.message ?: "An unexpected error occurred"
                    )
                }
                is Resource.Loading -> {
                    _state.value = TaskDetailState(isLoading = true)
                }
            }
        }.launchIn(viewModelScope)
    }
}
