package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;

/**
 * FastLadder — быстрый спуск/подъём по лестницам и vines.
 */
public class FastLadder extends Module {

    private final SliderSetting multiplier = new SliderSetting("Множитель", 2.0F, 1.2F, 5.0F, 0.1F);

    public FastLadder() {
        super("FastLadder", "Быстрые лестницы/лианы", Category.MOVEMENT);
        addSettings(multiplier);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (!mc.player.isClimbing()) {
            return;
        }

        var velocity = mc.player.getVelocity();
        double factor = multiplier.getValue();

        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(velocity.x, Math.abs(velocity.y) * factor + 0.15D, velocity.z);
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(velocity.x, -Math.abs(velocity.y) * factor - 0.15D, velocity.z);
        } else {
            mc.player.setVelocity(velocity.x, velocity.y * factor, velocity.z);
        }
    }
}
