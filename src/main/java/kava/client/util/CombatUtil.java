package kava.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class CombatUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private CombatUtil() {
    }

    /** yaw/pitch по цели — прицел чуть ниже глаз (как в AttackAura). */
    public static float[] rotationsTo(LivingEntity entity) {
        double dx = entity.getX() - mc.player.getX();
        double dz = entity.getZ() - mc.player.getZ();
        double dy = (entity.getEyeY() - 0.15D) - mc.player.getEyeY();
        double dist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));
        pitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
        return new float[]{yaw, pitch};
    }

    /** Разница углов от текущего взгляда до цели. */
    public static double fovDiff(LivingEntity entity, float currentYaw, float currentPitch) {
        float[] rot = rotationsTo(entity);
        float yawDiff = Math.abs(MathHelper.wrapDegrees(rot[0] - currentYaw));
        float pitchDiff = Math.abs(rot[1] - currentPitch);
        return yawDiff + pitchDiff * 0.35D;
    }

    /** Плавный шаг к углу. */
    public static float smooth(float current, float target, float maxStep) {
        float delta = MathHelper.wrapDegrees(target - current);
        return current + MathHelper.clamp(delta, -maxStep, maxStep);
    }

    /** Видимость цели блоками (через BlockView.raycast). */
    public static boolean canSee(Entity viewer, Entity target) {
        Vec3d start = viewer.getEyePos();
        Vec3d end = new Vec3d(target.getX(), target.getEyeY(), target.getZ());

        if (start.squaredDistanceTo(end) < 0.01D) {
            return true;
        }

        BlockHitResult hit = viewer.getWorld().raycast(new RaycastContext(
                start,
                end,
                RaycastContext.ShapeType.VISUAL,
                RaycastContext.FluidHandling.NONE,
                viewer
        ));

        if (hit.getType() == HitResult.Type.MISS) {
            return true;
        }

        return hit.getPos().squaredDistanceTo(end) < 1.0D;
    }
}
