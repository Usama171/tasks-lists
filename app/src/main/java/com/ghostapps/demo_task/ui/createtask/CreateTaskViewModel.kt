package com.ghostapps.demo_task.ui.createtask

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghostapps.demo_task.domain.model.Task
import com.ghostapps.demo_task.domain.repository.TaskRepository
import com.ghostapps.demo_task.domain.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _imageUri = MutableStateFlow<Uri?>(null)
    val imageUri: StateFlow<Uri?> = _imageUri

    private val _latitude = MutableStateFlow<Double?>(null)
    val latitude: StateFlow<Double?> = _latitude

    private val _longitude = MutableStateFlow<Double?>(null)
    val longitude: StateFlow<Double?> = _longitude

    private val _createTaskState = MutableStateFlow<Resource<Task>?>(null)
    val createTaskState: StateFlow<Resource<Task>?> = _createTaskState

    fun createTask(title: String, description: String) {
        viewModelScope.launch {
            _createTaskState.value = Resource.Loading()
            val task = Task(
                id = 0,
                title = title,
                description = description,
                imageUrl = imageUri.value?.toString(),
                latitude = latitude.value,
                longitude = longitude.value
            )
            _createTaskState.value = taskRepository.createTask(task)
        }
    }

    fun onImageUriChange(uri: Uri?) {
        _imageUri.value = uri
    }

    fun onLocationChange(latitude: Double?, longitude: Double?) {
        _latitude.value = latitude
        _longitude.value = longitude
    }

    fun resetState() {
        _createTaskState.value = null
    }
}
