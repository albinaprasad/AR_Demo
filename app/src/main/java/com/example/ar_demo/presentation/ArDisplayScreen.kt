package com.example.ar_demo.presentation


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ar_demo.data.ArItem
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArDisplayScreen() {

    val models = remember {
        mutableStateListOf<ArItem>()
    }

    var nextId by remember {
        mutableIntStateOf(0)
    }

    var showDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("3D Model Viewer")
                }
            )
        },

        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text("Add model")
                }
            )
        }

    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    MaterialTheme.colorScheme.background
                )
        ) {

            if (models.isEmpty()) {
                Text(
                    text = "Add a model to get started",
                    modifier = Modifier.align(
                        Alignment.Center
                    ),
                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }

            models.forEach { model ->

                key(model.id) {

                    ModelContainer(
                        model = model,
                        onClose = {
                            models.remove(model)
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {

        AddModelDialog(
            onDismiss = {
                showDialog = false
            },

            onModelSelected = { name, path ->

                models.add(
                    ArItem(
                        id = nextId++,
                        name = name,
                        path = path
                    )
                )

                showDialog = false
            }
        )
    }
}


@Composable
fun AddModelDialog(
    onDismiss: () -> Unit,
    onModelSelected: (String, String) -> Unit
) {

    val models = listOf(
        "Bulb " to "models/Bulb.glb",
        "Fiagena" to "models/Fiagena.glb",
        "Lungs" to "models/Lungs.glb",
        "Microscope" to "models/Microscope.glb",
        "solarsystem" to "models/solarsystem.glb"
    )

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Add model")
        },

        text = {
            Column {

                models.forEach { (name, path) ->

                    ListItem(
                        headlineContent = {
                            Text(name)
                        },

                        leadingContent = {
                            Icon(
                                Icons.Default.ViewInAr,
                                contentDescription = null
                            )
                        },

                        modifier = Modifier.clickable {
                            onModelSelected(name, path)
                        }
                    )
                }
            }
        },

        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ModelContainer(
    model: ArItem,
    onClose: () -> Unit
) {

    val density = LocalDensity.current

    var position by remember {
        mutableStateOf(
            with(density) {
                val offset = (model.id % 5 * 20).dp.toPx()
                Offset(offset, offset)
            }
        )
    }

    var size by remember {
        mutableFloatStateOf(220f)
    }

    var isInteractionMode by remember {
        mutableStateOf(false)
    }

    var showLabels by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier
            .offset {
                IntOffset(
                    position.x.roundToInt(),
                    position.y.roundToInt()
                )
            }
            .size(size.dp),

        shape = RoundedCornerShape(12.dp),

        border = BorderStroke(
            width = 1.dp,
            color = if (isInteractionMode) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )

    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // Model toolbar

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = model.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )

                // Interaction button

                IconButton(
                    onClick = {
                        isInteractionMode = !isInteractionMode
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Filled.RotateRight,
                        contentDescription = "Interaction mode",
                        tint = if (isInteractionMode) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                // Label button

                IconButton(
                    onClick = {
                        showLabels = !showLabels
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Filled.Label,
                        contentDescription = "Toggle labels",
                        tint = if (showLabels) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                // Close button

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close model"
                    )
                }
            }

            HorizontalDivider()

            // Model display area

            // Model display area

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                contentAlignment = Alignment.Center
            ) {

                // Actual 3D model

                ModelRenderer(
                    assetPath = model.path
                )

                // Container gesture layer

                if (!isInteractionMode) {

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .pointerInput(Unit) {

                                awaitEachGesture {

                                    awaitFirstDown(
                                        requireUnconsumed = false
                                    ).consume()

                                    do {

                                        val event = awaitPointerEvent()

                                        val pointerCount =
                                            event.changes.count {
                                                it.pressed
                                            }

                                        if (pointerCount == 1 &&
                                            event.changes.size == 1
                                        ) {

                                            // Move container

                                            position += event.calculatePan()

                                        } else if (pointerCount >= 2) {

                                            // Resize container

                                            val zoom = event.calculateZoom()

                                            size = (size * zoom)
                                                .coerceIn(200f, 400f)
                                        }

                                        event.changes.forEach {
                                            it.consume()
                                        }

                                    } while (
                                        event.changes.any { it.pressed }
                                    )
                                }
                            }
                    )
                }

                // Temporary label

                if (showLabels) {

                    Text(
                        text = model.name,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
