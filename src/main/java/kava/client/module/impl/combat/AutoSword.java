package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.util.InvUtil;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;

/**
 * AutoSword — перед ударом достаёт лучшее оружие из хотбара.
 */
public class AutoSword extends Module {

    private final BooleanSetting preferAxe = new BooleanSetting("Топор важнее меча", false);

    public AutoSword() {
        super("AutoSword", "Авто-выбор оружия при ударе", Category.COMBAT);
        addSettings(preferAxe);
    }

    /** Вызывается из KillAura непосредственно перед атакой. */
    public void prepareWeapon() {
        if (mc.player == null) {
            return;
        }
        int slot = InvUtil.findHotbarSlot(this::isWeapon);
        if (slot >= 0 && slot != mc.player.getInventory().selectedSlot) {
            InvUtil.selectSlot(slot);
        }
    }

    private boolean isWeapon(ItemStack stack) {
        boolean sword = stack.getItem() instanceof SwordItem;
        boolean axe = stack.getItem() instanceof AxeItem;
        if (preferAxe.getValue()) {
            return axe || sword;
        }
        return sword || axe;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        // Режим "всегда в руке": держим оружие наготове, пока враги рядом
        if (mc.player.getMainHandStack().getItem() instanceof net.minecraft.item.MiningToolItem) {
            return;
        }
        if (!kava.client.util.MoveUtil.moving() && KillAura.getTarget() == null) {
            return;
        }
        prepareWeapon();
    }
}
