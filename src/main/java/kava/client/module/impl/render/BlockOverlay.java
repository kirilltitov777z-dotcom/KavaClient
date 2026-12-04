package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;

/**
 * BlockOverlay — своя подсветка блока под прицелом (вместо ванильной).
 */
public class BlockOverlay extends Module {

    private final SliderSetting width = new SliderSetting("Прозрачность", 0.35F, 0.05F, 1.0F, 0.05F);

    public BlockOverlay() {
        super("BlockOverlay", "Подсветка блока под прицелом", Category.RENDER);
        addSettings(width);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        if (!RenderUtil.ready(ctx) || mc.crosshairTarget == null) {
            return;
        }
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        Box box = new Box(hit.getBlockPos()).expand(0.003D);
        float alpha = width.getValue();
        RenderUtil.box(ctx, box, 0.55F, 0.36F, 0.96F, alpha);
        // полупрозрачная заливка грани
        RenderUtil.box(ctx, new Box(hit.getBlockPos()), 0.55F, 0.36F, 0.96F, alpha * 0.4F);
    }
}
