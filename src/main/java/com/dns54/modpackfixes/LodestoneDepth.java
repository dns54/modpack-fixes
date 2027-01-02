package com.dns54.modpackfixes;

/** Tracks whether any Lodestone effect was drawn since Lodestone last copied the scene depth. */
public final class LodestoneDepth {
    private static volatile boolean needed;

    private LodestoneDepth() {}

    public static void markNeeded() {
        needed = true;
    }

    public static boolean consume() {
        boolean result = needed;
        needed = false;
        return result;
    }
}
