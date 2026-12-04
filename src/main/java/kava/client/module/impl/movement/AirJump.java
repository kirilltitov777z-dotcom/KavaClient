package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;

/**
 * AirJump — позволяет прыгнуть в воздухе (второй прыжок).
 */
public class AirJump extends Module {

    private final SliderSetting power = new SliderSetting("Сила", 0.42F, 0.2F, 1.0F, 0.05F);

    private boolean wasJumpPressed;

    public AirJump() {
        super("AirJump", "Прыжок в воздухе", Category.MOVEMENT);
        addSettings(power);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        boolean pressed = mc.options.jumpKey.isPressed();
        boolean edge = pressed && !wasJumpPressed;
        wasJumpPressed = pressed;

        if (!edge || mc.player.isOnGround()) {
            return;
        }
        // в воздухе — даём вертикальный импульс (только при нажатии, один за клик)
        if (mc.player.getVelocity().y < 0.6D) {
            mc.player.setVelocity(mc.player.getVelocity().x, power.getValue(), mc.player.getVelocity().z);
            mc.player.fallDistance = 0.0F;
        }
    }

    @Override
    protected void onDisable() {
        wasJumpPressed = false;
    }
}
