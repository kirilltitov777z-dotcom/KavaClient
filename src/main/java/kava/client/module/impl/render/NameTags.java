package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.Entity;

/**
 * NameTags — ник и здоровье над игроками, видно сквозь стены.
 */
public class NameTags extends Module {

    public NameTags() {
        super("NameTags", "Ники с ХП над игроками", Category.RENDER);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx) {
        if (!RenderUtil.ready(ctx) || mc.world == null) {
            return;
        }

        net.minecraft.util.math.Box area = mc.player.getBoundingBox().expand(64.0D);
        for (Entity entity : mc.world.getOtherEntities(mc.player, area)) {
            if (!(entity instanceof PlayerEntity player) || player == mc.player || player.isSpectator()) {
                continue;
            }

            Vec3d pos = player.getPos().add(0.0D, player.getBoundingBox().getLengthY() + 0.35D, 0.0D);

            float health = player.getHealth();
            int color = health > 10.0F ? 0xFF55FF55 : (health > 5.0F ? 0xFFFFFF55 : 0xFFFF5555);

            Text label = Text.literal(String.format("%s %.1f ❤", player.getName().getString(), health));
            RenderUtil.text(ctx, label, pos, 1.0F, color);

            if (kava.client.util.FriendManager.isFriend(player.getName().getString())) {
                RenderUtil.text(ctx, Text.literal("FRIEND"), pos.add(0.0D, 0.35D, 0.0D), 0.85F, 0xFF55FFFF);
            }
        }
    }
}
