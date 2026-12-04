package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * AntiVoid — спасает из пустоты: если под ногами пусто и игрок падает,
 * телепортирует на последнюю безопасную позицию.
 */
public class AntiVoid extends Module {

    private final SliderSetting fallDistance = new SliderSetting("Высота падения", 5.0F, 2.0F, 20.0F, 1.0F);
    private final SliderSetting searchDepth = new SliderSetting("Глубина поиска", 6.0F, 3.0F, 20.0F, 1.0F);

    private Vec3d lastSafe;

    public AntiVoid() {
        super("AntiVoid", "Спасение от падения в пустоту", Category.MOVEMENT);
        addSettings(fallDistance, searchDepth);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        // запоминаем безопасную позицию (есть блок под ногами)
        if (mc.player.isOnGround() && hasGroundBelow(mc.player.getBlockPos(), 1)) {
            lastSafe = mc.player.getPos();
            return;
        }

        if (mc.player.fallDistance < fallDistance.getValue()) {
            return;
        }
        if (hasGroundBelow(mc.player.getBlockPos(), searchDepth.getValue().intValue())) {
            return;
        }

        // под ногами пустота — откат на последнюю землю
        Vec3d safe = lastSafe != null ? lastSafe : new Vec3d(
                mc.player.getX(), mc.world.getTopY() + 2.0D, mc.player.getZ());
        mc.player.setVelocity(0.0D, 0.0D, 0.0D);
        mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(
                safe.x, safe.y, safe.z, true, mc.player.horizontalCollision));
        mc.player.setPos(safe.x, safe.y, safe.z);
        mc.player.fallDistance = 0.0F;    }

    private boolean hasGroundBelow(BlockPos origin, int depth) {
        for (int i = 0; i <= depth; i++) {
            BlockPos pos = origin.down(i);
            var state = mc.world.getBlockState(pos);
            if (!state.isAir() && state.getCollisionShape(mc.world, pos).isEmpty() == false) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onDisable() {
        lastSafe = null;
    }
}
