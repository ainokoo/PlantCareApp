package com.example.finalproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


val lightOptions = listOf("Low light", "Bright / indirect light", "Direct sunlight")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(
    onBack: () -> Unit,
    onSave: (String, String, Int, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var wateringDays by remember { mutableIntStateOf(7) }
    var fertilizingDays by remember { mutableIntStateOf(28) }
    var light by remember { mutableStateOf(lightOptions[1]) }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add a new plant") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Plant name") },
                isError = showError && name.isBlank(),
                supportingText = {
                    if (showError && name.isBlank()) Text("Name is required")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location (e.g. Living room)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ChipGroup(
                title = "Watering interval",
                options = listOf(3, 7, 10, 14),
                selected = wateringDays,
                label = { "$it days" },
                onSelect = { wateringDays = it }
            )

            ChipGroup(
                title = "Fertilizing interval",
                options = listOf(14, 28, 42),
                selected = fertilizingDays,
                label = { "$it days" },
                onSelect = { fertilizingDays = it }
            )

            ChipGroup(
                title = "Light needs",
                options = lightOptions,
                selected = light,
                label = { it },
                onSelect = { light = it }
            )

            Button(
                onClick = {
                    if (name.isBlank()) {
                        showError = true
                    } else {
                        onSave(name.trim(), location.trim(), wateringDays, fertilizingDays, light)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save plant")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    label = { Text(label(option)) }
                )
            }
        }
    }
}