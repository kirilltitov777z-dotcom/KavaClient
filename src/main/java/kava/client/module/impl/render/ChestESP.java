package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * ChestESP — подсвечивает сундуки/шалкеры в радиусе.
 */
public class ChestESP extends Module {

    private final SliderSetting range = new SliderSetting("Радиус", 48.0F, 8.0F, 96.0F, 8.0F);

    public ChestESP() {
        super("ChestESP", "Подсветка сундуков", Category.RENDER);
        addSettings(range);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        if (!RenderUtil.ready(ctx) || mc.world == null || mc.player == null) {
            return;
        }

        BlockPos origin = mc.player.getBlockPos();
        int radius = range.getValue().intValue();

        for (BlockPos pos : BlockPos.iterate(
                origin.getX() - radius, origin.getY() - radius, origin.getZ() - radius,
                origin.getX() + radius, origin.getY() + radius, origin.getZ() + radius)) {
            var be = mc.world.getBlockEntity(pos);
            if (be instanceof ChestBlockEntity || be instanceof EnderChestBlockEntity
                    || be instanceof ShulkerBoxBlockEntity) {
                RenderUtil.box(ctx, new Box(pos), 1.0F, 0.85F, 0.0F, 0.95F);
            }
        }
    }
}
