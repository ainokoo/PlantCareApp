package com.example.finalproject

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*

@Composable
fun PlantTabs(selectedIndex: Int, onOverviewClick: () -> Unit, onHistoryClick: () -> Unit) {
    PrimaryTabRow(selectedTabIndex = selectedIndex) {
        Tab(selected = selectedIndex == 0, onClick = onOverviewClick, text = { Text("Overview") })
        Tab(selected = selectedIndex == 1, onClick = onHistoryClick, text = { Text("Care history") })
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    plant: Plant,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit,
    onLogWatering: () -> Unit,
    onLogFertilizing: () -> Unit
) {

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plant details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🌿", fontSize = 64.sp)
            }

            Text(plant.name, style = MaterialTheme.typography.headlineMedium)
            Text("${plant.location} · Added ${plant.addedDate.format(addedFormat)}")

            PlantTabs(selectedIndex = 0, onOverviewClick = {}, onHistoryClick = onHistoryClick)

            InfoCard(
                icon = Icons.Default.Notifications,
                label = "Watering interval",
                value = "Every ${plant.wateringIntervalDays} days",
                extra = "Next watering · ${plant.nextWatering?.format(dayMonthFormat) ?: "-"}"


            )
            InfoCard(
                icon = Icons.Default.DateRange,
                label = "Fertilizing interval",
                value = "Every ${plant.fertilizingIntervalDays} days",
                extra = "Next fertilizing · ${plant.nextFertilizing?.format(dayMonthFormat) ?: "-"}"
            )
            InfoCard(
                icon = Icons.Default.Info,
                label = "Light needs",
                value = plant.lightNeed,
                extra = ""
            )

            Button(
                onClick = onLogWatering,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Log watering") }


            Button(
                onClick = onLogFertilizing,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Log fertilizing") }

            TextButton(
                onClick = { addEventToCalendar(context, plant) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add to calendar")
            }
        }
    }
}



@Composable
fun InfoCard(icon: ImageVector, label: String, value: String, extra: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(value, style = MaterialTheme.typography.titleMedium)
                if (extra.isNotEmpty()) Text(extra, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}