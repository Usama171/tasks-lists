package com.ghostapps.demo_task.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ghostapps.demo_task.data.preferences.ThemePreferences
import com.ghostapps.demo_task.ui.createtask.CreateTaskScreen
import com.ghostapps.demo_task.ui.taskdetail.TaskDetailScreen
import com.ghostapps.demo_task.ui.tasklist.TaskListScreen

@Composable
fun NavGraph(themePreferences: ThemePreferences) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.TaskList.route) {
        composable(Screen.TaskList.route) {
            TaskListScreen(navController = navController, themePreferences = themePreferences)
        }
        composable(
            route = "${Screen.TaskDetail.route}/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) {
            TaskDetailScreen(navController = navController)
        }
        composable(Screen.CreateTask.route) {
            CreateTaskScreen(navController = navController)
        }
    }
}
