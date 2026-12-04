package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import net.minecraft.item.ShieldItem;

/**
 * AutoBlock — держит щит, когда цель подошла вплотную.
 */
public class AutoBlock extends Module {

    private final SliderSetting distance = new SliderSetting("Дистанция", 2.6F, 1.5F, 5.0F, 0.1F);
    private final BooleanSetting onlyWithShield = new BooleanSetting("Только со щитом", true);

    public AutoBlock() {
        super("AutoBlock", "Автоблок щитом в ближнем бою", Category.COMBAT);
        addSettings(distance, onlyWithShield);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            release();
            return;
        }

        LivingTarget target = nearestTarget();
        boolean near = target != null && mc.player.distanceTo(target.entity) <= distance.getValue();

        boolean hasShield = !onlyWithShield.getValue() || hasShieldEquipped();

        if (near && hasShield && !mc.player.isUsingItem()) {
            mc.options.useKey.setPressed(true);
        } else if (!near) {
            release();
        }
    }

    private boolean hasShieldEquipped() {
        return mc.player.getOffHandStack().getItem() instanceof ShieldItem
                || mc.player.getMainHandStack().getItem() instanceof ShieldItem;
    }

    private LivingTarget nearestTarget() {
        LivingEntityHolder target = KillAura.getTarget() != null
                ? new LivingEntityHolder(KillAura.getTarget())
                : crosshairLiving();
        return target == null ? null : new LivingTarget(target.entity);
    }

    private LivingEntityHolder crosshairLiving() {
        if (mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof net.minecraft.entity.LivingEntity living) {
            return new LivingEntityHolder(living);
        }
        return null;
    }

    private void release() {
        if (!mc.player.isUsingItem()) {
            mc.options.useKey.setPressed(false);
        }
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) {
            mc.options.useKey.setPressed(false);
        }
    }

    private record LivingEntityHolder(net.minecraft.entity.LivingEntity entity) {
    }

    private record LivingTarget(net.minecraft.entity.LivingEntity entity) {
    }
}
