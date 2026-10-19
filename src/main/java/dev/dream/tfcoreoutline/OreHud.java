package dev.dream.tfcoreoutline;

import java.util.List;
import java.util.Map;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

final class OreHud
{
    private OreHud() {}

    static void renderSummary(GuiGraphics graphics, DeltaTracker deltaTracker)
    {
        final Minecraft minecraft = Minecraft.getInstance();
        if (!OreOutlineConfig.SHOW_SUMMARY.get() || minecraft.player == null || !OreOutlineClient.state().visible())
        {
            return;
        }
        final int width = graphics.guiWidth();
        final int y = graphics.guiHeight() - 59;
        final MutableComponent text = Component.translatable("hud.tfc_ore_outline.summary_prefix");
        final List<Map.Entry<OreResource, Integer>> entries = OreScanner.sortedCounts(
            OreOutlineClient.state().result(),
            OreOutlineConfig.MAX_SUMMARY_ENTRIES.get()
        );
        if (entries.isEmpty())
        {
            text.append(Component.translatable("hud.tfc_ore_outline.none"));
        }
        else
        {
            for (int i = 0; i < entries.size(); i++)
            {
                if (i > 0)
                {
                    text.append(Component.literal("、"));
                }
                final Map.Entry<OreResource, Integer> entry = entries.get(i);
                text.append(entry.getKey().displayName())
                    .append(Component.literal(" ×" + entry.getValue()));
            }
            final int hidden = OreOutlineClient.state().result().counts().size() - entries.size();
            if (hidden > 0)
            {
                text.append(Component.translatable("hud.tfc_ore_outline.more", hidden));
            }
        }
        graphics.drawCenteredString(minecraft.font, text, width / 2, y, 0xFFFFFFFF);
    }

    static void renderCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker)
    {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null)
        {
            return;
        }
        final var target = OreOutlineClient.crosshairTarget(minecraft);
        if (target == null)
        {
            return;
        }
        final OreScanner.Hit hit = OreOutlineClient.state().hitAt(minecraft.level, target);
        if (hit == null)
        {
            return;
        }
        final Component text = hit.resource().displayName();
        final int x = graphics.guiWidth() / 2 + 10;
        final int y = graphics.guiHeight() / 2 - 4;
        graphics.drawString(minecraft.font, text, x, y, 0xFFFFFFFF, true);
    }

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
