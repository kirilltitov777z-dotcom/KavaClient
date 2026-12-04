package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.FriendManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Radar — мини-карта игроков в углу экрана, точки поворачиваются вместе с головой.
 */
public class Radar extends Module {

    private final SliderSetting size = new SliderSetting("Размер", 60.0F, 40.0F, 120.0F, 5.0F);
    private final SliderSetting range = new SliderSetting("Дальность", 64.0F, 16.0F, 128.0F, 8.0F);

    public Radar() {
        super("Radar", "Мини-карта игроков", Category.RENDER);
        addSettings(size, range);
    }

    @Override
    public void onHudRender(DrawContext ctx, int mouseX, int mouseY) {
        if (mc.player == null || mc.world == null) {
            return;
        }

        TextRenderer fr = mc.textRenderer;
        int w = size.getValue().intValue();
        int x = 8;
        int y = 26;
        int cx = x + w / 2;
        int cy = y + w / 2;

        // фон + рамка
        ctx.fill(x - 1, y - 1, x + w + 1, y + w + 1, 0xAA000000);
        ctx.fill(x, y, x + w, y + w, 0x55000000);
        // крест-оси
        ctx.fill(cx, y, cx + 1, y + w, 0x44FFFFFF);
        ctx.fill(x, cy, x + w, cy + 1, 0x44FFFFFF);

        double yawRad = Math.toRadians(mc.player.getYaw());
        float sin = (float) Math.sin(yawRad);
        float cos = (float) Math.cos(yawRad);

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive()) {
                continue;
            }
            Vec3d d = p.getPos().subtract(mc.player.getPos());
            double dist = Math.sqrt(d.x * d.x + d.z * d.z);
            if (dist > range.getValue()) {
                continue;
            }

            // поворот относительно взгляда игрока
            float rx = (float) (d.x * cos - d.z * sin);
            float rz = (float) (d.x * sin + d.z * cos);
            float scale = (w / 2.0F - 3.0F) / (float) range.getValue();
            int px = cx + (int) (rx * scale);
            int py = cy + (int) (rz * scale);
            if (px < x + 2 || px > x + w - 3 || py < y + 2 || py > y + w - 3) {
                continue;
            }

            boolean friend = FriendManager.isFriend(p.getName().getString());
            int color = friend ? 0xFF55FF55 : (p.isInvisible() ? 0xFFFFAA00 : 0xFFFF5A5A);
            ctx.fill(px - 2, py - 2, px + 2, py + 2, color);
        }

        // подпись
        String label = "Radar " + range.getValue().intValue() + "m";
        ctx.drawText(fr, label, x, y + w + 2, 0xFF9AA4B2, false);
    }
}
