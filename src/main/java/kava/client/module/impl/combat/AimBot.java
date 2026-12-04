package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.ModeSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.AntiBot;
import kava.client.util.CombatUtil;
import kava.client.util.FriendManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * AimBot — плавно доводит взгляд до цели в пределах FOV.
 *
 * Ротация считается от ТЕКУЩЕГО yaw/pitch игрока (мышь не перебивается),
 * поэтому нет дёрганья. Если включён KillAura с целью — AimBot уступает ему,
 * иначе два модуля дерутся за один угол и трясут камеру.
 */
public class AimBot extends Module {

    private final SliderSetting fov = new SliderSetting("FOV", 60.0F, 10.0F, 180.0F, 5.0F);
    private final SliderSetting range = new SliderSetting("Дистанция", 4.0F, 1.0F, 6.0F, 0.1F);
    private final SliderSetting speed = new SliderSetting("Скорость", 8.0F, 1.0F, 60.0F, 1.0F);
    private final ModeSetting mode = new ModeSetting("Режим", "Плавный", "Плавный", "Мгновенный");
    private final BooleanSetting playersOnly = new BooleanSetting("Только игроки", true);
    private final BooleanSetting onlyWhenAttacking = new BooleanSetting("Только при атаке", false);
    private final BooleanSetting skipFriends = new BooleanSetting("Не трогать друзей", true);

    public AimBot() {
        super("AimBot", "Доводит прицел до цели", Category.COMBAT);
        addSettings(fov, range, speed, mode, playersOnly, onlyWhenAttacking, skipFriends);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        // KillAura уже крутит ротацию под своей целью — не деремся за угол.
        if (ModuleManagerCompat.killAuraOwnsRotation()) {
            return;
        }

        if (onlyWhenAttacking.getValue() && !mc.options.attackKey.isPressed()) {
            return;
        }

        LivingEntity best = findBestTarget();
        if (best == null) {
            return;
        }

        float[] rot = CombatUtil.rotationsTo(best);
        float targetYaw = rot[0];
        float targetPitch = MathHelper.clamp(rot[1], -90.0F, 90.0F);

        // Текущий реальный угол игрока — с учётом мыши.
        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();

        float newYaw;
        float newPitch;
        if (mode.is("Мгновенный")) {
            newYaw = targetYaw;
            newPitch = targetPitch;
        } else {
            float step = speed.getValue();
            newYaw = CombatUtil.smooth(currentYaw, targetYaw, step);
            newPitch = CombatUtil.smooth(currentPitch, targetPitch, step);
        }

        mc.player.setYaw(newYaw);
        mc.player.setPitch(MathHelper.clamp(newPitch, -90.0F, 90.0F));

        // Плавный поворот корпуса в третьем лице — без рывков.
        float bodyDelta = MathHelper.wrapDegrees(newYaw - mc.player.bodyYaw);
        float bodyStep = Math.max(1.0F, speed.getValue() * 0.5F);
        float bodyYaw = mc.player.bodyYaw + MathHelper.clamp(bodyDelta, -bodyStep, bodyStep);
        mc.player.headYaw = newYaw;
        mc.player.prevHeadYaw = newYaw;
        mc.player.bodyYaw = bodyYaw;
        mc.player.prevBodyYaw = bodyYaw;
    }

    private LivingEntity findBestTarget() {
        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();
        double maxAngle = fov.getValue();

        List<LivingEntity> candidates = new ArrayList<>();
        Box box = mc.player.getBoundingBox().expand(range.getValue() + 1.0D);

        for (Entity entity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            if (living == mc.player || !living.isAlive() || living.getHealth() <= 0.0F) {
                continue;
            }
            if (AntiBot.isBot(living)) {
                continue;
            }
            if (playersOnly.getValue() && !(living instanceof PlayerEntity)) {
                continue;
            }
            if (skipFriends.getValue() && living instanceof PlayerEntity
                    && FriendManager.isFriend(living.getName().getString())) {
                continue;
            }
            if (mc.player.distanceTo(living) > range.getValue()) {
                continue;
            }
            if (!CombatUtil.canSee(mc.player, living)) {
                continue;
            }

            double angle = CombatUtil.fovDiff(living, currentYaw, currentPitch);
            if (angle <= maxAngle) {
                candidates.add(living);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        candidates.sort((a, b) -> Double.compare(
                CombatUtil.fovDiff(a, currentYaw, currentPitch),
                CombatUtil.fovDiff(b, currentYaw, currentPitch)
        ));
        return candidates.get(0);
    }

    /** Маленький мостик, чтобы не тянуть import KillAura сюда напрямую. */
    private static final class ModuleManagerCompat {
        private static boolean killAuraOwnsRotation() {
            kava.client.module.Module aura = kava.client.module.ModuleManager.get("KillAura");
            return aura != null && aura.isEnabled() && kava.client.module.impl.combat.KillAura.getTarget() != null;
        }
    }
}
