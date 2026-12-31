# Modpack Fixes (NeoForge 1.21.1)

Lightweight bug-fix and interoperability patch mod for NeoForge 1.21.1. Every patch is gated via `IMixinConfigPlugin` / `ModList` so it only activates when the relevant mod(s) are installed.

## Included Fixes

1. **Frostiful `LivingEntityComponents$SyncHandler` packet corruption** (`FrostifulLivingEntitySyncMixin`)
   - **Bug:** In Frostiful `2.4.0+1.21.1-neoforge`, `LivingEntityComponents$SyncHandler#write` calls `buf.writeLong((long) attachment.getSkateFlags())` (8 bytes) while `#read` calls `buf.readByte()` (1 byte). Because NeoForge's `SyncAttachmentsPayload` packs synced attachments back-to-back without per-attachment framing, the 7 unread bytes corrupt subsequent synced attachments and cause `Network Protocol Error` disconnects (e.g. `ArrayIndexOutOfBoundsException` when decoding `supplementaries:slimed_data`).
   - **Fix:** Wraps `RegistryFriendlyByteBuf#writeLong` to call `buf.writeByte((int) value)`.

2. **Frostiful non-living entity `MobCategory` bug** (`FrostifulEntityTypesMixin`)
   - **Bug:** `frostiful:glacial_arrow` is registered as `MobCategory.CREATURE` and `frostiful:freezing_wind` as `MobCategory.AMBIENT` instead of `MobCategory.MISC`, triggering `Entity ... has no attributes` validation errors and misclassifying non-living entities.
   - **Fix:** Redirects both category lookups in `FEntityTypes.<clinit>` to `MobCategory.MISC`.

3. **Scorchful × Amendments / NeoForge `PoiTypeExtender` conflict** (`ScorchfulPointsOfInterestMixin` + `ScorchfulPoiFix`)
   - **Bug:** Scorchful's `SPointsOfInterest#initialize` replaces `PoiTypes.LEATHERWORKER`'s `matchingStates` set via accessor mixin with an `ImmutableSet`, destroying NeoForge's `PoiStateSet` wrapper and causing `PoiTypeExtender` to reject `ExtendPoiTypesEvent` extensions from other mods (breaking `amendments:liquid_cauldron` and `amendments:dye_cauldron` as Leatherworker POIs).
   - **Fix:** Cancels Scorchful's manual `matchingStates` replacement and registers `SPointsOfInterest.SAND_CAULDRONS` through NeoForge's `ExtendPoiTypesEvent` instead.

4. **Exposure × KubeJS camera capture render target conflict** (`ExposureKubeJSCompatMixin` + `ExposureCompatHelper`)
   - **Bug:** Exposure's KubeJS compat mixin targets the old class name `KubeJSGameClientEventHandler`, which was renamed to `KubeJSClientEventHandler` in KubeJS `2101.7.x`. Because KubeJS binds the main `RenderTarget` during `AFTER_SKY`, Exposure's offscreen camera capture breaks when KubeJS is installed.
   - **Fix:** Rebinds `BackgroundScreenshotCaptureTask.getRenderTarget()` at the end of `KubeJSClientEventHandler#worldRender` when a capture is active.

