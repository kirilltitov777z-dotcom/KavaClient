package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.ModeSetting;
import kava.client.module.setting.SliderSetting;

/**
 * AntiKnockback (Velocity) — убирает/ослабляет отбрасывание при получении удара.
 * Работает в тике: пока стоит хурт-таймер, вектор скорости прижимается к нужной доле.
 */
public class AntiKnockback extends Module {

    private final ModeSetting mode = new ModeSetting("Режим", "Малый",
            "Полный", "Малый", "Только вертикаль", "Только горизонталь");
    private final SliderSetting strength = new SliderSetting("Сила %", 30.0F, 0.0F, 100.0F, 5.0F);

    public AntiKnockback() {
        super("AntiKnockback", "Контроль отбрасывания (Velocity)", Category.COMBAT);
        addSettings(mode, strength);
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (mc.player.hurtTime <= 0) {
            return;
        }

        double factor = mode.is("Полный") ? 0.0D : strength.getValue() / 100.0D;
        var velocity = mc.player.getVelocity();

        double x = velocity.x;
        double y = velocity.y;
        double z = velocity.z;

        if (mode.is("Только горизонталь")) {
            x *= factor;
            z *= factor;
        } else if (mode.is("Только вертикаль")) {
            y *= factor;
        } else {
            x *= factor;
            z *= factor;
            if (mode.is("Полный")) {
                y = 0.0D;
            } else {
                y = velocity.y - velocity.y * (1.0D - factor) * 0.6D;
            }
        }

        mc.player.setVelocity(x, y, z);
    }

    /** Для KillAura/TriggerBot — нет, модуль самодостаточен. */
    public static boolean isActive() {
        Module m = kava.client.module.ModuleManager.get("AntiKnockback");
        return m != null && m.isEnabled();
    }
}
