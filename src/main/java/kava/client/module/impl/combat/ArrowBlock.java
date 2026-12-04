package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.InvUtil;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * ArrowBlock — поднимает щит, когда в тебя летит стрела/снаряд.
 */
public class ArrowBlock extends Module {

    private final SliderSetting range = new SliderSetting("Радиус", 8.0F, 3.0F, 20.0F, 1.0F);

    public ArrowBlock() {
        super("ArrowBlock", "Блок щитом от летящих снарядов", Category.COMBAT);
        addSettings(range);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (!(mc.player.getOffHandStack().getItem() instanceof ShieldItem)
                && !(mc.player.getMainHandStack().getItem() instanceof ShieldItem)) {
            mc.options.useKey.setPressed(false);
            return;
        }

        boolean incoming = false;
        Box box = mc.player.getBoundingBox().expand(range.getValue());
        Vec3d playerPos = mc.player.getPos().add(0.0D, mc.player.getStandingEyeHeight(), 0.0D);

        for (var entity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(entity instanceof ProjectileEntity projectile)) {
                continue;
            }
            if (projectile.getOwner() == mc.player) {
                continue;
            }
            Vec3d velocity = projectile.getVelocity();
            if (velocity.lengthSquared() < 1.0E-4D) {
                continue;
            }
            Vec3d toPlayer = playerPos.subtract(projectile.getPos());
            if (velocity.normalize().dotProduct(toPlayer.normalize()) > 0.85D) {
                incoming = true;
                break;
            }
        }

        if (incoming) {
            mc.options.useKey.setPressed(true);
        } else if (!mc.player.isUsingItem() || !incoming) {
            mc.options.useKey.setPressed(false);
        }
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) {
            mc.options.useKey.setPressed(false);
        }
    }

    @SuppressWarnings("unused")
    private static final int SWING_UNUSED = 0;
}
