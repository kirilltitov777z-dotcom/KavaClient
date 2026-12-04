package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.util.FriendManager;
import kava.client.util.InvUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * MiddleClickFriend — средняя кнопка мыши: друг/враг на прицеле.
 */
public class MiddleClickFriend extends Module {

    public MiddleClickFriend() {
        super("MiddleClickFriend", "Средняя кнопка — друг", Category.MISC);
    }

    private int cooldown;

    @Override
    public void onTick() {
        if (mc.player == null || cooldown-- > 0) {
            return;
        }
        if (!InvUtil.isKeyDown(GLFW.GLFW_MOUSE_BUTTON_MIDDLE)) {
            return;
        }
        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.ENTITY) {
            return;
        }
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }
        Entity entity = hit.getEntity();
        if (!(entity instanceof PlayerEntity) || entity == mc.player) {
            return;
        }

        String name = entity.getName().getString();
        FriendManager.toggle(name);
        boolean nowFriend = FriendManager.isFriend(name);
        if (mc.inGameHud != null) {
            mc.inGameHud.getChatHud().addMessage(
                    Text.literal("[KavaClient] " + name + (nowFriend ? " → friend" : " → unfriend")));
        }
        cooldown = 10;
    }
}
