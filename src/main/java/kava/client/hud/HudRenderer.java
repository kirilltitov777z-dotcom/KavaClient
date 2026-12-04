package kava.client.hud;

import kava.client.KavaClient;
import kava.client.module.Module;
import kava.client.module.ModuleManager;
import kava.client.module.impl.combat.KillAura;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * HUD: ватермарка с лого, список включённых модулей, инфо о цели.
 */
public class HudRenderer implements net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback {

    private static final int ACCENT = 0xFF8B5CF6;
    private static final int ACCENT_SOFT = 0xFFB794F6;
    private static final int BG = 0xC0101018;
    private static final int TEXT = 0xFFE6E6F2;
    private static final int TEXT_DIM = 0xFF9C9CB8;

    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.options.hudHidden) {
            return;
        }

        var fr = mc.textRenderer;
        int screenW = mc.getWindow().getScaledWidth();
        int screenH = mc.getWindow().getScaledHeight();

        // ===== Лого-ватермарка =====
        String logo = KavaClient.NAME;
        String version = " " + KavaClient.VERSION;
        int logoW = fr.getWidth(logo);
        int verW = fr.getWidth(version);

        ctx.fill(6, 6, 10 + logoW + verW + 8, 20, BG);
        ctx.fill(6, 6, 9, 20, ACCENT);
        // значок "K" в квадрате
        ctx.fill(12, 8, 20, 18, ACCENT);
        ctx.drawText(fr, "K", 14, 9, 0xFFFFFFFF, false);
        ctx.drawText(fr, logo, 24, 9, ACCENT_SOFT, true);
        ctx.drawText(fr, version, 24 + logoW + 2, 9, TEXT_DIM, false);

        // FPS справа вверху
        String fps = mc.getCurrentFps() + " fps";
        int fpsW = fr.getWidth(fps);
        ctx.fill(screenW - fpsW - 14, 6, screenW - 6, 18, BG);
        ctx.drawTextWithShadow(fr, fps, screenW - fpsW - 10, 9, TEXT);

        // ===== Список модулей справа =====
        List<Module> enabled = new ArrayList<>();
        for (Module module : ModuleManager.all()) {
            if (module.isEnabled()) {
                enabled.add(module);
            }
        }
        enabled.sort(Comparator.comparingInt((Module m) -> fr.getWidth(m.getName())).reversed());

        int y = 24;
        int i = 0;
        for (Module module : enabled) {
            String name = module.getName();
            int w = fr.getWidth(name);
            int color = accentFor(i++);
            int x = screenW - w - 14;

            ctx.fill(x - 2, y - 2, screenW - 6, y + 11, BG);
            ctx.fill(screenW - 8, y - 2, screenW - 6, y + 11, color);
            ctx.drawText(fr, name, x + 1, y, color, true);
            y += 13;
        }

        // ===== Инфо о цели KillAura =====
        LivingEntity target = KillAura.getTarget();
        if (target != null && target.isAlive()) {
            String info = String.format("%s  %.1f hp", target.getName().getString(), target.getHealth());
            int w = fr.getWidth(info);
            int x = (screenW - w) / 2;
            int barY = screenH - 26;

            ctx.fill(x - 5, barY - 4, x + w + 5, barY + 11, BG);

            float health = Math.max(0.0F, target.getHealth());
            float maxHealth = Math.max(1.0F, target.getMaxHealth());
            int barW = (int) ((w + 6) * Math.min(1.0F, health / maxHealth));
            ctx.fill(x - 4, barY + 7, x - 4 + barW, barY + 9, health > maxHealth * 0.3F ? ACCENT : 0xFFFF5A5A);

            ctx.drawTextWithShadow(fr, info, x, barY, TEXT);
        }

        // модули со своим HUD (радар, инфо-панели, прицел и т.п.)
        kava.client.module.ModuleManager.onHudRender(ctx, -1, -1);
    }

    private int accentFor(int index) {
        float hue = (index * 0.09F + 0.72F) % 1.0F;
        float saturation = 0.55F;
        float value = 1.0F;

        int i = (int) (hue * 6.0F) % 6;
        float f = hue * 6.0F - (int) (hue * 6.0F);
        float p = value * (1.0F - saturation);
        float q = value * (1.0F - f * saturation);
        float t = value * (1.0F - (1.0F - f) * saturation);

        float r;
        float g;
        float b;
        switch (i) {
            case 0 -> { r = value; g = t; b = p; }
            case 1 -> { r = q; g = value; b = p; }
            case 2 -> { r = p; g = value; b = t; }
            case 3 -> { r = p; g = q; b = value; }
            case 4 -> { r = t; g = p; b = value; }
            default -> { r = value; g = p; b = q; }
        }

        int ri = (int) (r * 255.0F) & 0xFF;
        int gi = (int) (g * 255.0F) & 0xFF;
        int bi = (int) (b * 255.0F) & 0xFF;
        return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
    }
}
