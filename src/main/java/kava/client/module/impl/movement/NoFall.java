package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * NoFall — серверу всегда сообщается "на земле", поэтому урон от падения не считается.
 */
public class NoFall extends Module {

    public NoFall() {
        super("NoFall", "Без урона от падения", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.getNetworkHandler() == null) {
            return;
        }
        mc.player.fallDistance = 0.0F;
        if (!mc.player.isOnGround() && mc.player.getVelocity().y < 0.0D) {
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, mc.player.horizontalCollision));
        }
    }
}
