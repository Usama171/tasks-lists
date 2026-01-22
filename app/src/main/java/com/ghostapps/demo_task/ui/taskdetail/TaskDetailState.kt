package com.ghostapps.demo_task.ui.taskdetail

import com.ghostapps.demo_task.domain.model.Task

data class TaskDetailState(
    val isLoading: Boolean = false,
    val task: Task? = null,
    val error: String = ""
)
