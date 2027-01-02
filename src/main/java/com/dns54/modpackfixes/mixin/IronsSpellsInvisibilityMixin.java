package com.dns54.modpackfixes.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Iron's Spells 'n Spellbooks searches the player's curios for its invisibility ring at the head of
 * every {@code isInvisibleTo} call, for every entity. The ring can only turn the answer into
 * {@code false}, and for an entity that isn't invisible vanilla already answers {@code false}, so
 * the search is skipped for those. The low priority number makes this run before Iron's injector.
 */
@Mixin(value = Entity.class, priority = 500)
public abstract class IronsSpellsInvisibilityMixin {
    @Shadow
    public abstract boolean isInvisible();

    @Inject(method = "isInvisibleTo", at = @At("HEAD"), cancellable = true, require = 0)
    private void modpackFixes$skipRingSearchWhenVisible(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!this.isInvisible()) {
            cir.setReturnValue(false);
        }
    }
}
