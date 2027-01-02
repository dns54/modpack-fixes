package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ParticleThreads;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.MissingPaletteEntryException;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces AsyncParticles' {@code MixinLevelChunkSection}, which wraps every block, fluid and biome read
 * in the game and allocates several objects for each. Keeps its fallbacks: a read that fails on a
 * particle thread, because the section is changing at that moment, returns air or plains.
 */
@Mixin(LevelChunkSection.class)
public abstract class AsyncParticlesChunkReadMixin {
    @Redirect(
            method = {"getBlockState", "getFluidState"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/PalettedContainer;get(III)Ljava/lang/Object;"
            ),
            require = 2
    )
    private Object modpackFixes$readState(PalettedContainer<BlockState> states, int x, int y, int z) {
        Object state;
        try {
            state = states.get(x, y, z);
        } catch (NullPointerException | MissingPaletteEntryException e) {
            if (ParticleThreads.isCurrent()) {
                return Blocks.AIR.defaultBlockState();
            }
            throw e;
        }
        return state == null && ParticleThreads.isCurrent() ? Blocks.AIR.defaultBlockState() : state;
    }

    @Redirect(
            method = "getNoiseBiome",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/PalettedContainerRO;get(III)Ljava/lang/Object;"
            )
    )
    private Object modpackFixes$readBiome(PalettedContainerRO<Holder<Biome>> biomes, int x, int y, int z) {
        Object biome;
        try {
            biome = biomes.get(x, y, z);
        } catch (NullPointerException | MissingPaletteEntryException e) {
            if (ParticleThreads.isCurrent()) {
                return modpackFixes$plains();
            }
            throw e;
        }
        return biome == null && ParticleThreads.isCurrent() ? modpackFixes$plains() : biome;
    }

    @Unique
    private static Holder<Biome> modpackFixes$plains() {
        return Minecraft.getInstance().level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);
    }
}
