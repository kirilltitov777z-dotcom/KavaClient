package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import net.minecraft.text.Text;

/**
 * DeathCoords — при смерти координаты падения в чат, разово за жизнь.
 */
public class DeathCoords extends Module {

    private final BooleanSetting toServer = new BooleanSetting("В общий чат", false);
    private boolean armed = true;

    public DeathCoords() {
        super("DeathCoords", "Координаты при смерти", Category.RENDER);
        addSettings(toServer);
    }

    @Override
    protected void onEnable() {
        armed = true;
    }

    @Override
    public void onTick() {
        if (mc.player == null) {
            return;
        }
        if (mc.player.getHealth() > 0.0F) {
            armed = true;
            return;
        }
        if (!armed) {
            return;
        }
        armed = false;

        int x = (int) Math.floor(mc.player.getX());
        int y = (int) Math.floor(mc.player.getY());
        int z = (int) Math.floor(mc.player.getZ());
        String msg = "[KavaClient] Death @ " + x + " " + y + " " + z;

        if (toServer.getValue() && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendChatMessage(msg);
        } else if (mc.inGameHud != null) {
            mc.inGameHud.getChatHud().addMessage(Text.literal(msg));
        }
    }
}
