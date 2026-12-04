package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.ModeSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.MoveUtil;

/**
 * Speed — разгон на земле (Bunny-Hop / стрейф).
 */
public class Speed extends Module {

    private final ModeSetting mode = new ModeSetting("Режим", "BunnyHop",
            "BunnyHop", "Strafe", "Настройка");
    private final SliderSetting multiplier = new SliderSetting("Множитель", 1.6F, 1.1F, 4.0F, 0.1F);

    public Speed() {
        super("Speed", "Ускорение движения", Category.MOVEMENT);
        addSettings(mode, multiplier);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.player.isSneaking() || mc.player.isGliding() || mc.player.getVehicle() != null) {
            return;
        }
        if (!MoveUtil.moving()) {
            return;
        }

        double base = MoveUtil.speedXZ();
        if (base < 1.0E-4) {
            // стоим — считаем базовую скорость от ходьбы
            base = 0.1D;
        }

        if (mode.is("BunnyHop")) {
            if (mc.player.isOnGround()) {
                MoveUtil.hop(0.42D);
            }
            double target = 0.6D * multiplier.getValue();
            MoveUtil.setSpeed(Math.max(target, base * multiplier.getValue()));
        } else if (mode.is("Strafe")) {
            double target = 0.55D * multiplier.getValue();
            MoveUtil.setSpeed(Math.max(target, base * multiplier.getValue()));
        } else {
            MoveUtil.setSpeed(base * multiplier.getValue());
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            MoveUtil.setSpeed(0.2D);
        }
    }
}
