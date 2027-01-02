package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ElysiumTransformers;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elysium API looks up a property transformer in a shared map on very common block calls, and almost
 * every answer is "none". Remembers that answer on the block and then takes Elysium API's early exit for
 * a missing server, which also returns null.
 */
@Mixin(
        targets = "net.jadenxgamer.elysium_api.impl.core.datadriven.block.properties_transformer.BlockPropertiesTransformerHelper",
        remap = false
)
public abstract class ElysiumBlockTransformerMixin {
    @Redirect(
            method = "getTransformer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/jadenxgamer/elysium_api/api/util/RegistryAccessHelper;isServerAvailable()Z",
                    remap = false
            ),
            remap = false
    )
    private static boolean modpackFixes$skipKnownMisses(Block block) {
        return ((ElysiumTransformers.MarkedBlock) block).modpackFixes$noTransformerEpoch() != ElysiumTransformers.blockEpoch()
                && ServerLifecycleHooks.getCurrentServer() != null;
    }

    @WrapOperation(
            method = "getTransformer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/jadenxgamer/elysium_api/impl/core/datadriven/block/properties_transformer/BlockPropertiesTransformerHelper;loadAndMergeTransformers(Lnet/minecraft/world/level/block/Block;)Lnet/jadenxgamer/elysium_api/impl/core/datadriven/block/properties_transformer/BlockPropertiesTransformer;",
                    remap = false
            ),
            remap = false
    )
    @Coerce
    private static Object modpackFixes$rememberMiss(Block block, Operation<Object> original) {
        Object epoch = ElysiumTransformers.blockEpoch();
        Object transformer = original.call(block);
        if (transformer == null) {
            ((ElysiumTransformers.MarkedBlock) block).modpackFixes$setNoTransformerEpoch(epoch);
        }
        return transformer;
    }

    @Inject(method = "invalidateCache", at = @At("TAIL"), remap = false)
    private static void modpackFixes$forgetMisses(CallbackInfo ci) {
        ElysiumTransformers.resetBlocks();
    }
}
