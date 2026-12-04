package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.ModeSetting;

/**
 * Jesus — ходьба по воде/лаве: пока игрок в жидкости, держим его на поверхности.
 */
public class Jesus extends Module {

    private final ModeSetting mode = new ModeSetting("Режим", "Твердый",
            "Твердый", "Прыжки");

    public Jesus() {
        super("Jesus", "Ходьба по жидкостям", Category.MOVEMENT);
        addSettings(mode);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        boolean inWater = mc.player.isTouchingWater();
        boolean inLava = mc.player.isInLava();
        if (!inWater && !inLava) {
            return;
        }

        var velocity = mc.player.getVelocity();

        if (mode.is("Прыжки")) {
            // как по суше: подпрыгиваем на поверхности
            if (mc.player.isOnGround() || velocity.y <= 0.05D) {
                mc.player.setVelocity(velocity.x, 0.42D, velocity.z);
            }
            return;
        }

        // Твердый: гасим падение, держим на уровне поверхности
        mc.player.setVelocity(velocity.x, Math.max(velocity.y, 0.0D), velocity.z);
        mc.player.fallDistance = 0.0F;
        if (velocity.y < 0.0D) {
            mc.player.setVelocity(velocity.x, 0.0D, velocity.z);
        }
        // чуть держим над водой, пока ввод есть
        if (kava.client.util.MoveUtil.moving()) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.05D, mc.player.getVelocity().z);
        }
    }
}
