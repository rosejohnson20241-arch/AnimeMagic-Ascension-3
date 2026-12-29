package com.animemagic.ascension.client;

import com.animemagic.ascension.AnimeMagicAscension;
import com.animemagic.ascension.item.ArcaneFocusItem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

public final class ArcaneControllerHud {
    private ArcaneControllerHud() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ArcaneControllerHud::registerLayers);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(AnimeMagicAscension.MOD_ID, "void_controller"),
                (graphics, deltaTracker) -> {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player == null || minecraft.options.hideGui) return;
                    ItemStack main = minecraft.player.getMainHandItem();
                    ItemStack off = minecraft.player.getOffhandItem();
                    if (!AnimeMagicAscension.isMagicStaff(main.getItem())
                            && !AnimeMagicAscension.isMagicStaff(off.getItem())) return;

                    int technique = ArcaneFocusItem.getClientSelectedTechnique();
                    int left = 10, top = 28, width = 220, height = 58;
                    graphics.fill(left, top, left + width, top + height, 0xD00A0715);
                    graphics.fill(left, top, left + width, top + 2, 0xFF7137C8);
                    graphics.fill(left, top + 2, left + 3, top + height, 0xFF7137C8);
                    graphics.drawString(minecraft.font, Component.literal("VOID • RIFT ARTS"),
                            left + 9, top + 8, 0xFFDCC8FF, false);
                    graphics.drawString(minecraft.font,
                            Component.literal("Technique: " + ArcaneFocusItem.techniqueName(1, technique)),
                            left + 9, top + 23, 0xFFB99AFF, false);
                    graphics.drawString(minecraft.font, Component.literal("RIGHT CLICK • CAST"),
                            left + 9, top + 39, 0xFFE9E0FF, false);
                    graphics.drawString(minecraft.font, Component.literal("SPRINT + RIGHT CLICK • SWITCH TECHNIQUE"),
                            left + 9, top + 49, 0xFF9D8BBF, false);
                });
    }
}