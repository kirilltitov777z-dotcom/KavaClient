package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.util.InvUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * AutoTotem — тотем всегда в оффхэнде.
 */
public class AutoTotem extends Module {

    public AutoTotem() {
        super("AutoTotem", "Тотем в оффхэнде", Category.MISC);
    }

    private int cooldown;

    @Override
    public void onTick() {
        if (mc.player == null || cooldown-- > 0) {
            return;
        }
        ItemStack off = mc.player.getOffHandStack();
        if (off.isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }
        int slot = InvUtil.findInventorySlotScreenId(s -> s.isOf(Items.TOTEM_OF_UNDYING));
        if (slot >= 0) {
            InvUtil.swapToOffhand(slot);
            cooldown = 4;
        }
    }
}
