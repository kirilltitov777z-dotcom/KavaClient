package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;
import kava.client.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

/**
 * PlayerESP — коробки вокруг сущностей (цвет по типу).
 */
public class PlayerESP extends Module {

    private final SliderSetting range = new SliderSetting("Дальность", 64.0F, 8.0F, 128.0F, 8.0F);
    private final SliderSetting width = new SliderSetting("Толщина", 0.03F, 0.01F, 0.1F, 0.01F);

    public PlayerESP() {
        super("PlayerESP", "Подсветка сущностей", Category.RENDER);
        addSettings(range, width);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        if (!RenderUtil.ready(ctx) || mc.world == null || mc.player == null) {
            return;
        }

        Box area = mc.player.getBoundingBox().expand(range.getValue());
        for (Entity entity : mc.world.getOtherEntities(mc.player, area)) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }

            float r;
            float g;
            float b;
            if (entity instanceof PlayerEntity) {
                if (living.isInvisible() && !shouldSeeInvisible()) {
                    continue;
                }
                r = 1.0F;
                g = 0.35F;
                b = 0.35F;
            } else if (entity instanceof Monster) {
                r = 1.0F;
                g = 0.55F;
                b = 0.0F;
            } else if (entity instanceof AnimalEntity) {
                r = 0.35F;
                g = 1.0F;
                b = 0.35F;
            } else {
                r = 0.6F;
                g = 0.6F;
                b = 1.0F;
            }

            Box box = living.getBoundingBox().expand(width.getValue());
            RenderUtil.box(ctx, box, r, g, b, 0.9F);
        }
    }

    private boolean shouldSeeInvisible() {
        var module = kava.client.module.ModuleManager.get("NameTags");
        return module != null && module.isEnabled();
    }
}
