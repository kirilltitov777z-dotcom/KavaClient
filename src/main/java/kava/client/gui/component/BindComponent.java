package kava.client.gui.component;

import kava.client.gui.DropDownGui;
import kava.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Назначение клавиши модулю: клик — слушать, ESC — сброс.
 */
public class BindComponent extends SettingComponent {
    private final Module module;
    private boolean listening;

    public BindComponent(Module module) {
        super(null);
        this.module = module;
    }

    @Override
    public void render(DrawContext ctx, int x, int width, int top, int mouseX, int mouseY) {
        if (hovered(mouseX, mouseY, x, width, top)) {
            ctx.fill(x, top, x + width, top + HEIGHT, DropDownGui.ROW_HOVER);
        }

        ctx.drawTextWithShadow(mc.textRenderer, "Клавиша", x + 4, top + 2, DropDownGui.TEXT_DIM);

        String value;
        int color;
        if (listening) {
            value = "...";
            color = DropDownGui.ACCENT;
        } else if (module.getKey() > 0) {
            value = keyName(module.getKey());
            color = DropDownGui.ACCENT_SOFT;
        } else {
            value = "нет";
            color = DropDownGui.TEXT_DIM;
        }

        int valueWidth = mc.textRenderer.width(value);
        ctx.drawTextWithShadow(mc.textRenderer, value, x + width - valueWidth - 4, top + 2, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int width, int top) {
        if (!hovered(mouseX, mouseY, x, width, top)) {
            return false;
        }
        listening = true;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!listening) {
            return false;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            module.setKey(0);
        } else {
            module.setKey(keyCode);
        }
        listening = false;
        return true;
    }

    private String keyName(int key) {
        try {
            return InputUtil.Type.KEYSYM.create(key).getLocalizedText().getString();
        } catch (Throwable t) {
            return String.valueOf(key);
        }
    }
}
