package com.ghostapps.demo_task.ui.navigation

sealed class Screen(val route: String) {
    object TaskList : Screen("task_list")
    object TaskDetail : Screen("task_detail")
    object CreateTask : Screen("create_task")
}
