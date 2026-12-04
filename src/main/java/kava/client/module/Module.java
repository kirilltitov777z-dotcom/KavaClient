package kava.client.module;

import kava.client.module.setting.Setting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();

    private boolean enabled;
    private int key;
    private boolean wasPressed;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public final String getName() {
        return name;
    }

    public final String getDescription() {
        return description;
    }

    public final Category getCategory() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void toggle() {
        if (enabled) {
            disable();
        } else {
            enable();
        }
    }

    public final void enable() {
        if (!enabled) {
            enabled = true;
            onEnable();
        }
    }

    public final void disable() {
        if (enabled) {
            enabled = false;
            onDisable();
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onTick() {
    }

    /** Рендер в мире (ESP, трейсеры, наметки). Вызывается при включённом модуле. */
    public void onWorldRender(WorldRenderContext context) {
    }

    /** Рендер на экране (радар, инфо-панели). Вызывается при включённом модуле. */
    public void onHudRender(DrawContext ctx, int mouseX, int mouseY) {
    }

    public final int getKey() {
        return key;
    }

    public final void setKey(int key) {
        this.key = key;
    }

    public final boolean wasPressed() {
        return wasPressed;
    }

    public final void setWasPressed(boolean wasPressed) {
        this.wasPressed = wasPressed;
    }

    @SafeVarargs
    protected final void addSettings(Setting<?>... additions) {
        Collections.addAll(settings, additions);
    }

    public final List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }
}
