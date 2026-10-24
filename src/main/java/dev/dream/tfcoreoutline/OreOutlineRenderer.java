package dev.dream.tfcoreoutline;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL11;

/**
 * Draws plain DEBUG_LINES with the position-color shader and fully explicit
 * matrices, the same approach XRay uses: it does not depend on the stage's
 * posestack (empty in vanilla) or on leftover shader uniforms, which are not
 * stable under render pipelines such as Sodium.
 */
final class OreOutlineRenderer
{
    private static VertexBuffer buffer;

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
        final MeshData mesh = buildMesh(state, level);
        if (mesh == null)
        {
            return;
        }
        if (buffer == null)
        {
            buffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        }
        buffer.bind();
        buffer.upload(mesh);
        VertexBuffer.unbind();

        final Vec3 cameraPos = event.getCamera().getPosition();
        final PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.mulPose(event.getModelViewMatrix());
        poseStack.translate((float) -cameraPos.x, (float) -cameraPos.y, (float) -cameraPos.z);

        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.depthFunc(GL11.GL_ALWAYS);

        buffer.bind();
        buffer.drawWithShader(poseStack.last().pose(), event.getProjectionMatrix(), RenderSystem.getShader());
        VertexBuffer.unbind();

        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();

        poseStack.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    private static MeshData buildMesh(OreOutlineState state, Level level)
    {
        final Tesselator tesselator = Tesselator.getInstance();
        final var builder = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        boolean any = false;
        for (OreScanner.Hit hit : state.hits())
        {
            if (!isValid(level, hit))
            {
                continue;
            }
            final int color = OreColors.color(hit.resource());
            drawBox(builder, hit.pos(), color);
            any = true;
        }
        return any ? builder.build() : null;
    }

    private static boolean isValid(Level level, OreScanner.Hit hit)
    {
        return level.hasChunkAt(hit.pos()) && level.getBlockState(hit.pos()).getBlock() == hit.block();
    }

    private static void drawBox(com.mojang.blaze3d.vertex.BufferBuilder builder, BlockPos pos, int color)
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

        edge(builder, x0, y0, z0, x1, y0, z0, r, g, b, a);
        edge(builder, x1, y0, z0, x1, y0, z1, r, g, b, a);
        edge(builder, x1, y0, z1, x0, y0, z1, r, g, b, a);
        edge(builder, x0, y0, z1, x0, y0, z0, r, g, b, a);
        edge(builder, x0, y1, z0, x1, y1, z0, r, g, b, a);
        edge(builder, x1, y1, z0, x1, y1, z1, r, g, b, a);
        edge(builder, x1, y1, z1, x0, y1, z1, r, g, b, a);
        edge(builder, x0, y1, z1, x0, y1, z0, r, g, b, a);
        edge(builder, x0, y0, z0, x0, y1, z0, r, g, b, a);
        edge(builder, x1, y0, z0, x1, y1, z0, r, g, b, a);
        edge(builder, x1, y0, z1, x1, y1, z1, r, g, b, a);
        edge(builder, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void edge(com.mojang.blaze3d.vertex.BufferBuilder builder, float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, float a)
    {
        builder.addVertex(x0, y0, z0).setColor(r, g, b, a);
        builder.addVertex(x1, y1, z1).setColor(r, g, b, a);
    }
}
