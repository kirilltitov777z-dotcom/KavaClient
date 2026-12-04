package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.CombatUtil;
import kava.client.util.InvUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

/**
 * BowAimbot — при натяжении лука доводит взгляд до ближайшей цели.
 * Читает направление взгляда и ищет сущность на этом луче (как TriggerBot, но для лука).
 */
public class BowAimbot extends Module {

    private final SliderSetting range = new SliderSetting("Дальность", 48.0F, 10.0F, 100.0F, 5.0F);
    private final SliderSetting fov = new SliderSetting("FOV", 45.0F, 5.0F, 180.0F, 5.0F);
    private final SliderSetting speed = new SliderSetting("Скорость", 12.0F, 1.0F, 60.0F, 1.0F);
    private final BooleanSetting playersOnly = new BooleanSetting("Только игроки", true);

    public BowAimbot() {
        super("BowAimbot", "Наводка лука/арбалета на цель", Category.COMBAT);
        addSettings(range, fov, speed, playersOnly);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }
        if (!mc.player.isUsingItem()) {
            return;
        }
        ItemStack stack = mc.player.getMainHandStack();
        if (!(stack.getItem() instanceof BowItem)) {
            return;
        }
        if (KillAura.ownsRotation()) {
            return;
        }

        LivingEntity target = findAimTarget();
        if (target == null) {
            return;
        }

        float[] rot = CombatUtil.rotationsTo(target);
        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();

        float newYaw = CombatUtil.smooth(currentYaw, rot[0], speed.getValue());
        float newPitch = MathHelper.clamp(CombatUtil.smooth(currentPitch, rot[1], speed.getValue()), -90.0F, 90.0F);

        mc.player.setYaw(newYaw);
        mc.player.setPitch(newPitch);
        mc.player.headYaw = newYaw;
        mc.player.prevHeadYaw = newYaw;
        mc.player.bodyYaw = newYaw;
        mc.player.prevBodyYaw = newYaw;
    }

    private LivingEntity findAimTarget() {
        var eye = mc.player.getEyePos();
        var look = mc.player.getRotationVector().multiply(range.getValue());
        var end = eye.add(look);

        Box search = mc.player.getBoundingBox().expand(range.getValue());
        LivingEntity best = null;
        double bestDiff = fov.getValue();

        for (var entity : mc.world.getOtherEntities(mc.player, search)) {
            if (!(entity instanceof LivingEntity living) || living == mc.player || !living.isAlive()) {
                continue;
            }
            if (playersOnly.getValue() && !(living instanceof net.minecraft.entity.player.PlayerEntity)) {
                continue;
            }
            // расстояние от цели до луча взгляда
            Vec3dHelper helper = new Vec3dHelper(eye, end);
            double diff = helper.distanceTo(living.getPos().add(0.0D, living.getStandingEyeHeight() * 0.9D, 0.0D));
            if (diff < bestDiff) {
                bestDiff = diff;
                best = living;
            }
        }
        return best;
    }

    /** Простое расстояние точки до отрезка-луча. */
    private record Vec3dHelper(net.minecraft.util.math.Vec3d from, net.minecraft.util.math.Vec3d to) {
        double distanceTo(net.minecraft.util.math.Vec3d point) {
            net.minecraft.util.math.Vec3d dir = to.subtract(from);
            double len2 = dir.lengthSquared();
            if (len2 < 1.0E-6D) {
                return point.distanceTo(from);
            }
            double t = net.minecraft.util.math.Vec3d.dot(point.subtract(from), dir) / len2;
            t = MathHelper.clamp((float) t, 0.0F, 1.0F);
            net.minecraft.util.math.Vec3d closest = from.add(dir.multiply(t));
            return point.distanceTo(closest);
        }
    }
}
