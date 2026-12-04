package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;

/**
 * ElytraFly — управляемый полёт на элитре: направление взгляда, скорость по слайдеру.
 */
public class ElytraFly extends Module {

    private final SliderSetting speed = new SliderSetting("Скорость", 2.0F, 0.5F, 6.0F, 0.1F);
    private final SliderSetting vertical = new SliderSetting("Верт. скорость", 1.0F, 0.2F, 3.0F, 0.1F);

    public ElytraFly() {
        super("ElytraFly", "Полёт на элитре", Category.MOVEMENT);
        addSettings(speed, vertical);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (!mc.player.isGliding()) {
            return;
        }

        var look = mc.player.getRotationVector();
        double multiplier = speed.getValue() * 0.1D;

        double y = 0.0D;
        if (mc.options.jumpKey.isPressed()) {
            y = vertical.getValue() * 0.1D;
        } else if (mc.options.sneakKey.isPressed()) {
            y = -vertical.getValue() * 0.1D;
        } else {
            y = look.y * multiplier;
        }

        mc.player.setVelocity(look.x * multiplier, y, look.z * multiplier);
        mc.player.fallDistance = 0.0F;
    }

    @Override
    protected void onDisable() {
        if (mc.player != null && mc.player.isGliding()) {
            mc.player.setVelocity(mc.player.getVelocity().x, -0.05D, mc.player.getVelocity().z);
        }
    }
}
