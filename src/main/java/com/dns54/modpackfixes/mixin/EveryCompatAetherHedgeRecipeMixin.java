package com.dns54.modpackfixes.mixin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Every Compat finds Ascended Quark's blocks by name, but five Aether hedges are named differently
 * (crystal_hedge / crystal_skyroot_hedge), so both mods add them with the same ingredients. Makes
 * Every Compat's recipe load only while Ascended Quark's is off. Its hedges stay registered, so ones
 * already placed in a world are kept.
 */
@Mixin(targets = "net.mehvahdjukaar.every_compat.modules.neoforge.quark.QuarkModule", remap = false)
public abstract class EveryCompatAetherHedgeRecipeMixin {
    @Unique
    private static final Set<String> modpackFixes$DUPLICATE_HEDGES = Set.of(
            "everycomp:q/aether/crystal_hedge",
            "everycomp:q/aether/crystal_fruit_hedge",
            "everycomp:q/aether/golden_oak_hedge",
            "everycomp:q/aether/holiday_hedge",
            "everycomp:q/aether/decorated_holiday_hedge"
    );

    @ModifyExpressionValue(
            method = "createHedgeRecipe",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;getBytes()[B", remap = false),
            remap = false
    )
    private byte[] modpackFixes$preferAscendedQuark(byte[] recipe, @Local(argsOnly = true) Block hedge) {
        if (!modpackFixes$DUPLICATE_HEDGES.contains(BuiltInRegistries.BLOCK.getKey(hedge).toString())) {
            return recipe;
        }
        JsonObject flag = new JsonObject();
        flag.addProperty("type", "zeta:flag");
        flag.addProperty("flag", "skyroot_quark_blocks");
        JsonObject not = new JsonObject();
        not.addProperty("type", "neoforge:not");
        not.add("value", flag);
        JsonObject json = JsonParser.parseString(new String(recipe, StandardCharsets.UTF_8)).getAsJsonObject();
        json.getAsJsonArray("neoforge:conditions").add(not);
        return json.toString().getBytes(StandardCharsets.UTF_8);
    }
}
