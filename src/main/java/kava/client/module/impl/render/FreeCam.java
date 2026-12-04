package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import net.minecraft.entity.player.PlayerAbilities;

/**
 * FreeCam — полёт сквозь стены: noClip + полёт, падение и столкновения выключены.
 */
public class FreeCam extends Module {

    private boolean oldFlying;
    private boolean oldAllowFlying;
    private boolean oldNoClip;
    private boolean armed;

    public FreeCam() {
        super("FreeCam", "Полёт сквозь стены", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        armed = false;
        if (mc.player == null) {
            return;
        }
        PlayerAbilities ab = mc.player.getAbilities();
        oldFlying = ab.flying;
        oldAllowFlying = ab.allowFlying;
        oldNoClip = mc.player.noClip;
        ab.allowFlying = true;
        ab.flying = true;
        mc.player.noClip = true;
        armed = true;
    }

    @Override
    protected void onDisable() {
        if (mc.player == null || !armed) {
            return;
        }
        mc.player.noClip = oldNoClip;
        PlayerAbilities ab = mc.player.getAbilities();
        ab.flying = oldFlying;
        ab.allowFlying = oldAllowFlying;
        armed = false;
    }

    @Override
    public void onTick() {
        if (mc.player == null || !armed) {
            return;
        }
        mc.player.noClip = true;
        mc.player.getAbilities().allowFlying = true;
        mc.player.getAbilities().flying = true;
        mc.player.fallDistance = 0.0F;
    }
}
