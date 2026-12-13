package com.example.finalproject

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

enum class PlantFilter { ALL, NEEDS_WATER, NEEDS_FERTILIZER }

data class PlantUiState(
    val plants: List<Plant> = emptyList(),
    val events: List<CareEvent> = emptyList(),
    val query: String = "",
    val filter: PlantFilter = PlantFilter.ALL,
) {
    val needsWater: List<Plant>
        get() = plants.filter { (it.daysUntilWatering() ?: 0L) <= 0L }

    val needsFertilize: List<Plant>
        get() = plants.filter { (it.daysUntilFertilizing() ?: 0L) <= 0L }
    val visiblePlants: List<Plant>
        get() = plants
            .filter { it.name.contains(query, ignoreCase = true) }
            .filter {
                when (filter) {
                    PlantFilter.ALL -> true
                    PlantFilter.NEEDS_WATER -> it in needsWater
                    PlantFilter.NEEDS_FERTILIZER -> it in needsFertilize
                }
            }
}

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = PlantDatabase.getDatabase(application).plantDao()

    private val _uiState = MutableStateFlow(PlantUiState())
    val uiState: StateFlow<PlantUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dao.getPlants().collect { plants ->
                _uiState.update { it.copy(plants = plants) }
            }
        }
        viewModelScope.launch {
            dao.getEvents().collect { events ->
                _uiState.update { it.copy(events = events) }
            }
        }
    }

    fun addPlant(
        name: String,
        location: String,
        wateringDays: Int,
        fertilizingDays: Int,
        light: String
    ) {
        viewModelScope.launch {
            dao.insertPlant(
                Plant(
                    name = name,
                    location = location,
                    wateringIntervalDays = wateringDays,
                    fertilizingIntervalDays = fertilizingDays,
                    lightNeed = light,
                    addedDate = LocalDate.now(),
                    lastWatered = null,
                    lastFertilized = null
                )
            )
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onFilterChange(filter: PlantFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun logCare(plantId: Int, type: CareType) {
        val plant = _uiState.value.plants.find { it.id == plantId } ?: return
        val now = LocalDateTime.now()
        val updated = when (type) {
            CareType.WATERING -> plant.copy(lastWatered = now.toLocalDate())
            CareType.FERTILIZING -> plant.copy(lastFertilized = now.toLocalDate())
        }
        viewModelScope.launch {
            dao.updatePlant(updated)
            dao.insertEvent(CareEvent(plantId = plantId, type = type, dateTime = now))
        }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch {
            dao.deletePlant(plant)
        }
    }
}