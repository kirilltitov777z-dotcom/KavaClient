package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.impl.combat.HitBox;
import kava.client.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

/**
 * HitBoxes — рисует реальные (и расширенные) хитбоксы вокруг игроков.
 */
public class HitBoxes extends Module {

    public HitBoxes() {
        super("HitBoxes", "Показать хитбоксы", Category.RENDER);
    }

    private double expand() {
        var module = kava.client.module.ModuleManager.get("HitBox");
        if (module instanceof HitBox hitBox && hitBox.isEnabled()) {
            return hitBox.getExpand();
        }
        return 0.0D;
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        if (!RenderUtil.ready(ctx) || mc.world == null || mc.player == null) {
            return;
        }

        double extra = expand();
        Box area = mc.player.getBoundingBox().expand(32.0D);
        for (Entity entity : mc.world.getOtherEntities(mc.player, area)) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (!(entity instanceof PlayerEntity)) {
                continue;
            }
            Box box = living.getBoundingBox().expand(extra);
            RenderUtil.box(ctx, box, 1.0F, 0.0F, 1.0F, 0.9F);
        }
    }
}
