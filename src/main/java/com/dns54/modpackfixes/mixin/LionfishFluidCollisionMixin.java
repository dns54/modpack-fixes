package com.dns54.modpackfixes.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lionfish API looks up twelve fluid states whenever a living entity moves without rising, to fire an
 * event that only Cataclysm's Ignitium boots use. Returns the unchanged movement for entities without
 * boots, as Lionfish API does when nothing cancels the event.
 */
@Mixin(value = Entity.class, priority = 1500)
public abstract class LionfishFluidCollisionMixin {
    @TargetHandler(mixin = "com.github.L_Ender.lionfishapi.mixin.EntityMixin", name = "fluidCollision")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0)
    private void modpackFixes$skipWithoutBoots(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if ((Object) this instanceof LivingEntity entity && entity.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            cir.setReturnValue(movement);
        }
    }
}
