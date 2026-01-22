package com.ghostapps.demo_task.domain.repository

import com.ghostapps.demo_task.domain.model.Task
import com.ghostapps.demo_task.domain.utils.Resource
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasks(): Flow<Resource<List<Task>>>
    suspend fun createTask(task: Task): Resource<Task>
}
