package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.CccreateRecipeFix;
import com.google.gson.JsonElement;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Patches three broken recipes shipped in Create: ComputerCraft Recipes (cccreate 1.0.0):
 * 1. computercraft:computer_advanced_upgrade outputs non-existent item "computercraft:air"
 *    (meant to disable the vanilla upgrade recipe), causing a RecipeManager parse error.
 * 2. computercraft:turtle_advanced_upgrade sets transitional_item to "computercraft:turtle_advanced"
 *    (the final output), allowing a 1-step craft exploit and mismatching sequence steps.
 * 3. computercraft:wireless_modem_advanced uses "create:redstone_link" as transitional_item and
 *    sequence steps despite taking "computercraft:wireless_modem_normal" as its ingredient.
 *
 * Uses priority 900 so @At("HEAD") runs before default-priority recipe mixins and KubeJS (1100).
 */
@Mixin(
        value = RecipeManager.class,
        priority = 900,
        remap = false
)
public abstract class CccreateRecipeFixMixin {
    @Inject(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void modpackFixes$patchCccreateRecipes(
            Map<ResourceLocation, JsonElement> object,
            ResourceManager resourceManager,
            ProfilerFiller profiler,
            CallbackInfo ci) {
        CccreateRecipeFix.patchRecipes(object);
    }
}
