package com.animemagic.ascension.client;

import com.animemagic.ascension.AnimeMagicAscension;
import com.animemagic.ascension.item.ArcaneFocusItem;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public final class ArcaneKeyHandler {
    private static final KeyMapping OPEN_ABILITY_MENU = new KeyMapping(
            "key.animemagic.open_ability_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.animemagic");

    private ArcaneKeyHandler() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ArcaneKeyHandler::registerKeys);
        NeoForge.EVENT_BUS.addListener(ArcaneKeyHandler::onClientTick);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_ABILITY_MENU);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_ABILITY_MENU.consumeClick()) {
            if (minecraft.player == null || minecraft.screen != null) continue;
            if (minecraft.player.getMainHandItem().getItem() instanceof ArcaneFocusItem
                    || minecraft.player.getOffhandItem().getItem() instanceof ArcaneFocusItem) {
                minecraft.setScreen(new AbilityMenuScreen());
            }
        }
    }
}