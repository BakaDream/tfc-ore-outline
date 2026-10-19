package dev.dream.tfcoreoutline;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class OreHud
{
    private OreHud() {}

    static void renderRange(GuiGraphics graphics, DeltaTracker deltaTracker)
    {
        final Minecraft minecraft = Minecraft.getInstance();
        if (OreOutlineClient.state().rangeHudTicks() <= 0 || minecraft.player == null)
        {
            return;
        }
        final Component text = Component.translatable("hud.tfc_ore_outline.range", OreOutlineConfig.normalizedRadius());
        final int x = graphics.guiWidth() / 2;
        final int y = graphics.guiHeight() / 2 + 18;
        graphics.drawCenteredString(minecraft.font, text, x, y, 0xFFFFFFFF);
    }
}
