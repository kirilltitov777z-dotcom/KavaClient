package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

/**
 * ChestStealer — выносит содержимое открытого контейнера в инвентарь.
 */
public class ChestStealer extends Module {

    private final SliderSetting delay = new SliderSetting("Задержка, тики", 2.0F, 0.0F, 10.0F, 1.0F);
    private final BooleanSetting onlyUseful = new BooleanSetting("Без мусора", true);

    public ChestStealer() {
        super("ChestStealer", "Авто-забор из сундука", Category.MISC);
        addSettings(delay, onlyUseful);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }
        var handler = mc.player.currentScreenHandler;
        if (handler == mc.player.playerScreenHandler) {
            return;
        }
        // контейнерный слот-набор: первый слот не из основного инвентаря игрока
        if (handler.slots.size() <= 36) {
            return;
        }

        for (var slot : handler.slots) {
            if (slot.id >= handler.slots.size() - 36) {
                break; // дошли до слотов игрока — всё забрано
            }
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) {
                continue;
            }
            if (onlyUseful.getValue() && isJunk(stack)) {
                continue;
            }
            InvUtilQuick(slot.id);
            return; // один слот за тик — кулдаун из настройки через пропуск
        }
    }

    private void InvUtilQuick(int slotId) {
        kava.client.util.InvUtil.click(slotId, 0, SlotActionType.QUICK_MOVE);
    }

    private boolean isJunk(ItemStack stack) {
        String s = stack.getItem().toString().toLowerCase();
        return s.contains("rotten_flesh") || s.contains("poisonous_potato") || s.contains("turtle_shell")
                || (s.contains("leather") && !s.contains("leather_boots"));
    }
}
