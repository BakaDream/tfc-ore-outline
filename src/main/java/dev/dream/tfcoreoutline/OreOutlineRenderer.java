package dev.dream.tfcoreoutline;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

final class OreOutlineRenderer
{
    private OreOutlineRenderer() {}

    static void render(RenderLevelStageEvent event)
    {
        final OreOutlineState state = OreOutlineClient.state();
        final Minecraft minecraft = Minecraft.getInstance();
        final Level level = minecraft.level;
        if (level == null || !state.visible() || !state.hasHits())
        {
            return;
        }
        final Vec3 camera = event.getCamera().getPosition();
        final PoseStack poseStack = event.getPoseStack();
        final MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        final VertexConsumer consumer = buffers.getBuffer(OreOutlineRenderTypes.OUTLINE_LINES);
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        final Matrix4f matrix = poseStack.last().pose();
        RenderSystem.lineWidth((float) OreOutlineConfig.LINE_WIDTH.get().doubleValue());
        for (OreScanner.Hit hit : state.hits())
        {
            if (!isValid(level, hit))
            {
                continue;
            }
            final int color = OreColors.color(hit.resource());
            drawBox(matrix, consumer, hit.pos(), color);
        }
        buffers.endBatch(OreOutlineRenderTypes.OUTLINE_LINES);
        poseStack.popPose();
    }

    private static boolean isValid(Level level, OreScanner.Hit hit)
    {
        return level.hasChunkAt(hit.pos()) && level.getBlockState(hit.pos()).getBlock() == hit.block();
    }

    private static void drawBox(Matrix4f matrix, VertexConsumer consumer, BlockPos pos, int color)
    {
        final float r = ((color >> 16) & 0xFF) / 255f;
        final float g = ((color >> 8) & 0xFF) / 255f;
        final float b = (color & 0xFF) / 255f;
        final float a = ((color >>> 24) & 0xFF) / 255f;
        final float x0 = pos.getX();
        final float y0 = pos.getY();
        final float z0 = pos.getZ();
        final float x1 = x0 + 1;
        final float y1 = y0 + 1;
        final float z1 = z0 + 1;

        edge(matrix, consumer, x0, y0, z0, x1, y0, z0, r, g, b, a);
        edge(matrix, consumer, x1, y0, z0, x1, y0, z1, r, g, b, a);
        edge(matrix, consumer, x1, y0, z1, x0, y0, z1, r, g, b, a);
        edge(matrix, consumer, x0, y0, z1, x0, y0, z0, r, g, b, a);
        edge(matrix, consumer, x0, y1, z0, x1, y1, z0, r, g, b, a);
        edge(matrix, consumer, x1, y1, z0, x1, y1, z1, r, g, b, a);
        edge(matrix, consumer, x1, y1, z1, x0, y1, z1, r, g, b, a);
        edge(matrix, consumer, x0, y1, z1, x0, y1, z0, r, g, b, a);
        edge(matrix, consumer, x0, y0, z0, x0, y1, z0, r, g, b, a);
        edge(matrix, consumer, x1, y0, z0, x1, y1, z0, r, g, b, a);
        edge(matrix, consumer, x1, y0, z1, x1, y1, z1, r, g, b, a);
        edge(matrix, consumer, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void edge(Matrix4f matrix, VertexConsumer consumer, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a)
    {
        consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a).setNormal(0, 1, 0);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setNormal(0, 1, 0);
    }
}
