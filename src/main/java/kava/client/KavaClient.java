package kava.client;

import kava.client.gui.DropDownGui;
import kava.client.hud.HudRenderer;
import kava.client.module.ModuleManager;
import kava.client.module.impl.combat.AimBot;
import kava.client.module.impl.combat.KillAura;
import kava.client.module.impl.combat.TriggerBot;
import kava.client.module.impl.misc.Optimizer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KavaClient implements ClientModInitializer {
    public static final String NAME = "KavaClient";
    public static final String VERSION = "1.0.0";

    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.register(new KillAura());
        ModuleManager.register(new TriggerBot());
        ModuleManager.register(new AimBot());
        ModuleManager.register(new Optimizer());

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kavaclient.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.kavaclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKey.wasPressed()) {
                client.setScreen(new DropDownGui());
            }
            ModuleManager.onTick();
        });

        HudRenderCallback.EVENT.register(new HudRenderer());
    }
}
