package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.block.Blocks;

/**
 * Spiders — карабкается по стенам: при горизонтальном столкновении даёт подъём.
 */
public class Spiders extends Module {

    private final SliderSetting climbSpeed = new SliderSetting("Скорость подъёма", 0.3F, 0.1F, 1.0F, 0.05F);

    public Spiders() {
        super("Spiders", "Лазание по стенам", Category.MOVEMENT);
        addSettings(climbSpeed);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (!mc.player.horizontalCollision) {
            return;
        }
        // не карабкаемся в паутине/жидкостях
        if (mc.player.isTouchingWater() || mc.player.isInLava()) {
            return;
        }
        var state = mc.world.getBlockState(mc.player.getBlockPos());
        if (state.getBlock() == Blocks.COBWEB) {
            return;
        }

        mc.player.setVelocity(mc.player.getVelocity().x, climbSpeed.getValue(), mc.player.getVelocity().z);
        mc.player.fallDistance = 0.0F;
    }
}
