package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.CombatUtil;
import kava.client.util.FriendManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * TriggerBot — бьёт то, что под кроссхейром, с рандомом CPS.
 */
public class TriggerBot extends Module {

    private final SliderSetting cps = new SliderSetting("CPS", 9.0F, 1.0F, 20.0F, 1.0F);
    private final SliderSetting range = new SliderSetting("Дистанция", 3.0F, 1.0F, 6.0F, 0.1F);
    private final BooleanSetting randomCps = new BooleanSetting("Рандом CPS", true);
    private final BooleanSetting playersOnly = new BooleanSetting("Только игроки", true);
    private final BooleanSetting weaponOnly = new BooleanSetting("Только с оружием", true);
    private final BooleanSetting throughWalls = new BooleanSetting("Сквозь стены", false);
    private final BooleanSetting critOnly = new BooleanSetting("Только криты", false);
    private final BooleanSetting needCooldown = new BooleanSetting("Ждать кулдаун", true);

    private long nextAttackTime;

    public TriggerBot() {
        super("TriggerBot", "Автоудар по кроссхейру", Category.COMBAT);
        addSettings(cps, range, randomCps, playersOnly, weaponOnly, throughWalls, critOnly, needCooldown);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        if (weaponOnly.getValue()) {
            var item = mc.player.getMainHandStack().getItem();
            if (!(item instanceof SwordItem) && !(item instanceof AxeItem)) {
                return;
            }
        }

        HitResult hit = mc.crosshairTarget;
        if (!(hit instanceof EntityHitResult entityHit)) {
            return;
        }
        if (!(entityHit.getEntity() instanceof LivingEntity living)) {
            return;
        }

        if (living == mc.player || !living.isAlive() || living.getHealth() <= 0.0F) {
            return;
        }
        if (FriendManager.isFriend(living.getName().getString())) {
            return;
        }
        if (playersOnly.getValue() && !(living instanceof PlayerEntity)) {
            return;
        }
        if (mc.player.distanceTo(living) > range.getValue()) {
            return;
        }
        if (!throughWalls.getValue() && !CombatUtil.canSee(mc.player, living)) {
            return;
        }
        if (critOnly.getValue()) {
            boolean canCrit = !mc.player.isOnGround()
                    && mc.player.fallDistance > 0.0F
                    && !mc.player.isTouchingWater()
                    && !mc.player.isClimbing();
            if (!canCrit) {
                return;
            }
        }
        if (needCooldown.getValue() && mc.player.getAttackCooldownProgress(0.5F) < 0.9F) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextAttackTime) {
            return;
        }

        mc.interactionManager.attackEntity(mc.player, living);
        mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);

        double effectiveCps = cps.getValue();
        if (randomCps.getValue()) {
            effectiveCps *= 0.8D + Math.random() * 0.4D;
        }
        nextAttackTime = now + Math.max(50L, (long) (1000.0D / Math.max(1.0D, effectiveCps)));
    }
}
