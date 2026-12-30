3D Model Viewer

An Android application developed as part of the Android Developer L1 Technical Screening Task for Infusory Future Tech Labs Pvt. Ltd.

The application is designed to display multiple interactive 3D models on a single canvas, allowing users to independently move, resize, rotate and explore each model.

Tech Stack

- Language: Kotlin
- UI: Jetpack Compose
- 3D Library: SceneView
- Rendering Engine: Google Filament
- Model Format: GLB
- Target Minimum SDK: 24 (Android 7.0)

Features

- Single-Activity architecture.
- Loading GLB models from local assets.
- Multiple independent model containers.
- One-finger container dragging.
- Two-finger container resizing.
- Normal and interaction mode toggles.
- Individual model removal.
- Label visibility controls.

Why SceneView?

SceneView was selected because it provides a simplified interface for Google's Filament rendering engine and integrates with Jetpack Compose.

It simplifies GLB model loading, scene management, camera controls and 3D transformations without requiring direct implementation of low-level rendering operations.

ARCore is not required because the application focuses on 3D model visualization rather than augmented reality.

Implementation Approach

The application follows a lightweight, component-based architecture.

- ViewerScreen: Manages adding, displaying and removing models.
- ModelItem: Stores the model ID, name and asset path.
- ModelContainer: Manages independent container state and gestures.
- ModelRenderer: Handles 3D model loading and rendering.
- AddModelDialog: Displays the available models.

Each container maintains its own UI state, allowing models to be controlled independently.

Performance Optimizations

The current implementation uses the following approaches:

- Models are loaded on demand rather than loading all assets at application startup.
- Stable Compose keys maintain independent model instances.
- Container-specific state is maintained locally.
- Automatic model animations are disabled to avoid unnecessary animation processing.
- Models are bundled locally, eliminating network dependencies.

Further GPU and native memory optimization will be evaluated through profiling.

Technical Trade-offs

- Independent SceneView instances simplify model management but may increase GPU and memory consumption.
- Local Compose state keeps the implementation lightweight but does not persist across Activity recreation.
- SceneView reduces rendering implementation complexity but provides less low-level control than using Filament directly.

Future Improvements

- Share rendering resources between model instances.
- Implement real-time part label projection using GLB metadata.
- Optimize rendering quality for low-end devices.
- Improve gesture handling and container boundary restrictions.
- Verify native resource cleanup when models are removed.
- Profile CPU, GPU, memory usage and frame rates with five simultaneous models.

Known Limitations

- Container state is not retained across Activity recreation.
  
How to Run

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle dependencies.
4. Ensure the GLB files are available in "app/src/main/assets/models/".
5. Build and run the application on a compatible Android device.

Submission

- Signed APK: [APK download link]
- Video Walkthrough: [Video link]
