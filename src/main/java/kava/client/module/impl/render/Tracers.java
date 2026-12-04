package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.ModeSetting;
import kava.client.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Tracers — линии от камеры к сущностям.
 */
public class Tracers extends Module {

    private final ModeSetting mode = new ModeSetting("Кому", "Игроки",
            "Игроки", "Все живые", "Мобы");

    public Tracers() {
        super("Tracers", "Линии к сущностям", Category.RENDER);
        addSettings(mode);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        if (!RenderUtil.ready(ctx) || mc.world == null || mc.player == null) {
            return;
        }

        Vec3d from = ctx.camera().getPos().add(0.0D, -0.2D, 0.0D);
        Box area = mc.player.getBoundingBox().expand(64.0D);

        for (Entity entity : mc.world.getOtherEntities(mc.player, area)) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (!matches(living)) {
                continue;
            }

            Vec3d to = living.getPos().add(0.0D, living.getBoundingBox().getLengthY() * 0.6D, 0.0D);

            float r = 1.0F;
            float g = 1.0F;
            float b = 1.0F;
            if (entity instanceof PlayerEntity) {
                r = 1.0F;
                g = 0.35F;
                b = 0.35F;
            } else if (entity instanceof Monster) {
                r = 1.0F;
                g = 0.55F;
                b = 0.0F;
            } else {
                g = 0.8F;
                b = 0.35F;
            }

            RenderUtil.line(ctx, from, to, r, g, b, 0.8F);
        }
    }

    private boolean matches(LivingEntity living) {
        if (mode.is("Игроки")) {
            return living instanceof PlayerEntity;
        }
        if (mode.is("Мобы")) {
            return living instanceof Monster;
        }
        return true;
    }
}
