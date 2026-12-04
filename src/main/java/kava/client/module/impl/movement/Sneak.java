package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;

/**
 * Sneak — автоматический шифк (держит SHIFT), опционально только при движении.
 */
public class Sneak extends Module {

    private final BooleanSetting onlyMoving = new BooleanSetting("Только в движении", true);
    private final BooleanSetting openGui = new BooleanSetting("Работать в GUI", false);

    public Sneak() {
        super("Sneak", "Автоматический шифк", Category.MOVEMENT);
        addSettings(onlyMoving, openGui);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (!openGui.getValue() && mc.currentScreen != null) {
            mc.options.sneakKey.setPressed(false);
            return;
        }
        if (onlyMoving.getValue() && !kava.client.util.MoveUtil.moving() && !mc.options.sneakKey.isPressed()) {
            return;
        }
        mc.player.setSneaking(true);
        mc.options.sneakKey.setPressed(true);
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) {
            mc.options.sneakKey.setPressed(false);
        }
        if (mc.player != null) {
            mc.player.setSneaking(false);
        }
    }
}
