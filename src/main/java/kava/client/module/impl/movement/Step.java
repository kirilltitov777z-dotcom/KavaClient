package kava.client.module.impl.movement;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.entity.attribute.EntityAttributes;

/**
 * Step — подъём на блоки без прыжка: поднимает атрибут высоты шага.
 */
public class Step extends Module {

    private final SliderSetting height = new SliderSetting("Высота", 1.5F, 1.0F, 2.5F, 0.5F);

    private double saved = -1.0D;

    public Step() {
        super("Step", "Подъём на блоки без прыжка", Category.MOVEMENT);
        addSettings(height);
    }

    @Override
    protected void onEnable() {
        if (mc.player == null) {
            return;
        }
        var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (attr != null) {
            saved = attr.getBaseValue();
            attr.setBaseValue(height.getValue());
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) {
            return;
        }
        var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (attr != null && saved >= 0.0D) {
            attr.setBaseValue(saved);
        }
        saved = -1.0D;
    }
}
