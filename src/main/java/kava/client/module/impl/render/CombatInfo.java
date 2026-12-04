package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.impl.combat.KillAura;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/**
 * CombatInfo — панель с текущей целью: имя, дистанция, здоровье.
 */
public class CombatInfo extends Module {

    public CombatInfo() {
        super("CombatInfo", "Информация о цели", Category.RENDER);
    }

    @Override
    public void onHudRender(DrawContext ctx, int mouseX, int mouseY) {
        LivingEntity target = KillAura.getTarget();
        if (mc.player == null || target == null || !target.isAlive()) {
            return;
        }

        TextRenderer fr = mc.textRenderer;
        Vec3d eye = mc.player.getEyePos();
        double dist = eye.distanceTo(target.getPos());
        int hp = (int) Math.ceil(target.getHealth());

        String name = target.getName().getString();
        String line1 = name + "  " + String.format("%.1fm", dist);
        String line2 = "HP " + hp;

        int w = Math.max(fr.getWidth(line1), fr.getWidth(line2)) + 14;
        int x = mc.getWindow().getScaledWidth() - w - 8;
        int y = 30;

        ctx.fill(x - 1, y - 1, x + w + 1, y + 27, 0xAA000000);
        ctx.fill(x, y, x + 3, y + 26, 0xFFFF5A5A);
        ctx.drawTextWithShadow(fr, line1, x + 7, y + 3, 0xFFFFFFFF);
        ctx.drawTextWithShadow(fr, line2, x + 7, y + 14, hp > 6 ? 0xFF7CFF7C : 0xFFFF5A5A);
    }
}
