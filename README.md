# Google Photos Unlimited (Framework Mod)

Minimal Java-to-DEX implementation for patching `framework.jar` directly to grant Google Photos unlimited original-quality backup by spoofing a 2016 Pixel XL (`marlin`) and Pixel system features inside `com.google.android.apps.photos`.

## Build `classes.dex`

```sh
./gradlew assembleRelease
```

The minified DEX output is copied to `out/classes.dex`.

## Integrate into `/framework/`

1. Disassemble `out/classes.dex` to Smali:
   ```sh
   baksmali d out/classes.dex -o framework/smali_classes6
   ```
   *(Or use `smali_classes7` if preferred; omit any `R*.smali` / `BuildConfig.smali` if generated.)*
2. Keep the framework hooks in:
   - `framework/smali/android/app/ActivityThread.smali` (`handleBindApplication` -> `PixelXLSpoof.init(String)`)
   - `framework/smali/android/app/ApplicationPackageManager.smali` (`hasSystemFeature(String, int)` -> `PixelXLSpoof.shouldSpoofFeature(String)`)
   - `framework/smali_classes3/android/os/Build.smali` & `Build$VERSION.smali` (`final` removed from spoofed static fields)
3. Recompile `framework/` back into `framework.jar`.

## Toggle via `build.prop` / `setprop`

Enabled by default (`true`). To disable without removing the patch, set in `build.prop` (or via `setprop` and restart Google Photos):

```properties
persist.sys.unlimitedphotos.spoof=false
```
