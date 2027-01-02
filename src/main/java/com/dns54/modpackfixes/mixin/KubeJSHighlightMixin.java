package com.dns54.modpackfixes.mixin;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * KubeJS clears two highlight framebuffers and copies the scene depth every frame, even when nothing
 * is highlighted. Skips that while idle. The first idle frame after a highlight still clears, so an
 * old outline can't be drawn again, and the main framebuffer is still bound as before.
 */
@Mixin(targets = "dev.latvian.mods.kubejs.client.highlight.HighlightRenderer", remap = false)
public abstract class KubeJSHighlightMixin {
    @Shadow
    public boolean actualKey;
    @Shadow
    @Final
    public Set<Slot> hoveredSlots;
    @Shadow
    @Final
    public Reference2IntMap<Entity> highlightedEntities;
    @Shadow
    @Final
    public Long2IntMap highlightedBlocks;

    @Unique
    private boolean modpackFixes$needsClear = true;

    @Unique
    private boolean modpackFixes$isActive() {
        return this.actualKey
                || !this.hoveredSlots.isEmpty()
                || !this.highlightedEntities.isEmpty()
                || !this.highlightedBlocks.isEmpty();
    }

    @Inject(method = "clearBuffers", at = @At("HEAD"), cancellable = true, remap = false)
    private void modpackFixes$skipIdleClear(Minecraft mc, CallbackInfo ci) {
        boolean active = this.modpackFixes$isActive();
        boolean run = active || this.modpackFixes$needsClear;
        this.modpackFixes$needsClear = active;
        if (!run) {
            mc.getMainRenderTarget().bindWrite(false);
            ci.cancel();
        }
    }

    @Inject(method = "updateDepth", at = @At("HEAD"), cancellable = true, remap = false)
    private void modpackFixes$skipIdleDepthCopy(Minecraft mc, CallbackInfo ci) {
        if (!this.modpackFixes$isActive()) {
            mc.getMainRenderTarget().bindWrite(false);
            ci.cancel();
        }
    }
}
