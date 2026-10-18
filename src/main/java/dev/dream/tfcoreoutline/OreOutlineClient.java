package dev.dream.tfcoreoutline;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = TFCOreOutline.MOD_ID, value = Dist.CLIENT)
public final class OreOutlineClient
{
    private static final OreOutlineState STATE = new OreOutlineState();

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
    public static void onRenderLevel(RenderLevelStageEvent event)
    {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES)
        {
            OreOutlineRenderer.render(event);
        }
    }

    static OreOutlineState state()
    {
        return STATE;
    }
}
