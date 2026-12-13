# Modpack Fixes (NeoForge 1.21.1)

Lightweight bug-fix and interoperability patch mod for NeoForge 1.21.1. Every patch is gated via `IMixinConfigPlugin` / `ModList` so it only activates when the relevant mod(s) are installed.

## Included Fixes

1. **Frostiful `LivingEntityComponents$SyncHandler` packet corruption** (`FrostifulLivingEntitySyncMixin`)
   - **Bug:** In Frostiful `2.4.0+1.21.1-neoforge`, `LivingEntityComponents$SyncHandler#write` calls `buf.writeLong((long) attachment.getSkateFlags())` (8 bytes) while `#read` calls `buf.readByte()` (1 byte). Because NeoForge's `SyncAttachmentsPayload` packs synced attachments back-to-back without per-attachment framing, the 7 unread bytes corrupt subsequent synced attachments and cause `Network Protocol Error` disconnects (e.g. `ArrayIndexOutOfBoundsException` when decoding `supplementaries:slimed_data`).
   - **Fix:** Redirects `RegistryFriendlyByteBuf#writeLong` to `buf.writeByte((int) value)`.

2. **Frostiful non-living entity `MobCategory` bug** (`FrostifulEntityTypesMixin`)
   - **Bug:** `frostiful:glacial_arrow` is registered as `MobCategory.CREATURE` and `frostiful:freezing_wind` as `MobCategory.AMBIENT` instead of `MobCategory.MISC`, triggering `Entity ... has no attributes` validation errors and misclassifying non-living entities.
   - **Fix:** Redirects both category lookups in `FEntityTypes.<clinit>` to `MobCategory.MISC`.

3. **Scorchful × Amendments / NeoForge `PoiTypeExtender` conflict** (`ScorchfulPointsOfInterestMixin` + `ScorchfulPoiFix`)
   - **Bug:** Scorchful's `SPointsOfInterest#initialize` replaces `PoiTypes.LEATHERWORKER`'s `matchingStates` set via accessor mixin with an `ImmutableSet`, destroying NeoForge's `PoiStateSet` wrapper and causing `PoiTypeExtender` to reject `ExtendPoiTypesEvent` extensions from other mods (breaking `amendments:liquid_cauldron` and `amendments:dye_cauldron` as Leatherworker POIs).
   - **Fix:** Cancels Scorchful's manual `matchingStates` replacement and registers `SPointsOfInterest.SAND_CAULDRONS` through NeoForge's `ExtendPoiTypesEvent` instead.

4. **Exposure × KubeJS camera capture render target conflict** (`ExposureKubeJSCompatMixin`)
   - **Bug:** Exposure's KubeJS compat mixin targets the old class name `KubeJSGameClientEventHandler`, which was renamed to `KubeJSClientEventHandler` in KubeJS `2101.7.x`. Because KubeJS binds the main `RenderTarget` during `AFTER_SKY`, Exposure's offscreen camera capture breaks when KubeJS is installed.
   - **Fix:** Rebinds `BackgroundScreenshotCaptureTask.getRenderTarget()` at the end of `KubeJSClientEventHandler#worldRender` when a capture is active.

## Building

```bash
./gradlew build
```

The built jar is output to `build/libs/modpack_fixes-1.21.1-1.0.0.jar`.
