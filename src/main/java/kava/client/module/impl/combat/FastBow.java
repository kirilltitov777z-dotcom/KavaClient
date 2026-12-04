package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;

/**
 * FastBow — быстро дотягивает лук до полного натяжения:
 * роняет кулдаун использования предмета каждый тик.
 */
public class FastBow extends Module {

    private final SliderSetting speed = new SliderSetting("Скорость x", 4.0F, 2.0F, 20.0F, 1.0F);

    public FastBow() {
        super("FastBow", "Мгновенное натяжение лука", Category.COMBAT);
        addSettings(speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        ItemStack stack = mc.player.getMainHandStack();
        if (!(stack.getItem() instanceof BowItem)) {
            return;
        }
        if (!mc.player.isUsingItem()) {
            return;
        }
        // Кулдаун использования тикается в MinecraftClient.itemUseCooldown —
        // держим его на нуле, пока тянется лук.
        int step = (int) Math.max(1, speed.getValue());
        for (int i = 0; i < step; i++) {
            mc.itemUseCooldown = 0;
        }
    }
}
