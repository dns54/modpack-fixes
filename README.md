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

5. **EMI × JEI broken tag categories in JEMI** (`EmiJemiTagCategoryMixin` + `JeiInternalPluginMixin`, backports `emilyploszaj/emi#1277`)
   - **Bug:** In EMI `1.1.24` alongside modern JEI (`19.76.x`), JEMI fails to skip JEI's internal `tag_recipes/*` categories. Because JEMI does not support JEI's `IScrollGridWidget`, every item in a tag renders stacked on top of each other at `(0, 0)`, producing a garbled icon and heavy FPS drops.
   - **Fix:** Skips `tag_recipes/` categories in `JemiPlugin#register` and disables JEI's internal tag recipe category/recipe registration in `JeiInternalPlugin` when both EMI and JEI are installed (preserving `IngredientInfoRecipeCategory` for EMI info recipes).

6. **Farmer's Spell 'n Spell Book UTF-8 BOM advancement JSON failures** (`JsonBomStripMixin`)
   - **Bug:** Farmer's Spell 'n Spell Book `1.0.7.1` ships 19 of 20 advancement JSON files (including `root.json`) with a leading UTF-8 BOM (`U+FEFF`), which `SimpleJsonResourceReloadListener#scanDirectory` rejects via strict `GsonHelper.fromJson`, spamming 19 reload parse errors and breaking the advancement tree.
   - **Fix:** Wraps `Resource#openAsReader()` in `SimpleJsonResourceReloadListener#scanDirectory` to strip a leading `U+FEFF` if present.

7. **Apothic Combat missing Two-Handed tooltip & unscaled `%` reach modifiers** (`ApothicCombatTooltipMixin` + `ApothicCombatHelper`)
   - **Bug:** Apothic Combat `1.2.1` cancels Better Combat's `WeaponAttributeTooltip#modifyTooltip` at `HEAD`, inadvertently dropping the `"Two-Handed"` tooltip line. Additionally, `TooltipHandler#createModifierComponents` formats `ADD_MULTIPLIED_BASE`/`ADD_MULTIPLIED_TOTAL` reach modifiers without multiplying by `100` (displaying `+0.1%` instead of `+10%`).
   - **Fix:** Restores Better Combat's `"Two-Handed"` tooltip line via cached `MethodHandle` lookups when missing, and scales non-`ADD_VALUE` reach modifier amounts by `100` before formatting.

8. **Apothic Enchanting × BaguetteLib Life Mending equipment slot crash** (`ApothEnchHealingSlotMixin`)
   - **Bug:** Apothic Enchanting `1.6.4`'s Life Mending handler (`ApothEnchEvents#lambda$healing$5`) calls `owner.setItemSlot(inSlot, stack)` after updating item damage in-place. For non-hand / non-humanoid-armor slots (such as `EquipmentSlot.BODY` or modded slots), vanilla `Player#setItemSlot` is a no-op, but BaguetteLib's `PlayerEquipmentMixin` intercepts it and passes slot `-1` (or throws `ArrayIndexOutOfBoundsException` for extended slots), causing server tick/login crash loops.
   - **Fix:** Guards the `LivingEntity#setItemSlot` call in `ApothEnchEvents#lambda$healing$5` to skip non-vanilla equipment slots (anything other than `MAINHAND`, `OFFHAND`, `FEET`, `LEGS`, `CHEST`, `HEAD`) on `Player` instances.

9. **Create: ComputerCraft Recipes broken recipes** (`CccreateRecipeFixMixin` + `CccreateRecipeFix`)
   - **Bug:** `cccreate` `1.0.0` ships three broken recipes: `computercraft:computer_advanced_upgrade` outputs non-existent `computercraft:air` (parse error on every load), `computercraft:turtle_advanced_upgrade` sets `transitional_item` to the final output `computercraft:turtle_advanced` (1-step craft exploit / mismatched sequence), and `computercraft:wireless_modem_advanced` uses `create:redstone_link` as its `transitional_item` and sequence steps instead of `computercraft:wireless_modem_normal`.
   - **Fix:** Patches all three recipe JSON entries at `HEAD` of `RecipeManager#apply` before parsing.

## Building

```bash
./gradlew build
```

The built jar is output to `build/libs/modpack_fixes-1.21.1-1.0.1.jar`.
