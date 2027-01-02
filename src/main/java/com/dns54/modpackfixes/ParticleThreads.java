package com.dns54.modpackfixes;

/** Recognises AsyncParticles' worker threads. Only called after a chunk read failed, so it can be slow. */
public final class ParticleThreads {
    private static final String TICKER_THREAD =
            ModpackFixesMixinPlugin.ASYNCPARTICLES_TICKER_THREAD.replace('/', '.');

    private ParticleThreads() {}

    public static boolean isCurrent() {
        return TICKER_THREAD.equals(Thread.currentThread().getClass().getName());
    }
}
