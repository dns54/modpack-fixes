package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replicates EMI PR #1277 (fixes emilyploszaj/emi#1272) for EMI 1.1.24 alongside modern JEI.
 * JEMI fails to skip JEI's internal tag recipe categories (path starting with "tag_recipes/"),
 * whose IScrollGridWidget layout is unsupported by JEMI and renders every item in the tag
 * stacked on top of each other at (0, 0), causing garbled visuals and severe FPS drops.
 */
@Mixin(
        targets = "dev.emi.emi.jemi.JemiPlugin",
        remap = false
)
public abstract class EmiJemiTagCategoryMixin {
    @WrapOperation(
            method = "register(Ldev/emi/emi/api/EmiRegistry;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z",
                    ordinal = 1
            ),
            require = 0,
            remap = false
    )
    private boolean modpackFixes$skipJeiTagCategories(
            Set<?> existingCategories, Object id, Operation<Boolean> original) {
        if (id instanceof ResourceLocation rl && rl.getPath().startsWith("tag_recipes/")) {
            return true;
        }
        return original.call(existingCategories, id);
    }
}
