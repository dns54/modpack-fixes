package com.dns54.modpackfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The Aether reads the first cape slot through a parallel stream, which hands a one-element lookup to
 * the common thread pool and waits for it, several times per player per frame. {@code findFirst}
 * returns the same element from a sequential stream.
 */
@Mixin(targets = "com.aetherteam.aether.mixin.AetherMixinHooks", remap = false)
public abstract class AetherCapeMixin {
    @ModifyArg(
            method = "isCapeVisible",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/stream/StreamSupport;stream(Ljava/util/Spliterator;Z)Ljava/util/stream/Stream;",
                    remap = false
            ),
            index = 1,
            require = 0,
            remap = false
    )
    private static boolean modpackFixes$useSequentialStream(boolean parallel) {
        return false;
    }
}
