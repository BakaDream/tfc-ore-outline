package dev.dream.tfcoreoutline;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = TFCOreOutline.MOD_ID, value = Dist.CLIENT)
public final class OreOutlineClient
{
    private static final OreOutlineState STATE = new OreOutlineState();
    private static final ResourceLocation SUMMARY_LAYER = ResourceLocation.fromNamespaceAndPath(TFCOreOutline.MOD_ID, "summary");
    private static final ResourceLocation CROSSHAIR_LAYER = ResourceLocation.fromNamespaceAndPath(TFCOreOutline.MOD_ID, "crosshair_ore");

    private OreOutlineClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event)
    {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null)
        {
            STATE.reset();
            return;
        }
        STATE.tick();
    }

    @SubscribeEvent
    public static void onLevelUnload(Unload event)
    {
        STATE.reset();
    }

    @SubscribeEvent
    public static void onPlayerTick(EntityTickEvent.Post event)
    {
        if (event.getEntity() == Minecraft.getInstance().player)
        {
            STATE.tickBehavior();
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
    {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof LocalPlayer player)
        {
            STATE.tryScan(event.getLevel(), player, event.getPos());
        }
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event)
    {
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = minecraft.player;
        if (minecraft.level == null || player == null || minecraft.screen != null || !player.isShiftKeyDown())
        {
            return;
        }
        if (!STATE.isTriggerItem(player.getMainHandItem()))
        {
            return;
        }
        if (event.getScrollDeltaY() == 0)
        {
            return;
        }
        STATE.adjustRadius(event.getScrollDeltaY() > 0 ? 1 : -1);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event)
    {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_BAR, SUMMARY_LAYER, OreHud::renderSummary);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, CROSSHAIR_LAYER, (graphics, deltaTracker) -> {
            OreHud.renderCrosshair(graphics, deltaTracker);
            OreHud.renderRange(graphics, deltaTracker);
        });
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event)
    {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
        {
            OreOutlineRenderer.render(event);
        }
    }

    static OreOutlineState state()
    {
        return STATE;
    }

    static BlockPos crosshairTarget(Minecraft minecraft)
    {
        if (minecraft.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
        {
            return hit.getBlockPos();
        }
        return null;
    }
}
