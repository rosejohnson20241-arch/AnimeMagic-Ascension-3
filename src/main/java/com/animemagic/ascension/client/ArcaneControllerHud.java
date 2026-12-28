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
    private static final String[] SPELLS = {
        "Astral Burst", "Void Step", "Crimson Arc", "Celestial Guard",
        "Solar Lance", "Frost Nova", "Thunderclap", "Dragon's Breath",
        "Moonfall", "Spirit Rain", "Inferno Wheel", "Phantom Rush",
        "Aether Shield", "Starfall", "Shadow Snare", "Radiant Pulse",
        "Comet Breaker", "Wind Cutter", "Soul Siphon", "Glacial Spear",
        "Meteor Crash", "Arcane Torrent", "Phoenix Rise", "Gravity Well",
        "Eclipse Wave", "Prismatic Storm", "Spirit Bloom", "Dragon Nova",
        "Heaven's Judgement", "Ascension"
    };

    private ArcaneControllerHud() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ArcaneControllerHud::registerLayers);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(AnimeMagicAscension.MOD_ID, "arcane_controller"),
                (graphics, deltaTracker) -> {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player == null || minecraft.options.hideGui) return;
                    ItemStack main = minecraft.player.getMainHandItem();
                    ItemStack off = minecraft.player.getOffhandItem();
                    if (!(main.getItem() instanceof ArcaneFocusItem) && !(off.getItem() instanceof ArcaneFocusItem)) return;

                    int selected = Math.floorMod(ArcaneFocusItem.getClientSelectedSpell(), SPELLS.length);
                    int left = 10;
                    int top = 28;
                    int panelWidth = 250;
                    int panelHeight = 94;
                    graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xCC100D20);
                    graphics.fill(left, top, left + panelWidth, top + 2, 0xFFB56CFF);
                    ItemStack heldStaff = main.getItem() instanceof ArcaneFocusItem ? main : off;
                    String staffName = ArcaneFocusItem.staffDisplayName(heldStaff);
                    graphics.drawString(minecraft.font, Component.literal("✦ " + staffName.toUpperCase()), left + 8, top + 7, 0xFFE7C8FF, false);
                    graphics.drawString(minecraft.font, Component.literal("Selected: " + SPELLS[selected]), left + 8, top + 22, 0xFFFFE7A8, false);
                    graphics.drawString(minecraft.font, Component.literal("Technique: " + ArcaneFocusItem.techniqueName(selected, ArcaneFocusItem.getClientSelectedTechnique())), left + 8, top + 36, 0xFFFFD98A, false);
                    graphics.fill(left + 8, top + 49, left + panelWidth - 8, top + 50, 0x887F69A8);
                    graphics.drawString(minecraft.font, Component.literal("V  •  OPEN ABILITY MENU"), left + 8, top + 56, 0xFFBFA8E8, false);
                    graphics.drawString(minecraft.font, Component.literal("RMB: CAST  •  SPRINT + RMB: CYCLE"), left + 8, top + 70, 0xFFBFA8E8, false);

                });
    }
}
