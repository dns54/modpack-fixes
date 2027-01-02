package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ElysiumTransformers;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elysium API looks up a property transformer in a shared map on very common item calls, and almost
 * every answer is "none". Remembers that answer on the item and then takes Elysium API's early exit for
 * a missing server, which also returns null.
 */
@Mixin(
        targets = "net.jadenxgamer.elysium_api.impl.core.datadriven.item.properties_transformer.ItemPropertiesTransformerHelper",
        remap = false
)
public abstract class ElysiumItemTransformerMixin {
    @Redirect(
            method = "getTransformer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/jadenxgamer/elysium_api/api/util/RegistryAccessHelper;isServerAvailable()Z",
                    remap = false
            ),
            remap = false
    )
    private static boolean modpackFixes$skipKnownMisses(Item item) {
        return ((ElysiumTransformers.MarkedItem) item).modpackFixes$noTransformerEpoch() != ElysiumTransformers.itemEpoch()
                && ServerLifecycleHooks.getCurrentServer() != null;
    }

    @WrapOperation(
            method = "getTransformer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/jadenxgamer/elysium_api/impl/core/datadriven/item/properties_transformer/ItemPropertiesTransformerHelper;loadAndMergeTransformers(Lnet/minecraft/world/item/Item;)Lnet/jadenxgamer/elysium_api/impl/core/datadriven/item/properties_transformer/ItemPropertiesTransformer;",
                    remap = false
            ),
            remap = false
    )
    @Coerce
    private static Object modpackFixes$rememberMiss(Item item, Operation<Object> original) {
        Object epoch = ElysiumTransformers.itemEpoch();
        Object transformer = original.call(item);
        if (transformer == null) {
            ((ElysiumTransformers.MarkedItem) item).modpackFixes$setNoTransformerEpoch(epoch);
        }
        return transformer;
    }

    @Inject(method = "invalidateCache", at = @At("TAIL"), remap = false)
    private static void modpackFixes$forgetMisses(CallbackInfo ci) {
        ElysiumTransformers.resetItems();
    }
}
