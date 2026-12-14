package com.dns54.modpackfixes;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class ModpackFixesMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String simpleName = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        return switch (simpleName) {
            case "FrostifulLivingEntitySyncMixin", "FrostifulEntityTypesMixin" -> isModLoaded("frostiful");
            case "ScorchfulPointsOfInterestMixin" -> isModLoaded("scorchful");
            case "ExposureKubeJSCompatMixin" -> isModLoaded("exposure") && isModLoaded("kubejs");
            case "EmiJemiTagCategoryMixin", "JeiInternalPluginMixin" -> isModLoaded("emi") && isModLoaded("jei");
            case "JsonBomStripMixin" -> isModLoaded("farmers_spell");
            case "ApothicCombatTooltipMixin" -> isModLoaded("apothiccombat") && isModLoaded("bettercombat");
            case "ApothEnchHealingSlotMixin" -> isModLoaded("apothic_enchanting");
            case "CccreateRecipeFixMixin" -> isModLoaded("cccreate") && isModLoaded("create") && isModLoaded("computercraft");
            default -> true;
        };
    }

    private static boolean isModLoaded(String modId) {
        LoadingModList modList = LoadingModList.get();
        return modList != null && modList.getModFileById(modId) != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
