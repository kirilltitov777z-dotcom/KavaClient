package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * BreakAura — ломает блоки под прицелом (или сундуки в радиусе), пока зажата атака.
 */
public class BreakAura extends Module {

    private final SliderSetting range = new SliderSetting("Дальность", 4.5F, 2.0F, 6.0F, 0.5F);
    private final BooleanSetting chestsOnly = new BooleanSetting("Только сундуки", true);
    private final BooleanSetting holdOnly = new BooleanSetting("Только при зажатой атаке", true);

    private BlockPos breaking;
    private int progress;

    public BreakAura() {
        super("BreakAura", "Автоломание блоков", Category.COMBAT);
        addSettings(range, chestsOnly, holdOnly);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }
        if (holdOnly.getValue() && !mc.options.attackKey.isPressed()) {
            stopBreaking();
            return;
        }

        BlockPos pos = findBlock();
        if (pos == null) {
            stopBreaking();
            return;
        }

        if (!pos.equals(breaking)) {
            breaking = pos;
            progress = 0;
        }

        boolean done = mc.interactionManager.updateBlockBreakingProgress(pos, net.minecraft.util.math.Direction.UP);
        mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        if (done) {
            progress++;
        }
        if (progress > 40) {
            stopBreaking();
        }
    }

    private BlockPos findBlock() {
        // сначала — то, на что смотрит игрок
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (!chestsOnly.getValue() || isContainer(pos)) {
                return pos;
            }
        }
        if (!chestsOnly.getValue()) {
            return null;
        }
        // иначе — ближайший контейнер в радиусе
        BlockPos best = null;
        double bestDist = range.getValue();
        BlockPos origin = mc.player.getBlockPos();
        Box box = new Box(origin).expand(range.getValue());
        for (BlockPos pos : BlockPos.iterate(
                (int) Math.floor(box.minX), (int) Math.floor(box.minY), (int) Math.floor(box.minZ),
                (int) Math.floor(box.maxX), (int) Math.floor(box.maxY), (int) Math.floor(box.maxZ))) {
            if (isContainer(pos)) {
                double dist = mc.player.getPos().distanceTo(pos.toCenterPos());
                if (dist < bestDist) {
                    bestDist = dist;
                    best = pos.toImmutable();
                }
            }
        }
        return best;
    }

    private boolean isContainer(BlockPos pos) {
        var be = mc.world.getBlockEntity(pos);
        return be instanceof ChestBlockEntity || be instanceof EnderChestBlockEntity
                || be instanceof ShulkerBoxBlockEntity;
    }

    private void stopBreaking() {
        if (mc.interactionManager != null) {
            mc.interactionManager.cancelBlockBreaking();
        }
        breaking = null;
        progress = 0;
    }

    @Override
    protected void onDisable() {
        stopBreaking();
    }
}
