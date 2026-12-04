package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import net.minecraft.block.Blocks;

/**
 * NoWeb — из паутины выходит мгновенно: гасим замедление сети и ускоряем движение в ней.
 */
public class NoWeb extends Module {

    public NoWeb() {
        super("NoWeb", "Без замедления в паутине", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        var pos = mc.player.getBlockPos();
        boolean inWeb = mc.world.getBlockState(pos).getBlock() == Blocks.COBWEB;
        if (!inWeb) {
            // проверяем и блок под ногами (паутина часто частично заходит в сущность)
            inWeb = mc.world.getBlockState(pos.down()).getBlock() == Blocks.COBWEB;
        }
        if (!inWeb) {
            return;
        }

        mc.player.fallDistance = 0.0F;
        mc.player.setVelocity(mc.player.getVelocity().x, 0.0D, mc.player.getVelocity().z);

        if (kava.client.util.MoveUtil.moving()) {
            kava.client.util.MoveUtil.setSpeed(0.21D);
        }
        mc.player.setOnGround(true);
    }
}
