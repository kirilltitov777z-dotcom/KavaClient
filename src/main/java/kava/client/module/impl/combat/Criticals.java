package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.ModuleManager;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.CombatUtil;
import net.minecraft.entity.LivingEntity;

/**
 * Criticals — готовит крит: подпрыгивает перед ударом, чтобы удар ушёл в падении.
 * Работает в паре с KillAura/TriggerBot и с обычным кликом.
 */
public class Criticals extends Module {

    private final SliderSetting delay = new SliderSetting("Пауза, мс", 350.0F, 100.0F, 1000.0F, 50.0F);
    private final BooleanSetting onlyWhenTarget = new BooleanSetting("Только с целью", true);
    private final BooleanSetting smart = new BooleanSetting("Умные (ждать падение)", true);

    private long lastHop;

    public Criticals() {
        super("Criticals", "Гарантированный критический удар", Category.COMBAT);
        addSettings(delay, onlyWhenTarget, smart);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        boolean targetNear = hasTargetNear();
        if (onlyWhenTarget.getValue() && !targetNear) {
            return;
        }
        if (mc.player.getAttackCooldownProgress(0.5F) < 0.9F) {
            return;
        }
        if (!mc.player.isOnGround()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastHop < delay.getValue()) {
            return;
        }

        // Уже в крит-состоянии — не прыгаем лишний раз
        if (smart.getValue() && !mc.player.isOnGround() && mc.player.fallDistance > 0.0F) {
            return;
        }

        mc.player.setVelocity(mc.player.getVelocity().x, 0.42D, mc.player.getVelocity().z);
        lastHop = now;
    }

    private boolean hasTargetNear() {
        if (KillAura.getTarget() != null) {
            return true;
        }
        Module trigger = ModuleManager.get("TriggerBot");
        if (trigger != null && trigger.isEnabled()) {
            return mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult e
                    && e.getEntity() instanceof LivingEntity;
        }
        return mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult;
    }
}
