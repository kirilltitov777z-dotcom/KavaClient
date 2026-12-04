package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;

/**
 * HitBox — расширяет хитбокс цели для захвата KillAura (и подсветки в HitBoxes).
 */
public class HitBox extends Module {

    private final SliderSetting expand = new SliderSetting("Расширение", 0.25F, 0.0F, 1.5F, 0.05F);

    public HitBox() {
        super("HitBox", "Увеличение хитбокса цели", Category.COMBAT);
        addSettings(expand);
    }

    public double getExpand() {
        return expand.getValue();
    }
}
