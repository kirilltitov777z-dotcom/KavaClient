package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.InvUtil;

/**
 * AutoClicker — кликает ЛКМ с заданным CPS, пока прицел на цели.
 */
public class AutoClicker extends Module {

    private final SliderSetting minCps = new SliderSetting("Мин CPS", 8.0F, 1.0F, 20.0F, 1.0F);
    private final SliderSetting maxCps = new SliderSetting("Макс CPS", 12.0F, 1.0F, 20.0F, 1.0F);
    private final BooleanSetting onlyWithTarget = new BooleanSetting("Только по цели", true);
    private final BooleanSetting weaponsOnly = new BooleanSetting("Только с оружием", false);

    private long lastClick;
    private long nextDelay;

    public AutoClicker() {
        super("AutoClicker", "Автоматические клики ЛКМ", Category.COMBAT);
        addSettings(minCps, maxCps, onlyWithTarget, weaponsOnly);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }
        if (weaponsOnly.getValue() && !(mc.player.getMainHandStack().getItem() instanceof net.minecraft.item.SwordItem
                || mc.player.getMainHandStack().getItem() instanceof net.minecraft.item.AxeItem)) {
            return;
        }
        if (onlyWithTarget.getValue() && mc.crosshairTarget == null) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastClick < nextDelay) {
            return;
        }

        if (mc.currentScreen == null && mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult entityHit) {
            mc.interactionManager.attackEntity(mc.player, entityHit.getEntity());
            mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        }

        lastClick = now;
        double lo = Math.min(minCps.getValue(), maxCps.getValue());
        double hi = Math.max(minCps.getValue(), maxCps.getValue());
        double cps = lo + Math.random() * (hi - lo);
        nextDelay = (long) (1000.0D / Math.max(1.0D, cps));
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) {
            mc.options.attackKey.setPressed(false);
        }
    }
}
