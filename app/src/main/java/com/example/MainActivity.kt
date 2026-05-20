package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.DashboardScreen
import com.example.ui.EditorScreen
import com.example.ui.QuizPlayScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.LessonPlanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val sharedViewModel: LessonPlanViewModel = viewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard"
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = sharedViewModel,
                                onNavigateToEdit = { planId ->
                                    navController.navigate("edit_plan/$planId")
                                },
                                onNavigateToPlayQuiz = { planId ->
                                    navController.navigate("play_quiz/$planId")
                                }
                            )
                        }

                        composable(
                            route = "edit_plan/{planId}",
                            arguments = listOf(navArgument("planId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val planId = backStackEntry.arguments?.getInt("planId") ?: 0
                            EditorScreen(
                                viewModel = sharedViewModel,
                                planId = planId,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(
                            route = "play_quiz/{planId}",
                            arguments = listOf(navArgument("planId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val planId = backStackEntry.arguments?.getInt("planId") ?: 0
                            QuizPlayScreen(
                                viewModel = sharedViewModel,
                                planId = planId,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
