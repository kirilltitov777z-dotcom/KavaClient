package kava.client.util;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Рендер-хелперы: коробки/линии/текст в мире (камера-релатив) + хелперы инвентаря.
 */
public final class RenderUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private RenderUtil() {
    }

    public static boolean ready(WorldRenderContext ctx) {
        return ctx != null && ctx.consumers() != null && ctx.matrixStack() != null && ctx.camera() != null;
    }

    /** Каркасная коробка в мире. Координаты камера-релатив, как требует consumer мира. */
    public static void box(WorldRenderContext ctx, Box box, float r, float g, float b, float a) {
        if (!ready(ctx)) {
            return;
        }
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer buffer = ctx.consumers().getBuffer(RenderLayer.getLines());
        VertexRendering.drawBox(ctx.matrixStack(), buffer,
                box.minX - cam.x, box.minY - cam.y, box.minZ - cam.z,
                box.maxX - cam.x, box.maxY - cam.y, box.maxZ - cam.z,
                r, g, b, a);
    }

    /** Настоящая линия между двумя точками мира (камера-релатив внутри). */
    public static void line(WorldRenderContext ctx, Vec3d from, Vec3d to, float r, float g, float b, float a) {
        if (!ready(ctx)) {
            return;
        }
        Vec3d cam = ctx.camera().getPos();
        double x1 = from.x - cam.x;
        double y1 = from.y - cam.y;
        double z1 = from.z - cam.z;
        double x2 = to.x - cam.x;
        double y2 = to.y - cam.y;
        double z2 = to.z - cam.z;

        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4) {
            return;
        }
        float nx = (float) (dx / len);
        float ny = (float) (dy / len);
        float nz = (float) (dz / len);

        VertexConsumer buffer = ctx.consumers().getBuffer(RenderLayer.getLines());
        var entry = ctx.matrixStack().peek();
        buffer.vertex(entry, (float) x1, (float) y1, (float) z1).color(r, g, b, a).normal(entry, nx, ny, nz);
        buffer.vertex(entry, (float) x2, (float) y2, (float) z2).color(r, g, b, a).normal(entry, nx, ny, nz);
    }

    /** Текст-наметка в мире: поворачивается к камере, видна сквозь стены. */
    public static void text(WorldRenderContext ctx, Text text, Vec3d worldPos, float scale, int color) {
        if (!ready(ctx)) {
            return;
        }
        Vec3d cam = ctx.camera().getPos();
        MatrixStack matrices = ctx.matrixStack();
        matrices.push();
        matrices.translate(worldPos.x - cam.x, worldPos.y - cam.y, worldPos.z - cam.z);
        matrices.multiply(ctx.camera().getRotation());
        matrices.scale(-0.025F * scale, -0.025F * scale, 0.025F * scale);

        int width = mc.textRenderer.getWidth(text);
        VertexConsumerProvider consumers = ctx.consumers();
        mc.textRenderer.draw(text, -width / 2.0F, 0.0F, color, false,
                matrices.peek().getPositionMatrix(), consumers,
                TextRenderer.TextLayerType.SEE_THROUGH, 0, 15728880);
        matrices.pop();
    }

    /** Экранная заливка (для HUD-модулей). */
    public static void rect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + h, color);
    }
}
