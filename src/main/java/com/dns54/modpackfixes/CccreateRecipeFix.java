package com.dns54.modpackfixes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public final class CccreateRecipeFix {
    private static final ResourceLocation COMPUTER_ADVANCED_UPGRADE =
            ResourceLocation.fromNamespaceAndPath("computercraft", "computer_advanced_upgrade");
    private static final ResourceLocation TURTLE_ADVANCED_UPGRADE =
            ResourceLocation.fromNamespaceAndPath("computercraft", "turtle_advanced_upgrade");
    private static final ResourceLocation WIRELESS_MODEM_ADVANCED =
            ResourceLocation.fromNamespaceAndPath("computercraft", "wireless_modem_advanced");

    private CccreateRecipeFix() {}

    public static void patchRecipes(Map<ResourceLocation, JsonElement> recipes) {
        fixComputerAdvancedUpgrade(recipes);
        fixTurtleAdvancedUpgrade(recipes);
        fixWirelessModemAdvanced(recipes);
    }

    private static void fixComputerAdvancedUpgrade(Map<ResourceLocation, JsonElement> recipes) {
        JsonElement element = recipes.get(COMPUTER_ADVANCED_UPGRADE);
        if (element instanceof JsonObject obj
                && obj.get("result") instanceof JsonObject result
                && "computercraft:air".equals(getString(result, "id"))) {
            recipes.remove(COMPUTER_ADVANCED_UPGRADE);
            ModpackFixes.LOGGER.info("Removed broken cccreate recipe {} (invalid output computercraft:air)", COMPUTER_ADVANCED_UPGRADE);
        }
    }

    private static void fixTurtleAdvancedUpgrade(Map<ResourceLocation, JsonElement> recipes) {
        JsonElement element = recipes.get(TURTLE_ADVANCED_UPGRADE);
        if (element instanceof JsonObject obj
                && "create:sequenced_assembly".equals(getString(obj, "type"))
                && obj.get("transitional_item") instanceof JsonObject transitional
                && "computercraft:turtle_advanced".equals(getString(transitional, "id"))) {
            transitional.addProperty("id", "computercraft:turtle_normal");
            ModpackFixes.LOGGER.info("Fixed cccreate recipe {} transitional_item to computercraft:turtle_normal", TURTLE_ADVANCED_UPGRADE);
        }
    }

    private static void fixWirelessModemAdvanced(Map<ResourceLocation, JsonElement> recipes) {
        JsonElement element = recipes.get(WIRELESS_MODEM_ADVANCED);
        if (!(element instanceof JsonObject obj)
                || !"create:sequenced_assembly".equals(getString(obj, "type"))
                || !(obj.get("ingredient") instanceof JsonObject ingredient)
                || !"computercraft:wireless_modem_normal".equals(getString(ingredient, "item"))
                || !(obj.get("transitional_item") instanceof JsonObject transitional)
                || !"create:redstone_link".equals(getString(transitional, "id"))) {
            return;
        }
        transitional.addProperty("id", "computercraft:wireless_modem_normal");
        if (obj.get("sequence") instanceof JsonArray sequence) {
            for (JsonElement stepEl : sequence) {
                if (!(stepEl instanceof JsonObject step)) {
                    continue;
                }
                if (step.get("ingredients") instanceof JsonArray ingredients && !ingredients.isEmpty()
                        && ingredients.get(0) instanceof JsonObject firstIng
                        && "create:redstone_link".equals(getString(firstIng, "item"))) {
                    firstIng.addProperty("item", "computercraft:wireless_modem_normal");
                }
                if (step.get("results") instanceof JsonArray results && !results.isEmpty()
                        && results.get(0) instanceof JsonObject firstRes
                        && "create:redstone_link".equals(getString(firstRes, "id"))) {
                    firstRes.addProperty("id", "computercraft:wireless_modem_normal");
                }
            }
        }
        ModpackFixes.LOGGER.info("Fixed cccreate recipe {} transitional_item and sequence steps to computercraft:wireless_modem_normal", WIRELESS_MODEM_ADVANCED);
    }

    private static String getString(JsonObject obj, String key) {
        JsonElement value = obj.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                ? value.getAsString()
                : null;
    }
}
