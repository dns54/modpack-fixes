package com.dns54.modpackfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Flywheel's GlFence#isSignaled allocates its result with {@code ncalloc(4, 0, 4)}: zero elements, so
 * zero bytes. glGetSynciv then writes a 4-byte status there, which lands past the end of LWJGL's
 * stack buffer when nothing else is on the stack, and corrupts whatever native memory follows it.
 * Allocates one element instead. {@code require = 0}: if a later Flywheel allocates it another way,
 * there is nothing left to fix and the mixin must not fail.
 */
@Mixin(targets = "dev.engine_room.flywheel.backend.gl.GlFence", remap = false)
public abstract class FlywheelGlFenceMixin {
    @ModifyArg(
            method = "isSignaled",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/system/MemoryStack;ncalloc(III)J",
                    remap = false
            ),
            index = 1,
            require = 0,
            remap = false
    )
    private int modpackFixes$allocateOneElement(int num) {
        return Math.max(num, 1);
    }
}
