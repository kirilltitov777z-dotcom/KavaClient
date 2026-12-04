package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.impl.combat.KillAura;
import kava.client.module.setting.SliderSetting;
import net.minecraft.text.Text;

/**
 * AutoDisconnect — при критическом здоровании вылет с сервера.
 */
public class AutoDisconnect extends Module {

    private final SliderSetting health = new SliderSetting("Порог HP", 6.0F, 1.0F, 18.0F, 1.0F);
    private boolean armed = true;

    public AutoDisconnect() {
        super("AutoDisconnect", "Авто-вылет при низком HP", Category.MISC);
        addSettings(health);
    }

    @Override
    protected void onEnable() {
        armed = true;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.getNetworkHandler() == null) {
            return;
        }
        if (mc.player.getHealth() > health.getValue()) {
            armed = true;
            return;
        }
        if (!armed || KillAura.getTarget() == null && mc.player.getHealth() > health.getValue() * 0.5F) {
            return;
        }
        armed = false;

        mc.inGameHud.getChatHud().addMessage(Text.literal("[KavaClient] HP " + (int) mc.player.getHealth() + " — disconnect"));
        mc.getNetworkHandler().getConnection().disconnect(Text.literal("[KavaClient] AutoDisconnect"));
    }
}
