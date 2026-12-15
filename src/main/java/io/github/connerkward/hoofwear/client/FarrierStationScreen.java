package io.github.connerkward.hoofwear.client;

import io.github.connerkward.hoofwear.farrier.FarrierStationMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Repair GUI for the Farrier Station using the vanilla anvil panel layout without an XP or rename bar. */
public class FarrierStationScreen extends ItemCombinerScreen<FarrierStationMenu> {
    private static final ResourceLocation ANVIL_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/anvil.png");
    private static final ResourceLocation TEXT_FIELD_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/text_field_disabled");
    private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/error");
    private static final Component SUBTITLE = Component.translatable("container.tradewind_horseshoes.farrier_station.hint");

    public FarrierStationScreen(FarrierStationMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, ANVIL_LOCATION);
        this.titleLabelX = 60;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        super.renderBg(gui, partialTick, mouseX, mouseY);
        // anvil.png leaves the name-field area as a red placeholder that AnvilScreen always covers with this sprite; without it the
        // panel shows a bright red bar (2026-12-07 client check).
        gui.blitSprite(TEXT_FIELD_SPRITE, this.leftPos + 59, this.topPos + 20, 110, 16);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        super.renderLabels(gui, mouseX, mouseY);
        // Hint sits inside the 110 px field; trimmed so a longer translation cannot run past the panel edge.
        gui.drawString(this.font, this.font.plainSubstrByWidth(SUBTITLE.getString(), 104), 62, 24, 0xE0E0E0, false);
    }

    @Override
    protected void renderErrorIcon(GuiGraphics gui, int leftPos, int topPos) {
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem())
                && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
            gui.blitSprite(ERROR_SPRITE, leftPos + 99, topPos + 45, 28, 21);
        }
    }
}
