package com.example.finalproject

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantHistoryScreen(
    plant: Plant,
    events: List<CareEvent>,
    onBack: () -> Unit,
    onOverviewClick: () -> Unit
) {

    var filter by remember { mutableStateOf<CareType?>(null) }

    val visibleEvents = events
        .filter { filter == null || it.type == filter }
        .sortedByDescending { it.dateTime }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Care history") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).padding(16.dp)) {
            Text(plant.name, style = MaterialTheme.typography.titleLarge)
            Text(plant.location)

            Spacer(Modifier.height(12.dp))
            PlantTabs(selectedIndex = 1, onOverviewClick = onOverviewClick, onHistoryClick = {})
            Spacer(Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LastCareInfo("Last watering", plant.lastWatered)
                    LastCareInfo("Last fertilizing", plant.lastFertilized)
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All care") })
                FilterChip(selected = filter == CareType.WATERING, onClick = { filter = CareType.WATERING }, label = { Text("Watering") })
                FilterChip(selected = filter == CareType.FERTILIZING, onClick = { filter = CareType.FERTILIZING }, label = { Text("Fertilizing") })
            }

            if (visibleEvents.isEmpty()) {
                Text("No care logged yet", modifier = Modifier.padding(top = 16.dp))
            } else {
                LazyColumn {
                    items(visibleEvents, key = { it.id }) { event ->
                        CareEventRow(event)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun LastCareInfo(label: String, date: LocalDate?) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(date?.format(fullDateFormat) ?: "-", style = MaterialTheme.typography.titleMedium)
        val daysAgo = date?.let { ChronoUnit.DAYS.between(it, LocalDate.now()) }
        Text(
            when {
                daysAgo == null -> "Never"
                daysAgo == 0L -> "Today"
                else -> "$daysAgo days ago"
            }
        )
    }
}

@Composable
fun CareEventRow(event: CareEvent) {
    ListItem(
        headlineContent = {
            Text(
                when (event.type) {
                    CareType.WATERING -> "Watered"
                    CareType.FERTILIZING -> "Fertilized"
                }
            )
        },
        supportingContent = { Text(event.dateTime.format(eventFormat)) },
        trailingContent = { Icon(Icons.Default.Check, contentDescription = null) }
    )
}