package kava.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    private ModuleManager() {
    }

    public static void register(Module module) {
        MODULES.add(module);
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : MODULES) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public static Module get(String name) {
        for (Module module : MODULES) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public static void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) {
            return;
        }

        long window = mc.getWindow().getHandle();

        for (Module module : MODULES) {
            int key = module.getKey();
            if (key > 0) {
                boolean pressed = InputUtil.isKeyPressed(window, key);
                if (pressed && !module.wasPressed()) {
                    module.toggle();
                }
                module.setWasPressed(pressed);
            }

            if (module.isEnabled()) {
                try {
                    module.onTick();
                } catch (Throwable t) {
                    module.disable();
                    System.err.println("[KavaClient] " + module.getName() + " crashed and was disabled:");
                    t.printStackTrace();
                }
            }
        }
    }

    public static void onWorldRender(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
        for (Module module : MODULES) {
            if (module.isEnabled()) {
                try {
                    module.onWorldRender(context);
                } catch (Throwable t) {
                    module.disable();
                    System.err.println("[KavaClient] " + module.getName() + " render crash:");
                    t.printStackTrace();
                }
            }
        }
    }

    public static void onHudRender(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY) {
        for (Module module : MODULES) {
            if (module.isEnabled()) {
                try {
                    module.onHudRender(ctx, mouseX, mouseY);
                } catch (Throwable t) {
                    module.disable();
                    System.err.println("[KavaClient] " + module.getName() + " hud crash:");
                    t.printStackTrace();
                }
            }
        }
    }
}
