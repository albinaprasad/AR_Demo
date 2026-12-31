# 3D Model Viewer

[Download the signed APK (v1.0)](https://github.com/albinaprasad/AR_Demo/releases/download/v1.0/AR-Demo-v1.0.apk) · [Watch the Loom walkthrough](https://www.loom.com/share/9330f3181ff04acb8e685e5ba6038308) · [View the GitHub release](https://github.com/albinaprasad/AR_Demo/releases/tag/v1.0)

Built for the Android Developer L1 screening task at Infusory Future Tech Labs Pvt. Ltd. The app displays multiple interactive 3D models on one screen and runs on Android 7.0 (API 24) or newer.

## Using the viewer

Tap **Add model** to choose Bulb, Fiagena, Lungs, Microscope or solarsystem. All five GLB files are bundled with the app. You can add multiple copies of the same model and control each card independently.

| Gesture | Normal mode | Interaction mode |
| --- | --- | --- |
| Drag with one finger | Move the card | Rotate the model |
| Pinch with two fingers | Resize the card | Zoom the model |

Tap the **rotate** icon to switch modes. The **label** icon shows or hides part names, which start hidden. Tap **×** to close a card.

## Implementation

The app uses Kotlin and Jetpack Compose in a single Activity. SceneView provides a Compose interface to Google Filament for loading GLB files, transforming 3D models and projecting points onto the screen. The viewer works offline without ARCore.

- `ArDisplayScreen` manages the open cards. Each `ArItem` has a unique ID so closing a card preserves the other cards' state.
- `ModelCard` handles gestures and keeps position, size, rotation, zoom and label visibility separate for each card.
- `ModelRenderer` loads the selected model and applies rotation and scale to its parent node.
- `PartLabels.kt` reads names from `extras.prop`. On each rendered frame, it gets each part's world position from Filament and uses `worldToScreen()` to locate it on the card. A Compose Canvas draws the names and connector lines.

## Performance and trade-offs

Models load on demand. Each card reuses its rendering resources across recompositions, reads label metadata once per model instance and disables automatic animation playback.

Each card has its own SceneView and rendering engine. This simplifies independent controls but can increase GPU and memory use as more cards open. The app also projects label positions while labels are hidden so they can appear immediately when a stationary model is labelled.

### Performance testing

**Target:** Maintain at least 30 FPS while moving, rotating and zooming with five models open on a phone with 2–3 GB of RAM. This target has not yet been verified.

| Test detail | Status |
| --- | --- |
| Phone model, RAM and Android version | Pending |
| Frame rate and memory usage with five models | Pending |
| Profiling tool and measurement method | Pending |

The planned test is to open all five models in the release build, record frame timing with Perfetto during gestures, and compare memory use before loading, with five cards open and after closing them.

## Known limitations and next steps

- Recreating the Activity resets the workspace.
- The solar system file includes a “Bronchial tree” entry. Version 1.0 filters that label from the display and leaves the GLB file unchanged.
- Future work includes keeping cards within screen bounds, evaluating shared rendering resources and checking native memory cleanup when cards close.

## Build from source

1. Open the repository in Android Studio with Android SDK Platform 37.1 installed.
2. Sync Gradle and select the `app` module.
3. Run on a compatible Android device. The five models are in `app/src/main/assets/models/`.
