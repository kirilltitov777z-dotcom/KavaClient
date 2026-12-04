package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/**
 * FullBright — ночное зрение на всё время (ярче гаммы, без ограничений слайдера).
 */
public class FullBright extends Module {

    public FullBright() {
        super("FullBright", "Полная яркость", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (mc.player.getStatusEffect(StatusEffects.NIGHT_VISION) == null) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                    Integer.MAX_VALUE / 2, 0, false, false, false));
        }
        // подстраховка: гамма на максимум
        try {
            mc.options.getGamma().setValue(1.0D);
        } catch (Throwable ignored) {
            // тип гаммы отличается — ночное зрения достаточно
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        try {
            mc.options.getGamma().setValue(0.0D);
        } catch (Throwable ignored) {
        }
    }
}
