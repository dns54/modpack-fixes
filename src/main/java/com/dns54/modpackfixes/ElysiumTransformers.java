package com.dns54.modpackfixes;

/**
 * Lets blocks and items remember that Elysium API found no property transformer for them. The marker
 * is only valid for the current epoch, which changes whenever Elysium API clears its own cache.
 */
public final class ElysiumTransformers {
    private static volatile Object blockEpoch = new Object();
    private static volatile Object itemEpoch = new Object();

    private ElysiumTransformers() {}

    public static Object blockEpoch() {
        return blockEpoch;
    }

    public static Object itemEpoch() {
        return itemEpoch;
    }

    public static void resetBlocks() {
        blockEpoch = new Object();
    }

    public static void resetItems() {
        itemEpoch = new Object();
    }

    /** Separate interfaces, so that each has one implementor and the JIT can call it directly. */
    public interface MarkedBlock {
        Object modpackFixes$noTransformerEpoch();

        void modpackFixes$setNoTransformerEpoch(Object epoch);
    }

    public interface MarkedItem {
        Object modpackFixes$noTransformerEpoch();

        void modpackFixes$setNoTransformerEpoch(Object epoch);
    }
}
