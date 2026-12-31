package com.example.ar_demo.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.example.ar_demo.data.ArItem

@Composable
fun ModelCard(model: ArItem, onClose: () -> Unit) {
    // Stagger new cards so they don't completely cover one another.
    val start = with(LocalDensity.current) { (model.id % 5 * 20).dp.toPx() }
    var position by remember { mutableStateOf(Offset(start, start)) }
    var size by remember { mutableFloatStateOf(220f) }
    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var rotateMode by remember { mutableStateOf(false) }
    var showLabels by remember { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.offset { position.round() }.size(size.dp),
        border = BorderStroke(1.dp, if (rotateMode) colors.primary else colors.outlineVariant)
    ) {
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(model.name, Modifier.weight(1f), maxLines = 1, style = MaterialTheme.typography.labelMedium)
            IconToggleButton(rotateMode, { rotateMode = it }, Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.RotateRight, "Interaction mode")
            }
            IconToggleButton(showLabels, { showLabels = it }, Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.Label, "Toggle labels")
            }
            IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Close, "Close model")
            }
        }
        HorizontalDivider()

        Box(Modifier.fillMaxSize()) {
            ModelRenderer(model.path, rotationX, rotationY, zoom, showLabels)

            Box(Modifier.matchParentSize().pointerInput(rotateMode) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false).consume()
                    do {
                        val event = awaitPointerEvent()
                        val fingers = event.changes.count { it.pressed }

                        if (fingers == 1 && event.changes.size == 1) {
                            val drag = event.calculatePan()
                            if (rotateMode) {
                                rotationX += drag.y * 0.5f
                                rotationY += drag.x * 0.5f
                            } else {
                                position += drag
                            }
                        }

                        if (fingers == 2) {
                            val pinch = event.calculateZoom()
                            if (rotateMode) {
                                zoom = (zoom * pinch).coerceIn(0.5f, 3f)
                            } else {
                                size = (size * pinch).coerceIn(200f, 400f)
                            }
                        }
                        event.changes.forEach { it.consume() }
                    } while (fingers > 0)
                }
            })
        }
    }
}
