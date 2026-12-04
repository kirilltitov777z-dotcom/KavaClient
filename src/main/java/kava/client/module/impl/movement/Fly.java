package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.ModeSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.MoveUtil;

/**
 * Fly — полёт (Bunny/Creative/Velocity).
 */
public class Fly extends Module {

    private final ModeSetting mode = new ModeSetting("Режим", "Creative",
            "Creative", "Bunny", "Velocity");
    private final SliderSetting speed = new SliderSetting("Скорость", 2.0F, 0.5F, 10.0F, 0.5F);

    public Fly() {
        super("Fly", "Полёт", Category.MOVEMENT);
        addSettings(mode, speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }

        if (mode.is("Creative") && mc.player.getAbilities().allowFlying) {
            // обычный креативный полёт — просто разгоняем
            MoveUtil.setSpeed(speed.getValue() * 0.1D);
            return;
        }

        if (mode.is("Velocity")) {
            var look = mc.player.getRotationVector();
            double multiplier = speed.getValue() * 0.1D;
            mc.player.setVelocity(look.x * multiplier, look.y * multiplier, look.z * multiplier);
            return;
        }

        // Bunny: горизонталь по вводу, вертикаль по пробелу/шифту
        double s = speed.getValue() * 0.1D;
        var input = mc.player.input;
        float fwd = input.movementForward;
        float side = input.movementSideways;
        var v = mc.player.movementInputToVelocity(new net.minecraft.util.math.Vec3d(side, 0.0D, fwd),
                mc.player.getYaw(), (float) s);

        double y = 0.0D;
        if (mc.options.jumpKey.isPressed()) {
            y = s;
        } else if (mc.options.sneakKey.isPressed()) {
            y = -s;
        }
        mc.player.setVelocity(v.x, y, v.z);
        mc.player.fallDistance = 0.0F;
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.0D, mc.player.getVelocity().z);
        }
    }
}
