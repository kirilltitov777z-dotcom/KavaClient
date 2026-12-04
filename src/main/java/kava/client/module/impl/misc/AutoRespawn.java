package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;

/**
 * AutoRespawn — автоматический респавн после смерти.
 */
public class AutoRespawn extends Module {

    private final BooleanSetting autoClose = new BooleanSetting("Закрыть экран", true);
    private int cooldown;

    public AutoRespawn() {
        super("AutoRespawn", "Авто-респавн", Category.MISC);
        addSettings(autoClose);
    }

    @Override
    public void onTick() {
        if (mc.player == null || cooldown-- > 0) {
            return;
        }
        if (mc.player.getHealth() > 0.0F) {
            return;
        }
        mc.player.requestRespawn();
        cooldown = 10;

        if (autoClose.getValue() && mc.currentScreen != null) {
            mc.currentScreen.close();
        }
    }
}
