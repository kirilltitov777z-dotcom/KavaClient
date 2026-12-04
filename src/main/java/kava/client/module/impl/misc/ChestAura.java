package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * ChestAura — сам доворачивается к сундуку и открывает его.
 */
public class ChestAura extends Module {

    private final SliderSetting range = new SliderSetting("Дальность", 4.5F, 3.0F, 6.0F, 0.5F);
    private final SliderSetting delay = new SliderSetting("Задержка, тики", 10.0F, 1.0F, 40.0F, 1.0F);

    public ChestAura() {
        super("ChestAura", "Авто-открытие сундуков", Category.MISC);
        addSettings(range, delay);
    }

    private int cooldown;

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || cooldown-- > 0) {
            return;
        }
        // не дёргаем, если уже что-то открыто
        if (mc.currentScreen != null) {
            return;
        }

        BlockPos found = null;
        BlockPos eye = mc.player.getBlockPos();
        int r = (int) Math.ceil(range.getValue());
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        outer:
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    cursor.set(eye.getX() + x, eye.getY() + y, eye.getZ() + z);
                    if (isContainer(mc.world.getBlockState(cursor))) {
                        found = cursor.toImmutable();
                        break outer;
                    }
                }
            }
        }
        if (found == null) {
            return;
        }

        Vec3d center = new Vec3d(found.getX() + 0.5, found.getY() + 0.5, found.getZ() + 0.5);
        Vec3d eyes = mc.player.getEyePos();
        double dx = center.x - eyes.x;
        double dy = center.y - eyes.y;
        double dz = center.z - eyes.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist > range.getValue()) {
            return;
        }

        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);

        // сторона блока, ближайшая к глазам — по доминирующей оси взгляда
        double adx = Math.abs(dx);
        double ady = Math.abs(dy);
        double adz = Math.abs(dz);
        Direction side;
        if (ady >= adx && ady >= adz) {
            side = dy > 0 ? Direction.UP : Direction.DOWN;
        } else if (adx >= adz) {
            side = dx > 0 ? Direction.EAST : Direction.WEST;
        } else {
            side = dz > 0 ? Direction.SOUTH : Direction.NORTH;
        }
        BlockHitResult hit = new BlockHitResult(center, side, found, false);
        if (mc.interactionManager != null && mc.getNetworkHandler() != null) {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
            cooldown = delay.getValue().intValue();
        }
    }

    private boolean isContainer(BlockState state) {
        return state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof EnderChestBlock
                || state.getBlock() instanceof BarrelBlock
                || state.getBlock() instanceof ShulkerBoxBlock
                || state.getBlock() == Blocks.BARREL;
    }
}
