package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.io.BufferedReader;
import java.io.IOException;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Strips a leading UTF-8 BOM (U+FEFF) when SimpleJsonResourceReloadListener opens JSON data files.
 * Farmer's Spell 'n Spell Book 1.0.7.1 ships 19 advancement JSON files (including root.json) with
 * a UTF-8 BOM, which strict GsonHelper.fromJson rejects with JsonSyntaxException on every reload.
 */
@Mixin(
        value = SimpleJsonResourceReloadListener.class,
        remap = false
)
public abstract class JsonBomStripMixin {
    @WrapOperation(
            method = "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/lang/String;Lcom/google/gson/Gson;Ljava/util/Map;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/packs/resources/Resource;openAsReader()Ljava/io/BufferedReader;"
            ),
            remap = false
    )
    private static BufferedReader modpackFixes$stripUtf8Bom(Resource resource, Operation<BufferedReader> original) throws IOException {
        BufferedReader reader = original.call(resource);
        if (reader == null || !reader.markSupported()) {
            return reader;
        }
        try {
            reader.mark(1);
            if (reader.read() != '\uFEFF') {
                reader.reset();
            }
            return reader;
        } catch (Throwable t) {
            try {
                reader.close();
            } catch (Throwable suppressed) {
                t.addSuppressed(suppressed);
            }
            throw t;
        }
    }
}
