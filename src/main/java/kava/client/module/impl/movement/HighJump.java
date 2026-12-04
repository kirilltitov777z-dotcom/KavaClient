package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;

/**
 * HighJump — выше прыгает: добавляет вертикальную скорость при прыжке с земли.
 */
public class HighJump extends Module {

    private final SliderSetting power = new SliderSetting("Сила", 0.6F, 0.42F, 2.0F, 0.05F);

    public HighJump() {
        super("HighJump", "Высокий прыжок", Category.MOVEMENT);
        addSettings(power);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (!mc.options.jumpKey.isPressed() || !mc.player.isOnGround()) {
            return;
        }
        // ванильный прыжок даёт 0.42 — перекрываем сразу после него
        double y = mc.player.getVelocity().y;
        if (y > 0.0D && y <= 0.43D) {
            mc.player.setVelocity(mc.player.getVelocity().x, power.getValue(), mc.player.getVelocity().z);
        } else if (y <= 0.0D) {
            mc.player.setVelocity(mc.player.getVelocity().x, power.getValue(), mc.player.getVelocity().z);
        }
    }
}
