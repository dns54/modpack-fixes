package com.dns54.modpackfixes;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Reads Field Guide's server config without a compile-time dependency on the mod. */
public final class FieldGuideHelper {
    private static final MethodHandle HIDE_UNDISCOVERED_IN_JADE = find();

    private FieldGuideHelper() {}

    private static MethodHandle find() {
        try {
            Class<?> config = Class.forName("com.evandev.fieldguide.config.ServerConfig");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            MethodHandle get = lookup.findStatic(config, "get", MethodType.methodType(config));
            MethodHandle field = lookup.findGetter(config, "hideUndiscoveredInJade", boolean.class);
            return MethodHandles.filterReturnValue(get, field);
        } catch (ReflectiveOperationException | LinkageError e) {
            ModpackFixes.LOGGER.warn("Field Guide's config changed, leaving its Jade check alone", e);
            return null;
        }
    }

    /** Returns true if the setting can't be read, so that Field Guide then behaves as it ships. */
    public static boolean hidesUndiscoveredInJade() {
        if (HIDE_UNDISCOVERED_IN_JADE == null) {
            return true;
        }
        try {
            return (boolean) HIDE_UNDISCOVERED_IN_JADE.invokeExact();
        } catch (Throwable t) {
            return true;
        }
    }
}
