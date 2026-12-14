package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ApothicCombatHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.text.DecimalFormat;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes two tooltip bugs in Apothic Combat 1.2.1:
 * 1. Apothic Combat cancels Better Combat's WeaponAttributeTooltip#modifyTooltip at HEAD to
 *    replace attack range rendering, which also drops Better Combat's "Two-Handed" tooltip line.
 * 2. TooltipHandler#createModifierComponents formats percentage entity_interaction_range
 *    modifiers (ADD_MULTIPLIED_BASE / ADD_MULTIPLIED_TOTAL) without multiplying by 100
 *    (displaying e.g. "+0.1%" instead of "+10%").
 */
@Mixin(
        targets = "dev.muon.apothiccombat.TooltipHandler",
        remap = false
)
public abstract class ApothicCombatTooltipMixin {
    @Inject(
            method = "onTooltip(Lnet/neoforged/neoforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void modpackFixes$restoreTwoHandedTooltip(ItemTooltipEvent event, CallbackInfo ci) {
        ApothicCombatHelper.appendTwoHandedTooltipIfMissing(event);
    }

    @WrapOperation(
            method = "createModifierComponents(Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)Lnet/minecraft/network/chat/Component;",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/text/DecimalFormat;format(D)Ljava/lang/String;"
            ),
            remap = false
    )
    private static String modpackFixes$scalePercentageReachModifier(
            DecimalFormat format,
            double absAmount,
            Operation<String> original,
            @Local(argsOnly = true) AttributeModifier modifier) {
        if (modifier.operation() != AttributeModifier.Operation.ADD_VALUE) {
            return original.call(format, absAmount * 100.0D);
        }
        return original.call(format, absAmount);
    }
}
