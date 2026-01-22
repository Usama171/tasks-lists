package com.ghostapps.demo_task.ui.tasklist

import com.ghostapps.demo_task.domain.model.Task

data class TaskListState(
    val isLoading: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val error: String = ""
)