5. **Farmer's Spell 'n Spell Book UTF-8 BOM advancement JSON failures** (`JsonBomStripMixin`)
   - **Bug:** Farmer's Spell 'n Spell Book `1.0.7.1` ships 19 of 20 advancement JSON files (including `root.json`) with a leading UTF-8 BOM (`U+FEFF`), which `SimpleJsonResourceReloadListener#scanDirectory` rejects via strict `GsonHelper.fromJson`, spamming 19 reload parse errors and breaking the advancement tree.
   - **Fix:** Wraps `Resource#openAsReader()` in `SimpleJsonResourceReloadListener#scanDirectory` to strip a leading `U+FEFF` if present. `mark`/`reset` is only used on a plain `BufferedReader`; any other reader (e.g. Flerovium `1.2.1`'s `RetainedUtf8BufferedReader`, which overrides `read` but not `mark`/`reset`) gets its first character pushed back via `PushbackFirstCharReader`. Before this, the two together dropped the opening `{` of every JSON file, so the first resource reload failed (`Not a JSON object: "id"`) and the game hung at 99% on the vanilla loading screen.

6. **Apothic Combat missing Two-Handed tooltip & unscaled `%` reach modifiers** (`ApothicCombatTooltipMixin` + `ApothicCombatHelper`)
   - **Bug:** Apothic Combat `1.2.1` cancels Better Combat's `WeaponAttributeTooltip#modifyTooltip` at `HEAD`, inadvertently dropping the `"Two-Handed"` tooltip line. Additionally, `TooltipHandler#createModifierComponents` formats `ADD_MULTIPLIED_BASE`/`ADD_MULTIPLIED_TOTAL` reach modifiers without multiplying by `100` (displaying `+0.1%` instead of `+10%`).
   - **Fix:** Restores Better Combat's `"Two-Handed"` tooltip line via cached `MethodHandle` lookups when missing, and scales non-`ADD_VALUE` reach modifier amounts by `100` before formatting.

7. **Accessories × Sodium `0.8.14+` `AbstractMethodError` (`sodium$push`) breaking GUI/HUD rendering** (`AccessoriesSodiumVertexWriterMixin`)
   - **Bug:** Accessories `1.1.0-beta.54` mixes Sodium's `VertexBufferWriter` interface into `MPOATVConstructingVertexConsumer` using the old Sodium `0.6–0.8.12` method name `push`, while Sodium `0.8.14+` (including `0.8.15`) renamed the interface method to `sodium$push`. Rendering any 3D accessory preview inside the inventory or Accessories screen triggers `AbstractMethodError: sodium$push`, aborting rendering mid-frame and leaving GUI and HUD rendering broken.
   - **Fix:** Supplies `sodium$push(MemoryStack, long, int, VertexFormat)` on `MPOATVConstructingVertexConsumer` (reading vertex positions via `MemoryUtil` and forwarding them to `addVertex`). Gated via ASM class-header inspection in `ModpackFixesMixinPlugin` so it only applies when Sodium declares `sodium$push`, Accessories still lacks it, and the standalone `accessories_sodium_fix` mod is not installed.

8. **Accessories × Apothic Attributes overlapping inventory buttons** (`AccessoriesInventoryButtonMixin`)
   - **Bug:** Accessories (bundled with The Aether) adds its own button to the survival and creative inventories with no config option to turn it off. It overlaps Apothic Attributes' button in its default position and duplicates The Aether's accessories button.
   - **Fix:** Cancels `AccessoriesClient#initLayer`, which only registers that button. The Accessories keybind and The Aether's own button still work. Only applies when both Accessories and The Aether are installed.

9. **VanillaBackport locator bar markers hidden behind the HUD** (`VanillaBackportLocatorBarMixin` + `LocatorBarLayer`)
   - **Bug:** VanillaBackport `1.2.2` draws the locator bar background in the experience bar layer, but its waypoint markers from `RenderGuiEvent.Post`, where the pose is back at `z=0`, behind every HUD layer. The bar hides the coloured middle of each marker and only slivers of its black outline show. The markers also stay visible while the HUD is hidden with F1. Reported upstream as [#531](https://github.com/ItsBlackGear/VanillaBackport/issues/531).
   - **Fix:** Cancels `LocatorBarRenderer#bootstrap` (which only registers those listeners) and draws the markers from a GUI layer registered above `EXPERIENCE_LEVEL`, matching the 1.21.6 draw order, and only while the HUD is visible. Skipped if a future VanillaBackport version removes any of the renderer methods it relies on.

10. **Aether's Delight holystone stove ticking crash** (`AethersDelightStoveMixin`)
   - **Bug:** When anything covers the top of a holystone stove (e.g. a cooking pot), Aether's Delight `0.1.4.2`'s `HolystoneStoveBlockEntity#cookingTick` calls `ItemUtils.isInventoryEmpty`, which Farmer's Delight `1.3.4` no longer has. The `NoSuchMethodError` crashes the game, and crashes it again every time the world is loaded. Reported upstream as [#16](https://github.com/zjjohn121110/Aethers-Delight/issues/16).
   - **Fix:** Redirects that call to an equivalent check of the stove's slots. Skipped if Farmer's Delight has the method.

11. **Ascended Quark × Every Compat missing Aether wood recipes** (`AscendedQuarkAntiOverlapMixin` + `EveryCompatAetherHedgeRecipeMixin`)
   - **Bug:** Ascended Quark `1.1.7` turns off its Skyroot and Deep Aether wood modules when Every Compat is installed. That removes their recipes but leaves their blocks registered, so Every Compat `2.11.66` skips making its own versions. The chests, ladders, posts, hedges, leaf carpets, hollow logs, vertical planks and vertical slabs end up with no recipe from either mod.
   - **Fix:** Removes `everycomp` from the anti-overlap list of Ascended Quark's modules, so they stay on (they can still be turned off in its config). Every Compat's five duplicate Aether hedges (crystal, crystal fruit, golden oak, holiday, decorated holiday) are only craftable while Ascended Quark's are off, since both recipes use the same ingredients. Also adds working recipes for turning vertical planks back into planks, because Ascended Quark's own have no ingredients and fail to load (it still logs six `No ingredients for shapeless recipe` errors).

12. **Flywheel native memory corruption when polling GPU fences** (`FlywheelGlFenceMixin`)
   - **Bug:** Flywheel `1.0.6` (bundled with Create) allocates the result of `GlFence#isSignaled` with `ncalloc(4, 0, 4)`, which reserves zero bytes. `glGetSynciv` still writes a 4-byte status there. When nothing else is on LWJGL's memory stack, the write lands past the end of its buffer and corrupts the native memory after it, which can crash the JVM at random (e.g. `SIGBUS` in a compiler thread at an address ending in `9119`, the value of `GL_SIGNALED`).
   - **Fix:** Allocates one element instead of zero.

13. **Ascended Quark missing recipes** (`packs/ascended_quark_recipes`)
   - **Bug:** Ascended Quark `1.1.7` lost recipes in its port to 1.21.1. The goldenleaf berries crate's is still in the old `recipes/` folder, which 1.21 ignores. The Deep Aether bookshelves, polished icestone, icestone bricks, quicksoil bricks and quicksoil framed glass panes have none at all, and neither do the Deep Aether stone vertical slabs. Its crates and skyroot stick block can't be unpacked.
   - **Fix:** Adds the recipes in a built-in data pack that only loads with Ascended Quark. They follow its 1.20.1 recipes where those exist, respect its and Quark's config, and give way to Ascended Quark's own if it adds them back under the same names.

## Building

```bash
./gradlew build
```

The built jar is output to `build/libs/modpack_fixes-1.21.1-1.0.12.jar`.
