package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ElysiumTransformers;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Stores the marker that {@link ElysiumBlockTransformerMixin} reads. */
@Mixin(Block.class)
public abstract class ElysiumBlockMarkerMixin implements ElysiumTransformers.MarkedBlock {
    @Unique
    private Object modpackFixes$noTransformerEpoch;

    @Override
    public final Object modpackFixes$noTransformerEpoch() {
        return this.modpackFixes$noTransformerEpoch;
    }

    @Override
    public final void modpackFixes$setNoTransformerEpoch(Object epoch) {
        this.modpackFixes$noTransformerEpoch = epoch;
    }
}
