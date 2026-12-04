package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;

/**
 * NoSlowDown — снимает замедление от использования предмета (лук, щит, еда, кирка).
 * Ванилька умножает скорость через тик — компенсируем прибавкой по вводу.
 */
public class NoSlowDown extends Module {

    private final BooleanSetting sprint = new BooleanSetting("Сохранять спринт", true);
    private final BooleanSetting soulsand = new BooleanSetting("Без замедления песка душ", true);

    public NoSlowDown() {
        super("NoSlowDown", "Без замедления при использовании предметов", Category.MOVEMENT);
        addSettings(sprint, soulsand);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (sprint.getValue() && mc.player.isUsingItem() && kava.client.util.MoveUtil.moving()) {
            // компенсируем ванильное деление скорости (0.2x при использовании)
            var v = mc.player.getVelocity();
            double speed = Math.sqrt(v.x * v.x + v.z * v.z);
            if (speed > 1.0E-3 && speed < 0.3D) {
                kava.client.util.MoveUtil.setSpeed(0.43D);
            }
            if (mc.player.isSprinting() == false) {
                mc.player.setSprinting(true);
            }
        }

        if (soulsand.getValue() && mc.player.isOnGround() && kava.client.util.MoveUtil.moving()) {
            var blockPos = mc.player.getBlockPos().down();
            var state = mc.world.getBlockState(blockPos);
            if (state.getBlock() == net.minecraft.block.Blocks.SOUL_SAND
                    || state.getBlock() == net.minecraft.block.Blocks.SOUL_SOIL) {
                var v = mc.player.getVelocity();
                mc.player.setVelocity(v.x * 1.4D, v.y, v.z * 1.4D);
            }
        }
    }
}
