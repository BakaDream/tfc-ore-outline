package dev.dream.tfcoreoutline;

import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

final class OreOutlineState
{
    private final List<OreScanner.Hit> hits = new ArrayList<>();
    private OreScanner.ScanResult result = OreScanner.ScanResult.empty();
    private int remainingTicks = 0;
    private int scanCooldownTicks = 0;
    private int rangeHudTicks = 0;
    private int sessionGeneration = 0;
    private ResourceLocation lastTriggerItem = null;

    void reset()
    {
        sessionGeneration++;
        hits.clear();
        result = OreScanner.ScanResult.empty();
        remainingTicks = 0;
        scanCooldownTicks = 0;
        rangeHudTicks = 0;
    }

    void tick()
    {
        if (scanCooldownTicks > 0)
        {
            scanCooldownTicks--;
        }
        if (rangeHudTicks > 0)
        {
            rangeHudTicks--;
        }
        if (remainingTicks <= 0)
        {
            return;
        }
        remainingTicks--;
        if (remainingTicks == 0)
        {
            finish();
        }
    }

    void tickBehavior()
    {
        final ResourceLocation configured = ResourceLocation.tryParse(OreOutlineConfig.TRIGGER_ITEM.get());
        if (configured != null && !configured.equals(lastTriggerItem))
        {
            lastTriggerItem = configured;
            finish();
        }
    }

    void tryScan(Level level, LocalPlayer player, BlockPos clickedPos)
    {
        if (scanCooldownTicks > 0 || !level.isClientSide() || !isTriggerItem(player.getMainHandItem()))
        {
            return;
        }
        if (!OreOutlineConfig.TRIGGER_WHILE_SNEAKING.get() && player.isShiftKeyDown())
        {
            return;
        }
        final int radius = OreOutlineConfig.normalizedRadius();
        final int generation = ++sessionGeneration;
        final OreScanner.ScanResult scanned = OreScanner.scan(level, clickedPos, radius, Integer.MAX_VALUE);
        if (generation != sessionGeneration)
        {
            return;
        }
        player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), OreOutlineConfig.COOLDOWN_TICKS.get());
        finish();
        result = scanned;
        hits.addAll(scanned.hits().values());
        remainingTicks = OreOutlineConfig.OUTLINE_DURATION_TICKS.get();
        scanCooldownTicks = OreOutlineConfig.COOLDOWN_TICKS.get();
    }

    void adjustRadius(int delta)
    {
        final int min = Math.min(OreOutlineConfig.MIN_RADIUS.get(), OreOutlineConfig.MAX_RADIUS.get());
        final int max = Math.max(OreOutlineConfig.MIN_RADIUS.get(), OreOutlineConfig.MAX_RADIUS.get());
        final int next = Math.clamp(OreOutlineConfig.RADIUS.get() + delta, min, max);
        OreOutlineConfig.RADIUS.set(next);
        rangeHudTicks = OreOutlineConfig.RANGE_HUD_DURATION_TICKS.get();
    }

    void finish()
    {
        hits.clear();
        result = OreScanner.ScanResult.empty();
        remainingTicks = 0;
    }

    boolean visible()
    {
        return remainingTicks > 0;
    }

    boolean hasHits()
    {
        return !hits.isEmpty();
    }

    List<OreScanner.Hit> hits()
    {
        return Collections.unmodifiableList(hits);
    }

    OreScanner.ScanResult result()
    {
        return result;
    }

    int rangeHudTicks()
    {
        return rangeHudTicks;
    }

    boolean isTriggerItem(ItemStack stack)
    {
        final ResourceLocation id = ResourceLocation.tryParse(OreOutlineConfig.TRIGGER_ITEM.get());
        return id != null && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(id);
    }

    OreScanner.Hit hitAt(Level level, BlockPos pos)
    {
        for (OreScanner.Hit hit : hits)
        {
            if (hit.pos().equals(pos) && isValidNow(level, hit))
            {
                return hit;
            }
        }
        return null;
    }

    private boolean isValidNow(Level level, OreScanner.Hit hit)
    {
        if (!level.hasChunkAt(hit.pos()))
        {
            return false;
        }
        final BlockState state = level.getBlockState(hit.pos());
        return state.getBlock() == hit.block() && OreResource.byBlock(state.getBlock()) == hit.resource();
    }
}
