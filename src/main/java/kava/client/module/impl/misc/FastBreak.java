package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * FastBreak — повторные обновления ломания блока, пока держится ЛКМ.
 */
public class FastBreak extends Module {

    private final SliderSetting speed = new SliderSetting("Ускорение", 2.0F, 2.0F, 5.0F, 1.0F);

    public FastBreak() {
        super("FastBreak", "Быстрое ломание", Category.MISC);
        addSettings(speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }
        if (!mc.options.attackKey.isPressed()) {
            return;
        }
        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) {
            return;
        }
        if (!(mc.crosshairTarget instanceof BlockHitResult hit)) {
            return;
        }

        int extra = speed.getValue().intValue() - 1;
        for (int i = 0; i < extra; i++) {
            mc.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
        }
    }
}
