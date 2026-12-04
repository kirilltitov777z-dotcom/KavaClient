package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * AutoSprint — держит спринт, пока есть движение вперёд.
 */
public class AutoSprint extends Module {

    public AutoSprint() {
        super("AutoSprint", "Автоспринт", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = mc.player;
        if (player == null) {
            return;
        }
        if (MoveUtil.forward() > 0.0F && !player.isSneaking() && player.getHungerManager().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }
}
