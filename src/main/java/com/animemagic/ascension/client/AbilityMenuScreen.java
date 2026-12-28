package com.animemagic.ascension.client;

import com.animemagic.ascension.item.ArcaneFocusItem;
import net.minecraft.world.item.ItemStack;
import com.animemagic.ascension.network.SelectSpellPayload;
import com.animemagic.ascension.network.SelectTechniquePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class AbilityMenuScreen extends Screen {
    private static final int COLUMNS = 3;
    private static final int TILE_WIDTH = 158;
    private static final int TILE_HEIGHT = 20;
    private static final int TILE_GAP = 5;
    private static final int[] ELEMENT_COLORS = {
            0xFF65D9FF, 0xFF9B75FF, 0xFFFF5D73, 0xFF8CE7FF, 0xFFFFA64D,
            0xFF9BE8FF, 0xFFFFE45C, 0xFFFF874D, 0xFFB69CFF, 0xFF9DFFD7,
            0xFFFF8B3D, 0xFFB17CFF, 0xFF79DFFF, 0xFFFFD76A, 0xFF9D65D8,
            0xFFFFF18A, 0xFF72E6FF, 0xFFE6A1FF, 0xFF73E7C0, 0xFFB8F4FF,
            0xFFFF8D4D, 0xFFB58AFF, 0xFFFFB36B, 0xFF9B7CFF, 0xFFB56CFF,
            0xFF7DEBFF, 0xFF8CFFB2, 0xFFFF956B, 0xFFFFE08A, 0xFFFFD36E
    };

    private final int[] spells;
    private final String staffName;
    private int focusedPosition;

    public AbilityMenuScreen() {
        super(Component.literal("Ascendant Ability Menu"));
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player != null && minecraft.player.getMainHandItem().getItem() instanceof ArcaneFocusItem
                ? minecraft.player.getMainHandItem()
                : minecraft.player != null ? minecraft.player.getOffhandItem() : ItemStack.EMPTY;
        this.spells = ArcaneFocusItem.spellIndices(held);
        this.staffName = ArcaneFocusItem.staffDisplayName(held);
        int selected = ArcaneFocusItem.getClientSelectedSpell();
        for (int i = 0; i < this.spells.length; i++) {
            if (this.spells[i] == selected) this.focusedPosition = i;
        }
    }

    private int panelLeft() {
        return (this.width - 520) / 2;
    }

    private int panelTop() {
        return (this.height - 330) / 2;
    }

    private int tileX(int index) {
        return panelLeft() + 14 + (index % COLUMNS) * (TILE_WIDTH + TILE_GAP);
    }

    private int tileY(int index) {
        return panelTop() + 72 + (index / COLUMNS) * (TILE_HEIGHT + 5);
    }

    private int spellColor(int index) {
        return ELEMENT_COLORS[Math.floorMod(index, ELEMENT_COLORS.length)];
    }

    private void chooseSpell(int spell) {
        ArcaneFocusItem.setClientSelectedSpell(spell);
        PacketDistributor.sendToServer(new SelectSpellPayload(spell));
        Minecraft.getInstance().setScreen(null);
    }

    private void chooseTechnique(int technique) {
        ArcaneFocusItem.setClientSelectedTechnique(technique);
        PacketDistributor.sendToServer(new SelectTechniquePayload(technique));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);

        int left = panelLeft();
        int top = panelTop();
        int selected = Math.floorMod(ArcaneFocusItem.getClientSelectedSpell(), ArcaneFocusItem.spellCount());
        int selectedColor = spellColor(selected);

        // Dark enchanted panel with a bright elemental border.
        graphics.fill(left - 2, top - 2, left + 522, top + 332, 0xAA05030D);
        graphics.fill(left, top, left + 520, top + 330, 0xF0141025);
        graphics.fill(left, top, left + 520, top + 3, 0xFFB56CFF);
        graphics.fill(left, top + 3, left + 2, top + 330, 0xFF6845A8);
        graphics.fill(left + 518, top + 3, left + 520, top + 330, 0xFF6845A8);

        graphics.drawCenteredString(this.font, Component.literal("✦  " + staffName.toUpperCase() + " ABILITIES  ✦"),
                this.width / 2, top + 9, 0xFFFFE7A8);
        graphics.drawCenteredString(this.font, Component.literal("Choose a spell  •  ESC to close"),
                this.width / 2, top + 23, 0xFFBFA8E8);

        // A small staff-and-crystal preview that changes colour with the selected ability.
        int staffX = left + 478;
        graphics.fill(staffX + 8, top + 10, staffX + 12, top + 39, 0xFFB88B55);
        graphics.fill(staffX + 5, top + 7, staffX + 15, top + 17, selectedColor);
        graphics.fill(staffX + 7, top + 5, staffX + 13, top + 19, 0x99FFFFFF);
        graphics.fill(staffX + 6, top + 38, staffX + 14, top + 41, 0xFFFFD98A);

        graphics.drawString(this.font,
                Component.literal("SELECTED: " + ArcaneFocusItem.spellName(selected)),
                left + 14, top + 33, selectedColor, false);
        int technique = ArcaneFocusItem.getClientSelectedTechnique();
        graphics.drawString(this.font, Component.literal("CHOOSE TECHNIQUE:"), left + 14, top + 45, 0xFFBFA8E8, false);
        int[] techniqueColors = {0xFF9EDCFF, 0xFFC9A8FF, 0xFFFFD08A};
        for (int i = 0; i < 3; i++) {
            int x = left + 14 + i * 164;
            boolean activeTechnique = technique == i;
            graphics.fill(x, top + 57, x + 158, top + 70, activeTechnique ? 0xFF493365 : 0xFF211A32);
            graphics.fill(x, top + 57, x + 2, top + 70, techniqueColors[i]);
            if (activeTechnique) {
                graphics.fill(x + 2, top + 57, x + 158, top + 58, techniqueColors[i]);
                graphics.fill(x + 2, top + 69, x + 158, top + 70, techniqueColors[i]);
            }
            String label = (i + 1) + ": " + ArcaneFocusItem.techniqueName(selected, i);
            graphics.drawString(this.font, Component.literal(label), x + 6, top + 60,
                    activeTechnique ? 0xFFFFFFFF : techniqueColors[i], false);
        }

        for (int i = 0; i < spells.length; i++) {
            int x = tileX(i);
            int y = tileY(i);
            boolean hovered = mouseX >= x && mouseX < x + TILE_WIDTH
                    && mouseY >= y && mouseY < y + TILE_HEIGHT;
            int spell = spells[i];
            boolean active = spell == selected;
            boolean focused = i == focusedPosition;
            int accent = spellColor(spell);

            graphics.fill(x, y, x + TILE_WIDTH, y + TILE_HEIGHT,
                    active ? 0xFF493365 : (hovered || focused) ? 0xFF302747 : 0xFF1E1930);
            graphics.fill(x, y, x + 3, y + TILE_HEIGHT, accent);
            if (active || focused) {
                int outline = active ? accent : 0xFFBFA8E8;
                graphics.fill(x + 3, y, x + TILE_WIDTH, y + 1, outline);
                graphics.fill(x + 3, y + TILE_HEIGHT - 1, x + TILE_WIDTH, y + TILE_HEIGHT, outline);
            }
            String label = (i + 1) + ". " + ArcaneFocusItem.spellName(spell);
            graphics.drawString(this.font, Component.literal(label), x + 9, y + 6,
                    active || hovered ? 0xFFFFFFFF : 0xFFD6CDE8, false);
            if (active) {
                graphics.drawString(this.font, Component.literal("✦"), x + TILE_WIDTH - 12, y + 6, accent, false);
            }
        }

        graphics.drawCenteredString(this.font,
                Component.literal("CLICK TECHNIQUE OR PRESS 1 / 2 / 3  •  CLICK SPELL OR ENTER"),
                this.width / 2, top + 320, 0xFF9E91B8);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 263 || keyCode == 265) {
            this.focusedPosition = Math.floorMod(this.focusedPosition - 1, this.spells.length);
            return true;
        }
        if (keyCode == 262 || keyCode == 264) {
            this.focusedPosition = Math.floorMod(this.focusedPosition + 1, this.spells.length);
            return true;
        }
        if (keyCode >= 49 && keyCode <= 51) {
            chooseTechnique(keyCode - 49);
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            chooseSpell(this.spells[this.focusedPosition]);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = panelLeft();
            int top = panelTop();
            if (mouseY >= top + 57 && mouseY < top + 70) {
                for (int technique = 0; technique < 3; technique++) {
                    int x = left + 14 + technique * 164;
                    if (mouseX >= x && mouseX < x + 158) {
                        chooseTechnique(technique);
                        return true;
                    }
                }
            }
            for (int i = 0; i < spells.length; i++) {
                int x = tileX(i);
                int y = tileY(i);
                if (mouseX >= x && mouseX < x + TILE_WIDTH
                        && mouseY >= y && mouseY < y + TILE_HEIGHT) {
                    chooseSpell(spells[i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
