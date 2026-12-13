package com.dns54.modpackfixes.mixin;

import net.minecraft.world.entity.MobCategory;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fixes Frostiful registering non-living entities (frostiful:glacial_arrow as CREATURE
 * and frostiful:freezing_wind as AMBIENT instead of MISC), which causes
 * "Entity has no attributes" errors during attribute validation and misclassifies them.
 */
@Mixin(
        targets = "com.github.thedeathlycow.frostiful.registry.FEntityTypes",
        remap = false
)
public abstract class FrostifulEntityTypesMixin {
    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/MobCategory;CREATURE:Lnet/minecraft/world/entity/MobCategory;",
                    opcode = Opcodes.GETSTATIC
            ),
            remap = false
    )
    private static MobCategory modpackFixes$glacialArrowUseMiscCategory() {
        return MobCategory.MISC;
    }

    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/MobCategory;AMBIENT:Lnet/minecraft/world/entity/MobCategory;",
                    opcode = Opcodes.GETSTATIC
            ),
            remap = false
    )
    private static MobCategory modpackFixes$freezingWindUseMiscCategory() {
        return MobCategory.MISC;
    }
}
