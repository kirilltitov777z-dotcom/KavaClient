package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.impl.combat.KillAura;
import kava.client.module.setting.SliderSetting;
import kava.client.util.InvUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.ItemStack;

/**
 * AutoEat — добирает едой, когда голод упал, и не жрёт в бою.
 */
public class AutoEat extends Module {

    private final SliderSetting hunger = new SliderSetting("Есть при голоде", 14.0F, 6.0F, 18.0F, 1.0F);

    public AutoEat() {
        super("AutoEat", "Авто-поедание", Category.MISC);
        addSettings(hunger);
    }

    private int slot = -1;
    private int cooldown;

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }

        boolean eating = slot >= 0;
        int foodLevel = mc.player.getHungerManager().getFoodLevel();

        // бросаем есть: наголодался, вылечились, или взяли в руки что-то другое
        if (eating) {
            boolean keep = foodLevel < 20
                    && KillAura.getTarget() == null
                    && mc.player.getInventory().selectedSlot == slot
                    && isFood(mc.player.getMainHandStack());
            if (!keep) {
                mc.options.useKey.setPressed(false);
                eating = false;
                slot = -1;
                return;
            }
            mc.options.useKey.setPressed(true);
            return;
        }

        if (foodLevel > hunger.getValue().intValue() || KillAura.getTarget() != null) {
            mc.options.useKey.setPressed(false);
            return;
        }

        int found = InvUtil.findHotbarSlot(this::isFood);
        if (found >= 0) {
            InvUtil.selectSlot(found);
            slot = found;
            mc.options.useKey.setPressed(true);
        }
    }

    private boolean isFood(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        FoodComponent food = stack.get(DataComponentTypes.FOOD);
        return food != null && food.nutrition() > 0;
    }

    @Override
    protected void onDisable() {
        mc.options.useKey.setPressed(false);
        slot = -1;
    }
}
