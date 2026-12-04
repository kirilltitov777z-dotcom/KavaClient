package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.util.FriendManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * BetterCrosshair — свой прицел: цвет меняется, когда на враге.
 */
public class BetterCrosshair extends Module {

    private final BooleanSetting friendGreen = new BooleanSetting("Друг зелёный", true);

    public BetterCrosshair() {
        super("BetterCrosshair", "Прицел с подсветкой цели", Category.RENDER);
        addSettings(friendGreen);
    }

    @Override
    public void onHudRender(DrawContext ctx, int mouseX, int mouseY) {
        if (mc.player == null) {
            return;
        }

        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int color = 0xFFFFFFFF;

        HitResult hit = mc.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.ENTITY && hit instanceof EntityHitResult entityHit) {
            Entity entity = entityHit.getEntity();
            if (entity instanceof LivingEntity living && living.isAlive()) {
                String name = living.getName().getString();
                if (FriendManager.isFriend(name)) {
                    color = friendGreen.getValue() ? 0xFF55FF55 : 0xFFFFFFFF;
                } else if (living instanceof net.minecraft.entity.player.PlayerEntity) {
                    color = 0xFFFF5A5A;
                } else {
                    color = 0xFFFFC800;
                }
            }
        }

        int len = 5;
        int thick = 1;
        // 4 луча
        ctx.fill(cx - len, cy - thick, cx - 2, cy + thick, color);
        ctx.fill(cx + 2, cy - thick, cx + len, cy + thick, color);
        ctx.fill(cx - thick, cy - len, cx + thick, cy - 2, color);
        ctx.fill(cx - thick, cy + 2, cx + thick, cy + len, color);
        // точка по центру
        ctx.fill(cx, cy, cx + 1, cy + 1, color);
    }
}
