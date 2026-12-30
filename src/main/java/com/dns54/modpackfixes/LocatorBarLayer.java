package com.dns54.modpackfixes;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Draws VanillaBackport's locator bar as a regular GUI layer above the experience level, matching
 * the 1.21.6 draw order. See {@code VanillaBackportLocatorBarMixin} for why it has to move.
 */
public final class LocatorBarLayer {
    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(ModpackFixes.MOD_ID, "locator_bar");

    private static Renderer renderer;

    private LocatorBarLayer() {}

    /** Implemented on VanillaBackport's LocatorBarRenderer by the mixin. */
    public interface Renderer {
        void modpackFixes$renderLocatorBar(GuiGraphics graphics);
    }

    public static void setRenderer(Renderer instance) {
        renderer = instance;
    }

    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, ID, LocatorBarLayer::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (renderer == null || minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        renderer.modpackFixes$renderLocatorBar(graphics);
    }
}
