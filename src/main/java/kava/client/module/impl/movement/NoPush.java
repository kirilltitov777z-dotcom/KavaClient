package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;

/**
 * NoPush — гасит толчки: от поршней/взрывов/сущностей вектор скорости не раздувается.
 */
public class NoPush extends Module {

    private final BooleanSetting blocks = new BooleanSetting("Поршни/блоки", true);
    private final BooleanSetting entities = new BooleanSetting("Сущности", true);
    private final BooleanSetting explosion = new BooleanSetting("Взрывы", true);

    private boolean velocityFrozen;
    private double frozenX;
    private double frozenZ;

    public NoPush() {
        super("NoPush", "Без толканий", Category.MOVEMENT);
        addSettings(blocks, entities, explosion);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            velocityFrozen = false;
            return;
        }

        var velocity = mc.player.getVelocity();

        if (explosion.getValue() && mc.player.hurtTime >= 4) {
            // резкий вектор в хурт-таймере = взрыв/сильный отброс — гасим горизонталь
            mc.player.setVelocity(velocity.x * 0.0D, velocity.y, velocity.z * 0.0D);
        }

        if (blocks.getValue() && mc.player.horizontalCollision) {
            // упёрлись в блок — не даём накапливать горизонтальную скорость от толчков
            mc.player.setVelocity(0.0D, velocity.y, 0.0D);
        }

        if (entities.getValue() && mc.player.getVehicle() == null) {
            // толчки сущностей приходят как addVelocity — убираем разгон
            double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            double max = 0.6D;
            if (horizontal > max && mc.player.hurtTime <= 0) {
                double factor = max / horizontal;
                mc.player.setVelocity(velocity.x * factor, velocity.y, velocity.z * factor);
            }
        }
    }

    @Override
    protected void onDisable() {
        velocityFrozen = false;
        frozenX = 0.0D;
        frozenZ = 0.0D;
    }
}
