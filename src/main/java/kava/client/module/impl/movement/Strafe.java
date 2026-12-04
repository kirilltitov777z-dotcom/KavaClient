package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.MoveUtil;

/**
 * Strafe — стрейф-буст: в воздухе скорость не теряется, держится по вводу.
 */
public class Strafe extends Module {

    private final SliderSetting multiplier = new SliderSetting("Множитель", 1.3F, 1.0F, 3.0F, 0.1F);
    private final SliderSetting minSpeed = new SliderSetting("Мин. скорость", 0.28F, 0.1F, 0.6F, 0.01F);

    public Strafe() {
        super("Strafe", "Стрейф в воздухе", Category.MOVEMENT);
        addSettings(multiplier, minSpeed);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.player.isOnGround() || mc.player.isSneaking() || mc.player.getVehicle() != null) {
            return;
        }
        if (!MoveUtil.moving()) {
            return;
        }

        double speed = MoveUtil.speedXZ() * multiplier.getValue();
        if (speed < minSpeed.getValue()) {
            speed = minSpeed.getValue();
        }
        MoveUtil.setSpeed(speed);
    }
}
