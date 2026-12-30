package com.dns54.modpackfixes.mixin;

import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Aether's Delight's holystone stove calls Farmer's Delight's ItemUtils#isInventoryEmpty whenever a
 * block (e.g. a cooking pot) covers its top. Farmer's Delight no longer has that method, so the
 * stove's tick throws NoSuchMethodError and the world crashes again each time it is loaded.
 * Does the same check here instead. {@code require = 0}: if a later Aether's Delight stops making the
 * call, there is nothing left to fix and the mixin must not fail.
 * Upstream: Aethers-Delight issue #16.
 */
@Mixin(
        targets = "net.zjjohn121110.aethersdelight.block.entity.HolystoneStoveBlockEntity",
        remap = false
)
public abstract class AethersDelightStoveMixin {
    @Redirect(
            method = "cookingTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lvectorwing/farmersdelight/common/utility/ItemUtils;isInventoryEmpty(Lnet/neoforged/neoforge/items/IItemHandler;)Z",
                    remap = false
            ),
            require = 0,
            remap = false
    )
    private static boolean modpackFixes$isInventoryEmpty(IItemHandler inventory) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
