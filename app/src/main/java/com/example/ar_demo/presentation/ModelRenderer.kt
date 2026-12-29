package com.example.ar_demo.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.sceneview.SceneView
import io.github.sceneview.rememberModelInstance

@Composable
fun ModelRenderer(
    assetPath: String
) {

    SceneView(
        modifier = Modifier.fillMaxSize()
    ) {

        val modelInstance = rememberModelInstance(
            modelLoader,
            assetPath
        )

        modelInstance?.let {

            ModelNode(
                modelInstance = it,
                scaleToUnits = 1.0f,
                autoAnimate = false
            )
        }
    }
}