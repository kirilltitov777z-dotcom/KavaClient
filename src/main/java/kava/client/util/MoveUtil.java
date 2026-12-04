package kava.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * Движение: ввод, набор скорости по направлению взгляда, прыжок.
 */
public final class MoveUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private MoveUtil() {
    }

    public static boolean moving() {
        if (mc.player == null) {
            return false;
        }
        return mc.player.input.movementForward != 0.0F || mc.player.input.movementSideways != 0.0F;
    }

    public static float forward() {
        return mc.player == null ? 0.0F : mc.player.input.movementForward;
    }

    public static float sideways() {
        return mc.player == null ? 0.0F : mc.player.input.movementSideways;
    }

    /**
     * Ставит горизонтальную скорость по вводу и направлению взгляда.
     * speed — модуль скорости (блоки/тик).
     */
    public static void setSpeed(double speed) {
        if (mc.player == null) {
            return;
        }
        float fwd = mc.player.input.movementForward;
        float side = mc.player.input.movementSideways;
        if (fwd == 0.0F && side == 0.0F) {
            return;
        }
        Vec3d v = inputToVelocity(fwd, side, mc.player.getYaw(), speed);
        mc.player.setVelocity(v.x, mc.player.getVelocity().y, v.z);
    }

    /** Точная копия Entity.movementInputToVelocity (protected в 1.21.4). */
    public static Vec3d inputToVelocity(float fwd, float side, float yaw, double speed) {
        double rad = Math.toRadians(yaw);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        double x = (double) side * cos - (double) fwd * sin;
        double z = (double) side * sin + (double) fwd * cos;
        return new Vec3d(x * speed, 0.0D, z * speed);
    }

    public static void setY(double y) {
        if (mc.player != null) {
            mc.player.setVelocity(mc.player.getVelocity().x, y, mc.player.getVelocity().z);
        }
    }

    public static double speedXZ() {
        if (mc.player == null) {
            return 0.0D;
        }
        Vec3d v = mc.player.getVelocity();
        return Math.sqrt(v.x * v.x + v.z * v.z);
    }

    /** Прыжок "руками" — без вызова защищённого LivingEntity.jump(). */
    public static void hop(double power) {
        if (mc.player != null) {
            setY(power);
        }
    }
}
