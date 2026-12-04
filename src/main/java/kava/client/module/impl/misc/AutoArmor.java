package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.util.InvUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

/**
 * AutoArmor — авто-надевание брони из инвентаря в слоты брони (5-8: голова-сапоги).
 */
public class AutoArmor extends Module {

    private final BooleanSetting replaceBroken = new BooleanSetting("Менять сломанное", true);

    public AutoArmor() {
        super("AutoArmor", "Авто-надеть броню", Category.MISC);
        addSettings(replaceBroken);
    }

    private int cooldown;

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }
        // работаем только со своим инвентарём
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }

        PlayerInventory inv = mc.player.getInventory();
        // 5=голова, 6=грудь, 7=ноги, 8=сапоги (слоты playerScreenHandler)
        for (int armorSlot = 5; armorSlot <= 8; armorSlot++) {
            int type = armorSlot - 5; // 0 шлем, 1 грудь, 2 ноги, 3 сапоги
            ItemStack worn = inv.armor.get(3 - (armorSlot - 5));
            boolean need = worn.isEmpty() || (replaceBroken.getValue() && worn.getDamage() >= worn.getMaxDamage() - 1);
            if (!need) {
                continue;
            }

            int found = findArmorInInventory(type);
            if (found < 0) {
                continue;
            }
            // two-step: взять на курсор, положить в слот брони
            InvUtil.click(found, 0, net.minecraft.screen.slot.SlotActionType.PICKUP);
            InvUtil.click(armorSlot, 0, net.minecraft.screen.slot.SlotActionType.PICKUP);
            cooldown = 4;
            return;
        }
    }

    /** type: 0 шлем, 1 грудь, 2 ноги, 3 сапоги. Возвращает slot.id или -1. */
    private int findArmorInInventory(int type) {
        String[] keys = {"helmet", "chestplate", "leggings", "boots"};
        return InvUtil.findInventorySlotScreenId(stack -> {
            if (!(stack.getItem() instanceof ArmorItem)) {
                return false;
            }
            String name = stack.getItem().toString().toLowerCase();
            return name.contains(keys[type]);
        });
    }
}
