package com.dns54.modpackfixes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class ModpackFixesMixinPlugin implements IMixinConfigPlugin {
    private static final String SODIUM_VERTEX_BUFFER_WRITER =
            "net/caffeinemc/mods/sodium/api/vertex/buffer/VertexBufferWriter";
    private static final String SODIUM_PUSH_NAME = "sodium$push";
    private static final String SODIUM_PUSH_DESC =
            "(Lorg/lwjgl/system/MemoryStack;JILcom/mojang/blaze3d/vertex/VertexFormat;)V";
    private static final String ACCESSORIES_MPOATV_CONSUMER =
            "io/wispforest/accessories/client/MPOATVConstructingVertexConsumer";
    private static final String ACCESSORIES_MPOATV_SODIUM_MIXIN =
            "io/wispforest/accessories/mixin/sodium/MPOATVConstructingVertexConsumerMixin_SodiumImpl";
    private static final String VANILLABACKPORT_LOCATOR_BAR_RENDERER =
            "com/blackgear/vanillabackport/client/api/modules/waypoints/LocatorBarRenderer";
    private static final String FARMERSDELIGHT_ITEM_UTILS =
            "vectorwing/farmersdelight/common/utility/ItemUtils";
    private static final String ITEM_HANDLER_PREDICATE_DESC = "(Lnet/neoforged/neoforge/items/IItemHandler;)Z";
    private static final String GUI_GRAPHICS_DESC = "(Lnet/minecraft/client/gui/GuiGraphics;)V";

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
            case "JsonBomStripMixin" -> isModLoaded("farmers_spell");
            case "ApothicCombatTooltipMixin" -> isModLoaded("apothiccombat") && isModLoaded("bettercombat");
            case "AccessoriesSodiumVertexWriterMixin" -> shouldApplyAccessoriesSodiumFix();
            case "AccessoriesInventoryButtonMixin" -> isModLoaded("accessories") && isModLoaded("aether");
            case "VanillaBackportLocatorBarMixin" -> shouldApplyLocatorBarFix();
            case "AethersDelightStoveMixin" -> shouldApplyHolystoneStoveFix();
            case "AscendedQuarkAntiOverlapMixin", "EveryCompatAetherHedgeRecipeMixin" ->
                    isModLoaded("ascended_quark") && isModLoaded("everycomp");
            case "FlywheelGlFenceMixin" -> isModLoaded("flywheel");
            default -> true;
        };
    }

    private static boolean shouldApplyLocatorBarFix() {
        if (!isModLoaded("vanillabackport")) {
            return false;
        }
        ClassNode rendererNode = readClassNode("vanillabackport", VANILLABACKPORT_LOCATOR_BAR_RENDERER);
        return rendererNode != null
                && hasMethod(rendererNode, "bootstrap", "()V")
                && hasMethod(rendererNode, "renderBackground", GUI_GRAPHICS_DESC)
                && hasMethod(rendererNode, "renderWaypoints", GUI_GRAPHICS_DESC)
                && hasMethod(rendererNode, "shouldHideBackgroundForHud", "()Z");
    }

    private static boolean shouldApplyHolystoneStoveFix() {
        if (!isModLoaded("aethersdelight") || !isModLoaded("farmersdelight")) {
            return false;
        }
        ClassNode itemUtilsNode = readClassNode("farmersdelight", FARMERSDELIGHT_ITEM_UTILS);
        return itemUtilsNode != null
                && !hasMethod(itemUtilsNode, "isInventoryEmpty", ITEM_HANDLER_PREDICATE_DESC);
    }

    private static boolean shouldApplyAccessoriesSodiumFix() {
        if (!isModLoaded("accessories") || !isModLoaded("sodium") || isModLoaded("accessories_sodium_fix")) {
            return false;
        }
        ClassNode writerNode = readClassNode("sodium", SODIUM_VERTEX_BUFFER_WRITER);
        if (writerNode == null || !hasMethod(writerNode, SODIUM_PUSH_NAME, SODIUM_PUSH_DESC)) {
            return false;
        }
        ClassNode consumerNode = readClassNode("accessories", ACCESSORIES_MPOATV_CONSUMER);
        if (consumerNode == null || hasMethod(consumerNode, SODIUM_PUSH_NAME, SODIUM_PUSH_DESC)) {
            return false;
        }
        ClassNode accessoriesSodiumMixin = readClassNode("accessories", ACCESSORIES_MPOATV_SODIUM_MIXIN);
        if (accessoriesSodiumMixin != null) {
            if (hasMethod(accessoriesSodiumMixin, SODIUM_PUSH_NAME, SODIUM_PUSH_DESC)) {
                return false;
            }
            return implementsInterface(accessoriesSodiumMixin, SODIUM_VERTEX_BUFFER_WRITER);
        }
        return implementsInterface(consumerNode, SODIUM_VERTEX_BUFFER_WRITER);
    }

    private static ClassNode readClassNode(String modId, String internalName) {
        String resourcePath = internalName + ".class";
        String[] segments = resourcePath.split("/");
        LoadingModList modList = LoadingModList.get();
        ModFileInfo primaryModFile = modList != null ? modList.getModFileById(modId) : null;
        ClassNode node = readClassNodeFromModFile(primaryModFile, segments);
        if (node != null) {
            return node;
        }
        try (InputStream in = MixinService.getService().getResourceAsStream(resourcePath)) {
            if (in != null) {
                return parseClassHeader(in);
            }
        } catch (IOException | RuntimeException ignored) {
        }
        if (modList != null) {
            for (ModFileInfo otherModFile : modList.getModFiles()) {
                if (otherModFile == primaryModFile) {
                    continue;
                }
                node = readClassNodeFromModFile(otherModFile, segments);
                if (node != null) {
                    return node;
                }
            }
        }
        return null;
    }

    private static ClassNode readClassNodeFromModFile(ModFileInfo modFile, String[] segments) {
        if (modFile == null || modFile.getFile() == null) {
            return null;
        }
        try {
            Path path = modFile.getFile().findResource(segments);
            if (Files.isRegularFile(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    return parseClassHeader(in);
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return null;
    }

    private static ClassNode parseClassHeader(InputStream in) throws IOException {
        ClassNode node = new ClassNode();
        new ClassReader(in).accept(
                node,
                ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES
        );
        return node;
    }

    private static boolean hasMethod(ClassNode node, String name, String desc) {
        if (node.methods == null) {
            return false;
        }
        for (MethodNode method : node.methods) {
            if (name.equals(method.name) && desc.equals(method.desc)) {
                return true;
            }
        }
        return false;
    }

    private static boolean implementsInterface(ClassNode node, String internalInterfaceName) {
        return node.interfaces != null && node.interfaces.contains(internalInterfaceName);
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
