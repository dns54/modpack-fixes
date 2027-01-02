package com.dns54.modpackfixes;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import java.util.List;

/** Turns off the one AsyncParticles mixin that {@code AsyncParticlesChunkReadMixin} replaces. */
public final class AsyncParticlesMixinCanceller implements MixinCanceller {
    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return ModpackFixesMixinPlugin.ASYNCPARTICLES_CHUNK_SECTION_MIXIN.equals(mixinClassName)
                && ModpackFixesMixinPlugin.shouldReplaceAsyncParticlesChunkReads();
    }
}
