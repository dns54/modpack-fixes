package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ElysiumTransformers;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Stores the marker that {@link ElysiumItemTransformerMixin} reads. */
@Mixin(Item.class)
public abstract class ElysiumItemMarkerMixin implements ElysiumTransformers.MarkedItem {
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
