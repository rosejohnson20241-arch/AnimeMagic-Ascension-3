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
                    if (!main.is(AnimeMagicAscension.ARCANE_FOCUS.get()) && !off.is(AnimeMagicAscension.ARCANE_FOCUS.get())) return;

                    int selected = Math.floorMod(ArcaneFocusItem.getClientSelectedSpell(), SPELLS.length);
                    int left = 10;
                    int top = 28;
                    int panelWidth = 188;
                    int panelHeight = 132;
                    graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xCC100D20);
                    graphics.fill(left, top, left + panelWidth, top + 2, 0xFFB56CFF);
                    graphics.drawString(minecraft.font, Component.literal("✦ ASCENDANT ARCANA"), left + 8, top + 7, 0xFFE7C8FF, false);
                    graphics.drawString(minecraft.font, Component.literal("Selected: " + SPELLS[selected]), left + 8, top + 21, 0xFFFFE7A8, false);
                    graphics.fill(left + 8, top + 34, left + panelWidth - 8, top + 35, 0x887F69A8);
                    graphics.drawString(minecraft.font, Component.literal("SNEAK + RIGHT CLICK  •  NEXT SPELL"), left + 8, top + 41, 0xFFBFA8E8, false);
                    graphics.drawString(minecraft.font, Component.literal("RIGHT CLICK  •  CAST SPELL"), left + 8, top + 53, 0xFFBFA8E8, false);
                    graphics.drawString(minecraft.font, Component.literal("SPELL CODEX"), left + 8, top + 69, 0xFF75E8FF, false);

                    for (int i = 0; i < 30; i++) {
                        int column = i / 15;
                        int row = i % 15;
                        int x = left + 8 + column * 91;
                        int y = top + 81 + row * 3;
                        if (i == selected) {
                            graphics.fill(x - 2, y - 1, x + 85, y + 9, 0xAA7040A0);
                        }
                        String label = (i + 1) + ". " + SPELLS[i];
                        graphics.drawString(minecraft.font, Component.literal(label), x, y, i == selected ? 0xFFFFFFFF : 0xFFB9B1C8, false);
                    }
                });
    }
}
