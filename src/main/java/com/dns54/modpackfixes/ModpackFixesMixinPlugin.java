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
import org.objectweb.asm.tree.FieldNode;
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
    private static final String LODESTONE_RENDER_HANDLER =
            "team/lodestar/lodestone/handlers/LodestoneRenderHandler";
    private static final String LODESTONE_BUFFER_SOURCE =
            "team/lodestar/lodestone/systems/rendering/buffer/LodestoneBufferSource";
    private static final String LODESTONE_PARTICLE_RENDER_TYPE =
            "team/lodestar/lodestone/systems/particle/render_types/LodestoneWorldParticleRenderType";
    private static final String KUBEJS_HIGHLIGHT_RENDERER =
            "dev/latvian/mods/kubejs/client/highlight/HighlightRenderer";
    private static final String VELVET_DEPTH_MIXIN =
            "dev/cammiescorner/velvet/mixin/client/gl/DepthRenderTargetMixin";
    private static final String LIONFISH_ENTITY_MIXIN = "com/github/L_Ender/lionfishapi/mixin/EntityMixin";
    private static final String ELYSIUM_TRANSFORMER_HELPER =
            "net/jadenxgamer/elysium_api/impl/core/datadriven/%s/properties_transformer/%sPropertiesTransformerHelper";
    private static final String SABLE_SODIUM_MIXIN =
            "dev/ryanhcode/sable/mixin/sublevel_render/impl/sodium/SodiumWorldRendererMixin";
    static final String ASYNCPARTICLES_CHUNK_SECTION_MIXIN =
            "neoforge.fun.qu_an.minecraft.asyncparticles.client.mixin.off_thread_access.MixinLevelChunkSection";
    static final String ASYNCPARTICLES_TICKER_THREAD =
            "neoforge/fun/qu_an/minecraft/asyncparticles/client/core/particle/tick/AsyncTickerThread";
    private static final String MINECRAFT_DESC = "(Lnet/minecraft/client/Minecraft;)V";
    private static final String GUI_GRAPHICS_DESC = "(Lnet/minecraft/client/gui/GuiGraphics;)V";

    private static Boolean replaceAsyncParticlesChunkReads;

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
            case "ScorchfulPointsOfInterestMixin" -> isModLoaded("scorchful");
            case "ExposureKubeJSCompatMixin" -> isModLoaded("exposure") && isModLoaded("kubejs");
            case "JsonBomStripMixin" -> isModLoaded("farmers_spell");
            case "ApothicCombatTooltipMixin" -> isModLoaded("apothiccombat") && isModLoaded("bettercombat");
            case "AccessoriesSodiumVertexWriterMixin" -> shouldApplyAccessoriesSodiumFix();
            case "AccessoriesInventoryButtonMixin" -> isModLoaded("accessories") && isModLoaded("aether");
            case "VanillaBackportLocatorBarMixin" -> shouldApplyLocatorBarFix();
            case "AethersDelightStoveMixin" -> shouldApplyHolystoneStoveFix();
            case "FlywheelGlFenceMixin" -> isModLoaded("flywheel");
            case "IronsSpellsInvisibilityMixin" -> isModLoaded("irons_spellbooks");
            case "LodestoneDepthCopyMixin", "LodestoneBufferUseMixin", "LodestoneParticleUseMixin" ->
                    shouldApplyLodestoneDepthFix();
            case "KubeJSHighlightMixin" -> shouldApplyKubeJSHighlightFix();
            case "FieldGuideJadeMixin" -> isModLoaded("fieldguide") && isModLoaded("jade");
            case "AetherCapeMixin" -> isModLoaded("aether");
            case "VelvetDepthCopyMixin" -> shouldApplyVelvetDepthFix();
            case "LionfishFluidCollisionMixin" -> shouldApplyLionfishFluidFix();
            case "ElysiumBlockTransformerMixin", "ElysiumBlockMarkerMixin" ->
                    shouldApplyElysiumFix("block", "Block");
            case "ElysiumItemTransformerMixin", "ElysiumItemMarkerMixin" ->
                    shouldApplyElysiumFix("item", "Item");
            case "SableEmptyLayerMixin" -> shouldApplySableLayerFix();
            case "AsyncParticlesChunkReadMixin" -> shouldReplaceAsyncParticlesChunkReads();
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

    /** All three or none: without both markers the copy would be skipped while it is needed. */
    private static boolean shouldApplyLodestoneDepthFix() {
        if (!isModLoaded("lodestone")) {
            return false;
        }
        ClassNode handler = readClassNode("lodestone", LODESTONE_RENDER_HANDLER);
        ClassNode bufferSource = readClassNode("lodestone", LODESTONE_BUFFER_SOURCE);
        ClassNode particleType = readClassNode("lodestone", LODESTONE_PARTICLE_RENDER_TYPE);
        return handler != null
                && bufferSource != null
                && particleType != null
                && hasMethod(handler, "copyDepthBuffer", "(Lcom/mojang/blaze3d/pipeline/RenderTarget;)V")
                && hasMethod(bufferSource, "getBuffer",
                        "(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
                && hasMethod(particleType, "begin",
                        "(Lcom/mojang/blaze3d/vertex/Tesselator;Lnet/minecraft/client/renderer/texture/TextureManager;)"
                                + "Lcom/mojang/blaze3d/vertex/BufferBuilder;");
    }

    private static boolean shouldApplyKubeJSHighlightFix() {
        if (!isModLoaded("kubejs")) {
            return false;
        }
        ClassNode renderer = readClassNode("kubejs", KUBEJS_HIGHLIGHT_RENDERER);
        return renderer != null
                && hasMethod(renderer, "clearBuffers", MINECRAFT_DESC)
                && hasMethod(renderer, "updateDepth", MINECRAFT_DESC)
                && hasField(renderer, "actualKey", "Z")
                && hasField(renderer, "hoveredSlots", "Ljava/util/Set;")
                && hasField(renderer, "highlightedEntities", "Lit/unimi/dsi/fastutil/objects/Reference2IntMap;")
                && hasField(renderer, "highlightedBlocks", "Lit/unimi/dsi/fastutil/longs/Long2IntMap;");
    }

    private static boolean shouldApplyVelvetDepthFix() {
        if (!isModLoaded("velvet")) {
            return false;
        }
        ClassNode velvetMixin = readClassNode("velvet", VELVET_DEPTH_MIXIN);
        return velvetMixin != null
                && hasMethod(velvetMixin, "getStillDepthMap", "()I")
                && hasMethod(velvetMixin, "freezeDepthMap", "()V");
    }

    private static boolean shouldApplyLionfishFluidFix() {
        if (!isModLoaded("lionfishapi")) {
            return false;
        }
        ClassNode entityMixin = readClassNode("lionfishapi", LIONFISH_ENTITY_MIXIN);
        return entityMixin != null
                && hasMethod(entityMixin, "fluidCollision",
                        "(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;");
    }

    private static boolean shouldApplyElysiumFix(String packageName, String className) {
        if (!isModLoaded("elysium_api")) {
            return false;
        }
        ClassNode helper = readClassNode("elysium_api", ELYSIUM_TRANSFORMER_HELPER.formatted(packageName, className));
        return helper != null
                && hasMethod(helper, "getTransformer")
                && hasMethod(helper, "loadAndMergeTransformers")
                && hasMethod(helper, "invalidateCache");
    }

    private static boolean shouldApplySableLayerFix() {
        if (!isModLoaded("sable") || !isModLoaded("sodium")) {
            return false;
        }
        ClassNode sodiumMixin = readClassNode("sable", SABLE_SODIUM_MIXIN);
        return sodiumMixin != null
                && hasMethod(sodiumMixin, "sable$drawRenderSources",
                        "(Lnet/minecraft/client/renderer/RenderType;"
                                + "Lnet/caffeinemc/mods/sodium/client/render/chunk/ChunkRenderMatrices;DDD"
                                + "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V");
    }

    /** Also decides whether AsyncParticles' own mixin is cancelled, so exactly one of the two applies. */
    static boolean shouldReplaceAsyncParticlesChunkReads() {
        if (replaceAsyncParticlesChunkReads == null) {
            replaceAsyncParticlesChunkReads = isModLoaded("asyncparticles")
                    && readClassNode("asyncparticles", ASYNCPARTICLES_CHUNK_SECTION_MIXIN.replace('.', '/')) != null
                    && readClassNode("asyncparticles", ASYNCPARTICLES_TICKER_THREAD) != null;
        }
        return replaceAsyncParticlesChunkReads;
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

    private static boolean hasMethod(ClassNode node, String name) {
        return node.methods != null && node.methods.stream().anyMatch(method -> name.equals(method.name));
    }

    private static boolean hasField(ClassNode node, String name, String desc) {
        if (node.fields == null) {
            return false;
        }
        for (FieldNode field : node.fields) {
            if (name.equals(field.name) && desc.equals(field.desc)) {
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
