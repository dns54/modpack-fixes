package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Prevents Apothic Enchanting 1.6.4's Life Mending handler (ApothEnchEvents#healing) from calling
 * Player#setItemSlot with non-vanilla player equipment slots (such as EquipmentSlot.BODY or
 * modded slots). Vanilla Player#setItemSlot only handles the 6 standard hand/armor slots while
 * the stack damage was already updated in-place; calling it anyway triggers BaguetteLib's
 * PlayerEquipmentMixin with slot index -1 or out-of-bounds enum ordinals, causing server tick /
 * login crash loops.
 */
@Mixin(
        targets = "dev.shadowsoffire.apothic_enchanting.ApothEnchEvents",
        remap = false
)
public abstract class ApothEnchHealingSlotMixin {
    @WrapOperation(
            method = "lambda$healing$5(Lnet/neoforged/neoforge/event/entity/living/LivingHealEvent;Lnet/minecraft/world/item/enchantment/EnchantedItemInUse;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"
            ),
            require = 0,
            remap = false
    )
    private static void modpackFixes$guardPlayerSetItemSlot(
            LivingEntity owner, EquipmentSlot slot, ItemStack stack, Operation<Void> original) {
        if (owner instanceof Player && !modpackFixes$isVanillaPlayerEquipmentSlot(slot)) {
            return;
        }
        original.call(owner, slot, stack);
    }

    @Unique
    private static boolean modpackFixes$isVanillaPlayerEquipmentSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND
                || slot == EquipmentSlot.OFFHAND
                || slot == EquipmentSlot.FEET
                || slot == EquipmentSlot.LEGS
                || slot == EquipmentSlot.CHEST
                || slot == EquipmentSlot.HEAD;
    }
}
