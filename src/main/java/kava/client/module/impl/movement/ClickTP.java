package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * ClickTP — средняя кнопка мыши телепортирует на блок под прицелом (в радиусе).
 */
public class ClickTP extends Module {

    private final SliderSetting range = new SliderSetting("Дальность", 32.0F, 5.0F, 64.0F, 1.0F);

    private boolean wasPressed;

    public ClickTP() {
        super("ClickTP", "Телепорт по клику средней кнопкой", Category.MOVEMENT);
        addSettings(range);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        boolean pressed = mc.options.pickItemKey.isPressed();
        boolean edge = pressed && !wasPressed;
        wasPressed = pressed;
        if (!edge) {
            return;
        }

        Vec3d start = mc.player.getEyePos();
        Vec3d end = start.add(mc.player.getRotationVector().multiply(range.getValue()));

        RaycastContext context = new RaycastContext(
                start, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player);
        HitResult hit = mc.world.raycast(context);
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        Vec3d target = blockHit.getPos().add(Vec3d.of(blockHit.getSide().getVector()).multiply(0.6D));
        target = new Vec3d(target.x, target.y + 0.1D, target.z);

        mc.player.networkHandler.sendPacket(
                new PlayerMoveC2SPacket.PositionAndOnGround(target.x, target.y, target.z,
                        true, mc.player.horizontalCollision));
        mc.player.setPos(target.x, target.y, target.z);
        mc.player.setVelocity(0.0D, 0.0D, 0.0D);
        mc.player.fallDistance = 0.0F;
    }

    @Override
    protected void onDisable() {
        wasPressed = false;
    }
}
