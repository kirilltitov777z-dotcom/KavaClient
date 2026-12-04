package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.CombatUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/**
 * ClickAimbot — при зажатом ЛКМ доводит взгляд до ближайшей цели.
 * Уступает KillAura, если тот уже крутит ротацию.
 */
public class ClickAimbot extends Module {

    private final SliderSetting fov = new SliderSetting("FOV", 50.0F, 10.0F, 180.0F, 5.0F);
    private final SliderSetting speed = new SliderSetting("Скорость", 35.0F, 1.0F, 180.0F, 1.0F);
    private final SliderSetting range = new SliderSetting("Дальность", 4.0F, 2.0F, 6.0F, 0.1F);

    public ClickAimbot() {
        super("ClickAimbot", "Наводка при зажатой атаке", Category.COMBAT);
        addSettings(fov, speed, range);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.currentScreen != null || !mc.options.attackKey.isPressed()) {
            return;
        }
        if (KillAura.ownsRotation()) {
            return;
        }

        LivingEntity target = nearestInFov();
        if (target == null) {
            return;
        }

        float[] rot = CombatUtil.rotationsTo(target);
        float yaw = CombatUtil.smooth(mc.player.getYaw(), rot[0], speed.getValue());
        float pitch = MathHelper.clamp(
                CombatUtil.smooth(mc.player.getPitch(), rot[1], speed.getValue()), -90.0F, 90.0F);

        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
        mc.player.headYaw = yaw;
        mc.player.prevHeadYaw = yaw;
        mc.player.bodyYaw = yaw;
        mc.player.prevBodyYaw = yaw;
    }

    private LivingEntity nearestInFov() {
        LivingEntity best = null;
        double bestFov = fov.getValue();
        double bestDist = range.getValue();

        var box = mc.player.getBoundingBox().expand(range.getValue());
        for (var entity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (living instanceof net.minecraft.entity.player.PlayerEntity p
                    && kava.client.util.FriendManager.isFriend(p.getName().getString())) {
                continue;
            }
            double diff = CombatUtil.fovDiff(living, mc.player.getYaw(), mc.player.getPitch());
            double dist = mc.player.distanceTo(living);
            if (diff <= bestFov && dist <= bestDist) {
                bestFov = diff;
                bestDist = dist;
                best = living;
            }
        }
        return best;
    }
}
