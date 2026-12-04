package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import net.minecraft.client.option.KeyBinding;

/**
 * AutoWalk — держит движение вперёд, пока модуль включён.
 */
public class AutoWalk extends Module {

    private final BooleanSetting stopWhenJump = new BooleanSetting("Стоп при прыжке", true);

    public AutoWalk() {
        super("AutoWalk", "Автоход вперёд", Category.MOVEMENT);
        addSettings(stopWhenJump);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (stopWhenJump.getValue() && mc.options.jumpKey.isPressed()) {
            mc.options.forwardKey.setPressed(false);
            return;
        }
        mc.options.forwardKey.setPressed(true);
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) {
            mc.options.forwardKey.setPressed(false);
        }
    }
}
