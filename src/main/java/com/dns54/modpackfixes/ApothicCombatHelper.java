package com.dns54.modpackfixes;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class ApothicCombatHelper {
    private static final String TWO_HANDED_KEY = "item.held.two_handed";
    private static final String HAND_PREFIX = "item.modifiers";
    private static final MethodHandle GET_ATTRIBUTES;
    private static final MethodHandle IS_TWO_HANDED;
    private static volatile boolean failed;

    static {
        MethodHandle getAttributes = null;
        MethodHandle isTwoHanded = null;
        try {
            Class<?> registryCls = Class.forName("net.bettercombat.logic.WeaponRegistry");
            Class<?> attributesCls = Class.forName("net.bettercombat.api.WeaponAttributes");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            getAttributes = lookup.findStatic(
                    registryCls,
                    "getAttributes",
                    MethodType.methodType(attributesCls, ItemStack.class)
            ).asType(MethodType.methodType(Object.class, ItemStack.class));
            isTwoHanded = lookup.findVirtual(
                    attributesCls,
                    "isTwoHanded",
                    MethodType.methodType(boolean.class)
            ).asType(MethodType.methodType(boolean.class, Object.class));
        } catch (Throwable t) {
            ModpackFixes.LOGGER.warn("Could not bind Better Combat WeaponAttributes for Apothic Combat tooltip fix: {}", t.toString());
        }
        GET_ATTRIBUTES = getAttributes;
        IS_TWO_HANDED = isTwoHanded;
    }

    private ApothicCombatHelper() {}

    public static void appendTwoHandedTooltipIfMissing(ItemTooltipEvent event) {
        if (failed || GET_ATTRIBUTES == null || IS_TWO_HANDED == null) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        try {
            Object attributes = GET_ATTRIBUTES.invokeExact(stack);
            if (attributes == null || !(boolean) IS_TWO_HANDED.invokeExact(attributes)) {
                return;
            }
            List<Component> lines = event.getToolTip();
            int firstHandLine = -1;
            for (int i = 0; i < lines.size(); i++) {
                Component line = lines.get(i);
                if (line != null && line.getContents() instanceof TranslatableContents translatable) {
                    String key = translatable.getKey();
                    if (TWO_HANDED_KEY.equals(key)) {
                        return;
                    }
                    if (firstHandLine == -1 && key.startsWith(HAND_PREFIX)) {
                        firstHandLine = i;
                    }
                }
            }
            if (firstHandLine > 0) {
                lines.add(firstHandLine, Component.translatable(TWO_HANDED_KEY).withStyle(ChatFormatting.GRAY));
            }
        } catch (Throwable t) {
            failed = true;
            ModpackFixes.LOGGER.error("Failed to restore Better Combat Two-Handed tooltip for Apothic Combat", t);
        }
    }
}
