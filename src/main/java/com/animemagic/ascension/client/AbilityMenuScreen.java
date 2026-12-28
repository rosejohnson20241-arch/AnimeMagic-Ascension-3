package com.animemagic.ascension.client;

import com.animemagic.ascension.item.ArcaneFocusItem;
import com.animemagic.ascension.network.SelectSpellPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;
import net.neoforged.neoforge.network.PacketDistributor;

public class AbilityMenuScreen extends Screen {
    private static final int COLUMNS = 3;
    private static final int BUTTON_WIDTH = 104;
    private static final int BUTTON_HEIGHT = 18;
    private static final int GAP = 5;

    public AbilityMenuScreen() {
        super(Component.literal("Ascendant Ability Menu"));
    }

    @Override
    protected void init() {
        int totalWidth = COLUMNS * BUTTON_WIDTH + (COLUMNS - 1) * GAP;
        int left = (this.width - totalWidth) / 2;
        int top = Math.max(38, (this.height - 250) / 2);
        for (int i = 0; i < ArcaneFocusItem.spellCount(); i++) {
            final int spell = i;
            int column = i % COLUMNS;
            int row = i / COLUMNS;
            int x = left + column * (BUTTON_WIDTH + GAP);
            int y = top + row * (BUTTON_HEIGHT + 4);
            String label = (i + 1) + ". " + ArcaneFocusItem.spellName(i);
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                ArcaneFocusItem.setClientSelectedSpell(spell);
                PacketDistributor.sendToServer(new SelectSpellPayload(spell));
                Minecraft.getInstance().setScreen(null);
            }).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int panelWidth = 365;
        int panelHeight = 276;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xEE100D20);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFFB56CFF);
        graphics.drawCenteredString(this.font, Component.literal("✦  ASCENDANT ABILITIES  ✦"),
                this.width / 2, top + 12, 0xFFFFE7A8);
        graphics.drawCenteredString(this.font, Component.literal("Choose an ability • Press V or ESC to close"),
                this.width / 2, top + 26, 0xFFBFA8E8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}