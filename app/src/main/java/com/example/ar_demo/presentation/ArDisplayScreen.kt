package com.example.ar_demo.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ar_demo.data.ArItem
import com.example.ar_demo.data.modelNames

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArDisplayScreen() {
    val models = remember { mutableStateListOf<ArItem>() }
    var nextId by remember { mutableIntStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("3D Model Viewer") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add model") }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (models.isEmpty()) {
                Text("Add a model to get started", Modifier.align(Alignment.Center))
            }

            for (model in models) {
                // Keep each card's position and controls when another card closes.
                key(model.id) {
                    ModelCard(model, onClose = { models.remove(model) })
                }
            }
        }
    }

    if (showDialog) {
        AddModelDialog(
            onSelect = { name ->
                models.add(ArItem(nextId++, name))
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun AddModelDialog(onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add model") },
        text = {
            Column {
                for (name in modelNames) {
                    TextButton(onClick = { onSelect(name) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.ViewInAr, contentDescription = null)
                        Text("  $name", Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
