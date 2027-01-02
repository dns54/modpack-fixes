# Modpack Fixes (NeoForge 1.21.1)

Lightweight bug-fix, performance and interoperability patch mod for NeoForge 1.21.1. Patches for a mod are gated via `IMixinConfigPlugin` / `ModList`, so they only activate when the relevant mod(s) are installed. The fixes for NeoForge and Minecraft itself (16 and 21) always apply.

## Included Fixes

1. **Scorchful × Amendments / NeoForge `PoiTypeExtender` conflict** (`ScorchfulPointsOfInterestMixin` + `ScorchfulPoiFix`)
   - **Bug:** Scorchful's `SPointsOfInterest#initialize` replaces `PoiTypes.LEATHERWORKER`'s `matchingStates` set via accessor mixin with an `ImmutableSet`, destroying NeoForge's `PoiStateSet` wrapper and causing `PoiTypeExtender` to reject `ExtendPoiTypesEvent` extensions from other mods (breaking `amendments:liquid_cauldron` and `amendments:dye_cauldron` as Leatherworker POIs).
   - **Fix:** Cancels Scorchful's manual `matchingStates` replacement and registers `SPointsOfInterest.SAND_CAULDRONS` through NeoForge's `ExtendPoiTypesEvent` instead.

2. **Exposure × KubeJS camera capture render target conflict** (`ExposureKubeJSCompatMixin` + `ExposureCompatHelper`)
   - **Bug:** Exposure's KubeJS compat mixin targets the old class name `KubeJSGameClientEventHandler`, which was renamed to `KubeJSClientEventHandler` in KubeJS `2101.7.x`. Because KubeJS binds the main `RenderTarget` during `AFTER_SKY`, Exposure's offscreen camera capture breaks when KubeJS is installed.
   - **Fix:** Rebinds `BackgroundScreenshotCaptureTask.getRenderTarget()` at the end of `KubeJSClientEventHandler#worldRender` when a capture is active.

