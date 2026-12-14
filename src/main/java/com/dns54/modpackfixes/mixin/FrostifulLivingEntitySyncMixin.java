package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fixes Frostiful 2.4.0+1.21.1-neoforge writing skate flags as an 8-byte long in
 * LivingEntityComponents$SyncHandler#write while reading a 1-byte byte in #read.
 * The 7-byte mismatch corrupts NeoForge's SyncAttachmentsPayload stream and causes
 * Network Protocol Error disconnects on join.
 */
@Mixin(
        targets = "com.github.thedeathlycow.frostiful.entity.attachment.LivingEntityComponents$SyncHandler",
        remap = false
)
public abstract class FrostifulLivingEntitySyncMixin {
    @WrapOperation(
            method = "write(Lnet/minecraft/network/RegistryFriendlyByteBuf;Lcom/github/thedeathlycow/frostiful/entity/attachment/LivingEntityComponents;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/RegistryFriendlyByteBuf;writeLong(J)Lnet/minecraft/network/FriendlyByteBuf;"
            ),
            remap = false
    )
    private FriendlyByteBuf modpackFixes$writeSkateFlagsAsByte(
            RegistryFriendlyByteBuf buf, long value, Operation<FriendlyByteBuf> original) {
        return buf.writeByte((int) value);
    }
}
