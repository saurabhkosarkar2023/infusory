# Infosury App

Android app that loads and displays 3D models (.glb) using Jetpack Compose.

## 3D Library

Uses **Sceneview** (v2.3.0), a Compose-native wrapper around Google's **Filament** renderer. Chosen because:
- First-class Jetpack Compose integration (no View interop quirks)
- Filament provides a PBR-ready, physically based renderer with good Android GPU support
- Supports asset loading directly from `assets/models/`

## Performance Optimizations

- **Rendering quality**: HDR color buffer set to `MEDIUM` quality
- **Anti-aliasing**: FXAA enabled (cheap, effective), MSAA disabled
- **Post-processing**: Bloom, ambient occlusion, and dynamic resolution all disabled
- **Shadow mapping**: Disabled
- **Tone mapping**: Filmic tone mapper to avoid color clipping
- **Container clipping**: Each model viewport is clipped with `RoundedCornerShape`, limiting overdraw
- **Lazy layout**: Model list uses `LazyRow`/`LazyColumn` to avoid composing off-screen items

## Trade-offs

- Removed Sketchfab download functionality to keep the app self-contained and avoid dependency on network/API keys
- Excluded `.glb` models with `KHR_materials_transmission` (glass/refraction) to avoid a Filament GPU driver crash on Adreno devices
- Camera auto-fits model to viewport (no initial zoom control), which can make models appear too close depending on their geometry
- Portrait and landscape layouts have independent model control panels for better ergonomics

## Future Improvements

- Add custom camera manipulator with adjustable initial zoom/distance
- Support drag-and-drop model import from file explorer
- Add environment map selection (current IBL is a neutral KTX)
- Provide a Vulkan backend fallback for devices with broken OpenGL drivers
- Allow multi-selection and batch operations on active models

## Known Bugs & Limitations

- **separableGaussianBlur crash**: Filament's blur shader fails to compile on some Qualcomm Adreno GPUs (Samsung S23 Ultra, Meizu 20, etc.) when a model uses screen-space refraction (`KHR_materials_transmission`). Workaround: avoid such models, or switch to Vulkan backend.
- **Models appear zoomed in**: The default camera position (`(0,0,1)`) is very close to the origin, causing models to fill the viewport. No runtime camera distance adjustment is exposed.
- **Min SDK 24**: Requires Android 7.0+ for Filament compatibility.
