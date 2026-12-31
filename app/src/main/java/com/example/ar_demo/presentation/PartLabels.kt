package com.example.ar_demo.presentation

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.filament.Engine
import com.google.android.filament.View
import com.google.android.filament.gltfio.FilamentInstance
import io.github.sceneview.math.Position
import io.github.sceneview.utils.worldToScreen
import org.json.JSONObject

data class ModelPart(val entity: Int, val name: String)
data class ScreenLabel(val name: String, val point: Offset)

fun readParts(model: FilamentInstance, assetPath: String): List<ModelPart> {
    val parts = mutableListOf<ModelPart>()
    for (entity in model.entities) {
        val extras = model.asset.getExtras(entity) ?: continue
        val name = runCatching { JSONObject(extras).optString("prop") }.getOrNull() ?: continue
        if (assetPath == "models/solarsystem.glb" && name == "Bronchial tree") continue
        if (name.isNotBlank()) parts.add(ModelPart(entity, name))
    }
    return parts
}

// Convert each part's 3D position into a point on the card.
fun locateParts(engine: Engine, view: View, parts: List<ModelPart>): List<ScreenLabel> {
    val labels = mutableListOf<ScreenLabel>()
    val transforms = engine.transformManager
    val matrix = FloatArray(16)
    for (part in parts) {
        val handle = transforms.getInstance(part.entity)
        if (handle == 0) continue

        transforms.getWorldTransform(handle, matrix)
        val position = Position(matrix[12], matrix[13], matrix[14])
        val point = view.worldToScreen(position) ?: continue
        labels.add(ScreenLabel(part.name, Offset(point.x, point.y)))
    }
    return labels
}

@Composable
fun PartLabels(labels: List<ScreenLabel>) {
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }
    Canvas(Modifier.fillMaxSize()) {
        val padding = 3.dp.toPx()
        paint.textSize = 11.sp.toPx()
        val height = paint.descent() - paint.ascent() + 2 * padding

        // Split the names between the two edges to keep nearby parts readable.
        val bounds = size.toRect()
        val visible = labels.filter { it.point in bounds }.sortedBy { it.point.x }
        val middle = (visible.size + 1) / 2
        val columns = listOf(visible.take(middle), visible.drop(middle))

        for ((side, column) in columns.withIndex()) {
            for ((row, label) in column.sortedBy { it.point.y }.withIndex()) {
                val y = size.height * (row + 0.5f) / column.size
                val textWidth = paint.measureText(label.name)
                val width = minOf(textWidth + 2 * padding, size.width * 0.48f)
                val left = if (side == 0) padding else size.width - width - padding
                val edge = if (side == 0) left + width else left

                drawLine(Color.Yellow, label.point, Offset(edge, y), 1.dp.toPx())
                drawCircle(Color.Yellow, 2.dp.toPx(), label.point)
                val canvas = drawContext.canvas.nativeCanvas
                paint.color = android.graphics.Color.BLACK
                canvas.drawRoundRect(left, y - height / 2, left + width, y + height / 2, padding, padding, paint)
                paint.color = android.graphics.Color.WHITE
                val baseline = y - (paint.ascent() + paint.descent()) / 2
                // Fit long names inside their half of the card.
                paint.textScaleX = (width - 2 * padding) / textWidth
                canvas.drawText(label.name, left + padding, baseline, paint)
                paint.textScaleX = 1f
            }
        }
    }
}
