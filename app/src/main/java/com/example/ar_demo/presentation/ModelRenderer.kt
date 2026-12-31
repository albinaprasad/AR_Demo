package com.example.ar_demo.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import io.github.sceneview.*
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import java.util.Collections.emptyList

@Composable
fun ModelRenderer(
    assetPath: String,
    rotationX: Float,
    rotationY: Float,
    zoom: Float,
    showLabels: Boolean
) {
    val engine = rememberEngine()
    val view = rememberView(engine)
    val loader = rememberModelLoader(engine)
    val model = rememberModelInstance(loader, assetPath)

    val parts = remember(model) {
        if (model == null) emptyList() else readParts(model, assetPath)
    }
    var labels by remember(model) { mutableStateOf(emptyList<ScreenLabel>()) }

    Box(Modifier.fillMaxSize().clipToBounds()) {
        SceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            view = view,
            modelLoader = loader,
            surfaceType = SurfaceType.TextureSurface,
            cameraManipulator = null,
            onFrame = {
                labels = locateParts(engine, view, parts)
            }
        ) {
            if (model != null) {
                Node(rotation = Rotation(rotationX, rotationY, 0f), scale = Scale(zoom)) {
                    ModelNode(modelInstance = model, scaleToUnits = 1f, autoAnimate = false)
                }
            }
        }

        if (showLabels) {
            PartLabels(labels)
        }
    }
}
