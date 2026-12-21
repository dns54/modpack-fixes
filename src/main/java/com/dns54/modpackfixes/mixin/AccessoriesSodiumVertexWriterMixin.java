package com.dns54.modpackfixes.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Fixes Accessories 1.1.0-beta.54 crashing with AbstractMethodError when Sodium 0.8.14+ is installed.
 * Accessories' MPOATVConstructingVertexConsumerMixin_SodiumImpl implements Sodium's VertexBufferWriter
 * using the old Sodium 0.6–0.8.12 method name {@code push}, whereas Sodium 0.8.14+ renamed the
 * interface method to {@code sodium$push}. When an accessory model renders inside the inventory or
 * Accessories screen preview, VertexMultiConsumer$Double invokes {@code sodium$push}, throwing
 * AbstractMethodError mid-render and leaving GUI and HUD render state corrupted.
 */
@Mixin(
        targets = "io.wispforest.accessories.client.MPOATVConstructingVertexConsumer",
        priority = 1500,
        remap = false
)
public abstract class AccessoriesSodiumVertexWriterMixin implements VertexConsumer {
    @Unique(silent = true)
    public void sodium$push(MemoryStack stack, long ptr, int count, VertexFormat format) {
        long stride = format.getVertexSize();
        long positionOffset = format.getOffset(VertexFormatElement.POSITION);
        if (positionOffset < 0L) {
            return;
        }
        for (int vertexIndex = 0; vertexIndex < count; vertexIndex++) {
            long positionPtr = ptr + positionOffset;
            float x = MemoryUtil.memGetFloat(positionPtr);
            float y = MemoryUtil.memGetFloat(positionPtr + 4L);
            float z = MemoryUtil.memGetFloat(positionPtr + 8L);
            this.addVertex(x, y, z);
            ptr += stride;
        }
    }
}
