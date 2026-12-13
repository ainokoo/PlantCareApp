package com.example.finalproject.ui.theme

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finalproject.AddPlantScreen
import com.example.finalproject.CareType
import com.example.finalproject.PlantDetailScreen
import com.example.finalproject.PlantHistoryScreen
import com.example.finalproject.PlantListScreen
import com.example.finalproject.PlantViewModel

@Composable
fun PlantApp(viewModel: PlantViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = "list") {

        composable("list") {
            Scaffold { innerPadding ->
                PlantListScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::onQueryChange,
                    onFilterChange = viewModel::onFilterChange,
                    onPlantClick = { id -> navController.navigate("detail/$id") },
                    onAddClick = { navController.navigate("add") },
                    onDeleteClick = viewModel::deletePlant,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        composable(
            route = "detail/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId") ?: 0
            val plant = uiState.plants.find { it.id == plantId }
            if (plant != null) {
                PlantDetailScreen(
                    plant = plant,
                    onBack = { navController.popBackStack() },
                    onHistoryClick = { navController.navigate("history/$plantId") },
                    onLogWatering = { viewModel.logCare(plantId, CareType.WATERING) },
                    onLogFertilizing = { viewModel.logCare(plantId, CareType.FERTILIZING) }
                )
            }
        }

        composable(
            route = "history/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getInt("plantId") ?: 0
            val plant = uiState.plants.find { it.id == plantId }
            if (plant != null) {
                PlantHistoryScreen(
                    plant = plant,
                    events = uiState.events.filter { it.plantId == plantId },
                    onBack = { navController.popBackStack() },
                    onOverviewClick = { navController.popBackStack() }
                )
            }
        }

        composable("add") {
            AddPlantScreen(
                onBack = { navController.popBackStack() },
                onSave = { name, location, wateringDays, fertilizingDays, light ->
                    viewModel.addPlant(name, location, wateringDays, fertilizingDays, light)
                    navController.popBackStack()
                }
            )
        }
    }
}