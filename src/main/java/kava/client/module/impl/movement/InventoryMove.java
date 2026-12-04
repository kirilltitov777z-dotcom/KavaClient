package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import net.minecraft.util.math.Vec3d;

/**
 * InventoryMove — позволяет двигаться, пока открыт инвентарь/чат/любой GUI.
 * Клавиши ввода переносятся в поле input напрямую, пока экран открыт.
 */
public class InventoryMove extends Module {

    public InventoryMove() {
        super("InventoryMove", "Движение в инвентаре", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.currentScreen == null) {
            return;
        }
        if (mc.player.getVehicle() != null) {
            return;
        }

        var input = mc.player.input;
        input.movementForward = (mc.options.forwardKey.isPressed() ? 1.0F : 0.0F)
                - (mc.options.backKey.isPressed() ? 1.0F : 0.0F);
        input.movementSideways = (mc.options.rightKey.isPressed() ? 1.0F : 0.0F)
                - (mc.options.leftKey.isPressed() ? 1.0F : 0.0F);

        // нормализуем диагональ, как это делает ванильный Input
        float fwd = input.movementForward;
        float side = input.movementSideways;
        if (fwd != 0.0F && side != 0.0F) {
            float norm = (float) (1.0D / Math.sqrt(fwd * fwd + side * side));
            input.movementForward = fwd * norm;
            input.movementSideways = side * norm;
        }

        if (mc.options.jumpKey.isPressed()) {
            input.jump();
        }
        mc.player.setSneaking(mc.options.sneakKey.isPressed());
    }
}