3. **Farmer's Spell 'n Spell Book UTF-8 BOM advancement JSON failures** (`JsonBomStripMixin`)
   - **Bug:** Farmer's Spell 'n Spell Book `1.0.7.1` ships 19 of 20 advancement JSON files (including `root.json`) with a leading UTF-8 BOM (`U+FEFF`), which `SimpleJsonResourceReloadListener#scanDirectory` rejects via strict `GsonHelper.fromJson`, spamming 19 reload parse errors and breaking the advancement tree.
   - **Fix:** Wraps `Resource#openAsReader()` in `SimpleJsonResourceReloadListener#scanDirectory` to strip a leading `U+FEFF` if present. `mark`/`reset` is only used on a plain `BufferedReader`; any other reader (e.g. Flerovium `1.2.1`'s `RetainedUtf8BufferedReader`, which overrides `read` but not `mark`/`reset`) gets its first character pushed back via `PushbackFirstCharReader`. Before this, the two together dropped the opening `{` of every JSON file, so the first resource reload failed (`Not a JSON object: "id"`) and the game hung at 99% on the vanilla loading screen.

4. **Apothic Combat missing Two-Handed tooltip & unscaled `%` reach modifiers** (`ApothicCombatTooltipMixin` + `ApothicCombatHelper`)
   - **Bug:** Apothic Combat `1.2.1` cancels Better Combat's `WeaponAttributeTooltip#modifyTooltip` at `HEAD`, inadvertently dropping the `"Two-Handed"` tooltip line. Additionally, `TooltipHandler#createModifierComponents` formats `ADD_MULTIPLIED_BASE`/`ADD_MULTIPLIED_TOTAL` reach modifiers without multiplying by `100` (displaying `+0.1%` instead of `+10%`).
   - **Fix:** Restores Better Combat's `"Two-Handed"` tooltip line via cached `MethodHandle` lookups when missing, and scales non-`ADD_VALUE` reach modifier amounts by `100` before formatting.

5. **Accessories × Sodium `0.8.14+` `AbstractMethodError` (`sodium$push`) breaking GUI/HUD rendering** (`AccessoriesSodiumVertexWriterMixin`)
   - **Bug:** Accessories `1.1.0-beta.54` mixes Sodium's `VertexBufferWriter` interface into `MPOATVConstructingVertexConsumer` using the old Sodium `0.6–0.8.12` method name `push`, while Sodium `0.8.14+` (including `0.8.15`) renamed the interface method to `sodium$push`. Rendering any 3D accessory preview inside the inventory or Accessories screen triggers `AbstractMethodError: sodium$push`, aborting rendering mid-frame and leaving GUI and HUD rendering broken.
   - **Fix:** Supplies `sodium$push(MemoryStack, long, int, VertexFormat)` on `MPOATVConstructingVertexConsumer` (reading vertex positions via `MemoryUtil` and forwarding them to `addVertex`). Gated via ASM class-header inspection in `ModpackFixesMixinPlugin` so it only applies when Sodium declares `sodium$push`, Accessories still lacks it, and the standalone `accessories_sodium_fix` mod is not installed.

6. **Accessories × Apothic Attributes overlapping inventory buttons** (`AccessoriesInventoryButtonMixin`)
   - **Bug:** Accessories (bundled with The Aether) adds its own button to the survival and creative inventories with no config option to turn it off. It overlaps Apothic Attributes' button in its default position and duplicates The Aether's accessories button.
   - **Fix:** Cancels `AccessoriesClient#initLayer`, which only registers that button. The Accessories keybind and The Aether's own button still work. Only applies when both Accessories and The Aether are installed.

7. **VanillaBackport locator bar markers hidden behind the HUD** (`VanillaBackportLocatorBarMixin` + `LocatorBarLayer`)
   - **Bug:** VanillaBackport `1.2.2` draws the locator bar background in the experience bar layer, but its waypoint markers from `RenderGuiEvent.Post`, where the pose is back at `z=0`, behind every HUD layer. The bar hides the coloured middle of each marker and only slivers of its black outline show. The markers also stay visible while the HUD is hidden with F1. Reported upstream as [#531](https://github.com/ItsBlackGear/VanillaBackport/issues/531).
   - **Fix:** Cancels `LocatorBarRenderer#bootstrap` (which only registers those listeners) and draws the markers from a GUI layer registered above `EXPERIENCE_LEVEL`, matching the 1.21.6 draw order, and only while the HUD is visible. Skipped if a future VanillaBackport version removes any of the renderer methods it relies on.

8. **Aether's Delight holystone stove ticking crash** (`AethersDelightStoveMixin`)
   - **Bug:** When anything covers the top of a holystone stove (e.g. a cooking pot), Aether's Delight `0.1.4.2`'s `HolystoneStoveBlockEntity#cookingTick` calls `ItemUtils.isInventoryEmpty`, which Farmer's Delight `1.3.4` no longer has. The `NoSuchMethodError` crashes the game, and crashes it again every time the world is loaded. Reported upstream as [#16](https://github.com/zjjohn121110/Aethers-Delight/issues/16).
   - **Fix:** Redirects that call to an equivalent check of the stove's slots. Skipped if Farmer's Delight has the method.

9. **Flywheel native memory corruption when polling GPU fences** (`FlywheelGlFenceMixin`)
   - **Bug:** Flywheel `1.0.6` (bundled with Create) allocates the result of `GlFence#isSignaled` with `ncalloc(4, 0, 4)`, which reserves zero bytes. `glGetSynciv` still writes a 4-byte status there. When nothing else is on LWJGL's memory stack, the write lands past the end of its buffer and corrupts the native memory after it, which can crash the JVM at random (e.g. `SIGBUS` in a compiler thread at an address ending in `9119`, the value of `GL_SIGNALED`).
   - **Fix:** Allocates one element instead of zero.

10. **Iron's Spells 'n Spellbooks invisibility ring lookup slowing down `isInvisibleTo`** (`IronsSpellsInvisibilityMixin`)
    - **Bug:** Iron's Spells `3.16.5` injects at the `HEAD` of `Entity#isInvisibleTo` and calls `CurioBaseItem#isEquippedBy` to search the player's curios for the Ring of Invisibility before checking whether the entity is invisible at all. The search runs for every entity that is checked, including every one on Xaero's Minimap radar, and takes a noticeable share of each frame around many mobs.
    - **Fix:** Returns `false` before Iron's Spells' injector when `Entity#isInvisible` is `false`, which is the result either way. Invisible entities still go through the ring check.

11. **Lodestone copying the depth buffer every frame** (`LodestoneDepthCopyMixin`, `LodestoneBufferUseMixin`, `LodestoneParticleUseMixin` + `LodestoneDepth`)
    - **Bug:** Lodestone `1.8.2`'s `LodestoneRenderHandler#render` calls `copyDepthBuffer` every frame, which copies the main `RenderTarget`'s full depth buffer into `LODESTONE_DEPTH_CACHE` even when no Lodestone effect is on screen to read it.
    - **Fix:** Wraps the `copyDepthFrom` call so it only runs after `LodestoneBufferSource#getBuffer` or `LodestoneWorldParticleRenderType#begin` was called. The first frame a Lodestone particle is drawn can therefore use an out-of-date copy. Skipped if a future Lodestone version removes any of these methods.

12. **KubeJS clearing and copying highlight buffers every frame** (`KubeJSHighlightMixin`)
    - **Bug:** KubeJS `2101.7.2`'s `HighlightRenderer` clears its world and GUI highlight framebuffers (`clearBuffers`) and copies the main depth buffer (`updateDepth`) every frame, even when no slot, entity or block is highlighted.
    - **Fix:** Cancels both methods while nothing is highlighted and the highlight key isn't held, and still binds the main `RenderTarget` as they would. The first frame after a highlight ends still clears, so an old outline can't stay on screen. Skipped if a future KubeJS version removes any of the methods or fields it relies on.

13. **Field Guide looking up undiscovered entries for Jade with the option off** (`FieldGuideJadeMixin` + `FieldGuideHelper`)
    - **Bug:** Field Guide `2.0.0`'s `JadeCompat#onTooltipCollected` calls `isLocked` every time Jade collects its tooltip, which looks up the guide entry of the block or entity being looked at. The result only matters when `hideUndiscoveredInJade` is enabled.
    - **Fix:** Returns `false` from `isLocked` while `hideUndiscoveredInJade` is disabled, which gives the same tooltip. Only applies when both Field Guide and Jade are installed.

14. **The Aether reading the cape slot through a parallel stream** (`AetherCapeMixin`)
    - **Bug:** The Aether `1.5.10`'s `AetherMixinHooks#isCapeVisible` gets the first item of the cape slot and of its cosmetic slot with `StreamSupport.stream(..., true).findFirst()`. Each call hands a one-item lookup to the common thread pool and makes the render thread wait for it.
    - **Fix:** Passes `false` for the `parallel` argument. `findFirst` returns the same item from a sequential stream.

15. **Velvet copying the depth buffer every frame for no reader** (`VelvetDepthCopyMixin`)
    - **Bug:** Velvet `0.5.1` calls `ReadableDepthRenderTarget#freezeDepthMap` every frame, which copies the main `RenderTarget`'s full depth buffer into a texture for mods that read it through `getStillDepthMap`, even when no installed mod does.
    - **Fix:** Redirects the `glCopyTexSubImage2D` call in `freezeDepthMap` so it only runs once `getStillDepthMap` has been called. The first frame a mod reads the texture can therefore be out of date. Skipped if a future Velvet version removes either method.

16. **NeoForge keeping several copies of every nested jar in memory** (`NestedJarMemory` + `MappedJarChannel`)
    - **Bug:** NeoForge `21.1.268` opens each jar nested inside a mod (`META-INF/jarjar`) about three times, including older duplicates it then ignores. The JDK's `ZipFileSystem` reads a zip inside another zip fully into a `byte[]`, and NeoForge never closes them, so the copies stay on the heap until the game exits (292 MB in a pack with 242 nested jars).
    - **Fix:** On `FMLLoadCompleteEvent`, a background thread writes each distinct jar once to a file in `.cache/modpack_fixes`, memory-maps it, verifies it by SHA-256 and points the open `ZipFileSystem`s at it. If writing, mapping or verifying fails, the copies in memory are left as they are. On Windows the file stays until the next launch, because it can't be deleted while it is mapped.

17. **Lionfish API looking up fluids under every moving mob** (`LionfishFluidCollisionMixin`)
    - **Bug:** Lionfish API `3.1`'s `EntityMixin#fluidCollision` looks up 12 fluid states every time a living entity moves without rising, to fire `StandOnFluidEvent`. Only L_Ender's Cataclysm and Cataclysm: Spellbooks listen to it, and both ignore entities that aren't wearing Ignitium boots, so nearly every lookup is wasted.
    - **Fix:** Returns the unchanged movement before the lookups when the feet slot is empty, which is the result either way. Entities with boots still go through the full check. Skipped if a future Lionfish API version removes the method.

18. **Elysium API searching for property transformers on every block and item call** (`ElysiumBlockTransformerMixin`, `ElysiumItemTransformerMixin`, `ElysiumBlockMarkerMixin`, `ElysiumItemMarkerMixin` + `ElysiumTransformers`)
    - **Bug:** Elysium API `2.0.1` calls `BlockPropertiesTransformerHelper#getTransformer` and `ItemPropertiesTransformerHelper#getTransformer` from very common methods such as `BlockStateBase#isAir`, and each call searches a shared `ConcurrentHashMap`. Almost every answer is "none" (Jaden's Nether Expansion adds one block and one item transformer), and the searches add up while chunks load and generate.
    - **Fix:** Blocks and items without a transformer remember that in a field of their own and skip the map. The field expires when Elysium API clears its cache (`invalidateCache`), so datapack transformers work as before. Skipped if a future Elysium API version removes any of the methods it relies on.

19. **Sable preparing a render pass after every terrain layer with nothing to draw** (`SableEmptyLayerMixin` + `SableLayers`)
    - **Bug:** Sable `2.0.7`'s `SodiumWorldRendererMixin#sable$drawRenderSources` sets up and clears a full shader after every terrain layer, even when the world has no sub-level (ship, contraption) to draw with it.
    - **Fix:** Skips the pass while there are no sub-levels. The pass also resets the uniforms Sable adds to Minecraft's terrain shaders, which falling blocks and other moving blocks use too, so a skipped pass still does that; without it they turn black after a resource reload. The pass always runs while Sable's sky light shadows are enabled. Skipped if a future Sable version removes the method, and does nothing if it changes the other parts this relies on.

20. **AsyncParticles wrapping every block, fluid and biome read** (`AsyncParticlesChunkReadMixin`, `AsyncParticlesMixinCanceller` + `ParticleThreads`)
    - **Bug:** AsyncParticles `21.1.5.1` wraps `LevelChunkSection#getBlockState`, `getFluidState` and `getNoiseBiome` with `@WrapMethod` to catch failed reads on its particle threads. Every read in the game, on every thread, then allocates an `Operation`, an argument array and boxed coordinates.
    - **Fix:** Cancels that one mixin (`MixinLevelChunkSection`) with [MixinSquared](https://github.com/Bawnorton/MixinSquared), which is bundled, and adds the same fallbacks (air, no fluid, plains) around the palette read itself without allocating. Skipped if a future AsyncParticles version removes the mixin or its particle thread class.

21. **Minecraft drawing an empty glowing outline layer every frame** (`EntityOutlineBlitMixin`)
    - **Bug:** `LevelRenderer#doEntityOutline` draws the outline `RenderTarget` over the whole screen every frame, even when nothing is glowing and it is empty.
    - **Fix:** Skips that draw unless the outline effect ran since the last one, and leaves the render state as the draw would have. Anything that glows, including through NeoForge's `requestOutlineEffect`, still shows its outline.

## Building

```bash
./gradlew build
```

The built jar is output to `build/libs/modpack_fixes-1.21.1-1.0.18.jar`.
