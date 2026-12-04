package kava.client.gui;

import kava.client.gui.component.BindComponent;
import kava.client.gui.component.SettingComponent;
import kava.client.module.Module;
import kava.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Строка модуля в панели: слева имя/статус, справа бинд, снизу — раскрываемые настройки.
 */
public class ModuleComponent {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final Panel panel;
    private final Module module;
    private final List<SettingComponent> settings = new ArrayList<>();
    private boolean settingsExpanded;

    public ModuleComponent(Panel panel, Module module) {
        this.panel = panel;
        this.module = module;

        for (Setting<?> setting : module.getSettings()) {
            SettingComponent component = SettingComponent.create(setting);
            if (component != null) {
                settings.add(component);
            }
        }
        settings.add(new BindComponent(module));
    }

    public int height() {
        int h = Panel.ROW_H;
        if (settingsExpanded) {
            for (SettingComponent component : settings) {
                h += component.height();
            }
        }
        return h;
    }

    public void render(DrawContext ctx, int mouseX, int mouseY, int top) {
        int x = panel.getX();
        int rowBottom = top + Panel.ROW_H;

        boolean hovered = mouseX >= x && mouseX <= x + Panel.WIDTH && mouseY >= top && mouseY < rowBottom;
        if (hovered) {
            ctx.fill(x, top, x + Panel.WIDTH, rowBottom, DropDownGui.ROW_HOVER);
        }
        if (module.isEnabled()) {
            ctx.fill(x, top, x + 2, rowBottom, DropDownGui.ACCENT);
        }

        int color = module.isEnabled() ? DropDownGui.ACCENT_SOFT : DropDownGui.TEXT;
        ctx.drawTextWithShadow(mc.textRenderer,
                net.minecraft.text.Text.literal(module.getName()).setStyle(net.minecraft.text.Style.EMPTY.withBold(true)),
                x + 8, top + 2, color);

        if (module.getKey() > 0) {
            String keyName = keyName(module.getKey());
            int keyWidth = mc.textRenderer.getWidth(keyName);
            ctx.drawTextWithShadow(mc.textRenderer, keyName,
                    x + Panel.WIDTH - keyWidth - 5, top + 3, DropDownGui.TEXT_DIM);
        }

        if (!settingsExpanded) {
            return;
        }

        int settingTop = top + Panel.ROW_H;
        for (SettingComponent component : settings) {
            int componentHeight = component.height();
            component.render(ctx, x + 2, Panel.WIDTH - 4, settingTop, mouseX, mouseY);
            settingTop += componentHeight;
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, int top) {
        int x = panel.getX();

        if (mouseY >= top && mouseY < top + Panel.ROW_H) {
            if (button == 0) {
                module.toggle();
            } else if (button == 1) {
                settingsExpanded = !settingsExpanded;
            }
            return true;
        }

        if (!settingsExpanded) {
            return false;
        }

        int settingTop = top + Panel.ROW_H;
        for (SettingComponent component : settings) {
            int componentHeight = component.height();
            if (mouseY >= settingTop && mouseY < settingTop + componentHeight) {
                if (component.mouseClicked(mouseX, mouseY, button, x + 2, Panel.WIDTH - 4, settingTop)) {
                    return true;
                }
            }
            settingTop += componentHeight;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button) {
        for (SettingComponent component : settings) {
            if (component.mouseDragged(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (SettingComponent component : settings) {
            if (component.mouseReleased(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!settingsExpanded) {
            return false;
        }
        for (SettingComponent component : settings) {
            if (component.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return false;
    }

    private String keyName(int key) {
        try {
            return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        } catch (Throwable t) {
            return String.valueOf(key);
        }
    }
}
