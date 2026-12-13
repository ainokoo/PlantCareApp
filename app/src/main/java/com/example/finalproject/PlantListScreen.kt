package com.example.finalproject

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun PlantListScreen(
    uiState: PlantUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (PlantFilter) -> Unit,
    onPlantClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onDeleteClick: (Plant) -> Unit,
    modifier: Modifier = Modifier
) {
    val plants = uiState.plants
    val needsWater = uiState.needsWater
    val needsFertilizer = uiState.needsFertilize
    val visiblePlants = uiState.visiblePlants

    Column(modifier = modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("My plants", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add a new plant")
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search your plants") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.filter == PlantFilter.ALL,
                onClick = { onFilterChange(PlantFilter.ALL) },
                label = { Text("All · ${plants.size}") }
            )
            FilterChip(
                selected = uiState.filter == PlantFilter.NEEDS_WATER,
                onClick = { onFilterChange(PlantFilter.NEEDS_WATER) },
                label = { Text("Needs water · ${needsWater.size}") }
            )
            FilterChip(
                selected = uiState.filter == PlantFilter.NEEDS_FERTILIZER,
                onClick = { onFilterChange(PlantFilter.NEEDS_FERTILIZER) },
                label = { Text("Needs fertilizer · ${needsFertilizer.size}") }
            )
        }

        if (needsWater.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("${needsWater.size} plants are ready for a drink today.")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Your collection", style = MaterialTheme.typography.titleMedium)
            Text("${visiblePlants.size} plants")
        }

        if (visiblePlants.isEmpty()) {
            Text(
                if (plants.isEmpty()) "No plants yet. Add your first plant!" else "No plants found",
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn {
                items(visiblePlants, key = { it.id }) { plant ->
                    PlantRow(
                        plant = plant,
                        onClick = { onPlantClick(plant.id) },
                        onDelete = { onDeleteClick(plant) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}


@Composable
fun PlantRow(plant: Plant, onClick: () -> Unit, onDelete: () -> Unit)  {
    ListItem(
        leadingContent = { Text("🌿", style = MaterialTheme.typography.headlineMedium) },
        headlineContent = { Text(plant.name) },
        supportingContent = {
            Text("${plant.location} · ${wateringText(plant.daysUntilWatering())} · ${fertilizingText(plant.daysUntilFertilizing())}")
        },
        trailingContent = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete ${plant.name}")
            }
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}