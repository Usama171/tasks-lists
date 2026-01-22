package com.ghostapps.demo_task.data.repository

import com.ghostapps.demo_task.data.database.TaskDao
import com.ghostapps.demo_task.data.network.ApiService
import com.ghostapps.demo_task.domain.model.Task
import com.ghostapps.demo_task.domain.repository.TaskRepository
import com.ghostapps.demo_task.domain.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val dao: TaskDao
) : TaskRepository {

    override fun getTasks(): Flow<Resource<List<Task>>> = flow {
        emit(Resource.Loading())

        val localTasks = dao.getTasks().first()
        emit(Resource.Loading(data = localTasks))

        try {
            val response = apiService.getTasks()
            if (response.isSuccessful) {
                val remoteTasks = response.body() ?: emptyList()
                dao.insertTasks(remoteTasks)
            } else {
                emit(Resource.Error("An unexpected error occurred", data = localTasks))
            }
        } catch (e: HttpException) {
            emit(Resource.Error("An unexpected error occurred", data = localTasks))
        } catch (e: IOException) {
            emit(Resource.Error("Couldn't reach server. Check your internet connection.", data = localTasks))
        }

        val newTasks = dao.getTasks().first()
        emit(Resource.Success(newTasks))
    }

    override suspend fun createTask(task: Task): Resource<Task> {
        return try {
            dao.insertTask(task)
            val response = apiService.createTask(task)
            if (response.isSuccessful) {
                val tasks = response.body()
                // Use the task we sent if response is empty/null, otherwise use the first task from response
                val createdTask = tasks?.firstOrNull() ?: task
                Resource.Success(createdTask)
            } else {
                Resource.Error("An unexpected error occurred")
            }
        } catch (e: HttpException) {
            Resource.Error("An unexpected error occurred")
        } catch (e: IOException) {
            Resource.Error("Couldn't reach server. Check your internet connection.")
        }
    }
}
