package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.util.InvUtil;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * AutoTool — выбирает горячий инструмент под блок на прицеле.
 */
public class AutoTool extends Module {

    public AutoTool() {
        super("AutoTool", "Инструмент под блок", Category.MISC);
    }

    private int cooldown;

    @Override
    public void onTick() {
        if (mc.player == null || cooldown-- > 0) {
            return;
        }
        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) {
            return;
        }
        if (!(mc.crosshairTarget instanceof BlockHitResult hit)) {
            return;
        }

        var state = mc.world.getBlockState(hit.getBlockPos());
        ItemStack held = mc.player.getMainHandStack();
        int best = bestToolSlot(state);
        if (best < 0 || best == mc.player.getInventory().selectedSlot) {
            return;
        }
        // не свапаем, если в руке уже инструмент, а блок ломается рукой-норм
        if (held.getItem() instanceof PickaxeItem || held.getItem() instanceof AxeItem
                || held.getItem() instanceof ShovelItem || held.getItem() instanceof SwordItem
                || held.getItem() instanceof HoeItem) {
            // в руке уже инструмент — свапаем только если это не тот инструмент
            if (InvUtil.findHotbarSlot(s -> s.getItem().getClass() == held.getItem().getClass()) == best) {
                return;
            }
        }
        InvUtil.selectSlot(best);
        cooldown = 4;
    }

    private int bestToolSlot(net.minecraft.block.BlockState state) {
        var sound = state.getSoundGroup();
        String name = sound.toString();

        java.util.function.Predicate<ItemStack> pred;
        if (name.contains("WOOD") || name.contains("PLANT")) {
            pred = s -> s.getItem() instanceof AxeItem || s.getItem() instanceof HoeItem;
        } else if (name.contains("STONE") || name.contains("METAL") || name.contains("ANVIL")) {
            pred = s -> s.getItem() instanceof PickaxeItem;
        } else if (name.contains("SAND") || name.contains("SNOW") || name.contains("GROUND")
                || name.contains("GRASS") || name.contains("GRAVEL")) {
            pred = s -> s.getItem() instanceof ShovelItem;
        } else if (name.contains("WOOL") || name.contains("CLOTH")) {
            pred = s -> s.getItem() instanceof SwordItem;
        } else {
            pred = s -> s.getItem() instanceof PickaxeItem || s.getItem() instanceof AxeItem
                    || s.getItem() instanceof ShovelItem;
        }
        return InvUtil.findHotbarSlot(pred);
    }
}
