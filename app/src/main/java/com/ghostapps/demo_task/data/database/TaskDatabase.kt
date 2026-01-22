package com.ghostapps.demo_task.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ghostapps.demo_task.domain.model.Task

@Database(
    entities = [Task::class],
    version = 1
)
abstract class TaskDatabase : RoomDatabase() {
    abstract val taskDao: TaskDao
}
