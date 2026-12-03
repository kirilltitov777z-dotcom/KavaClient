package kava.client.gui.component;

import kava.client.gui.DropDownGui;
import kava.client.module.setting.ModeSetting;
import net.minecraft.client.gui.DrawContext;

public class ModeComponent extends SettingComponent {
    private final ModeSetting mode;

    public ModeComponent(ModeSetting setting) {
        super(setting);
        this.mode = setting;
    }

    @Override
    public void render(DrawContext ctx, int x, int width, int top, int mouseX, int mouseY) {
        if (hovered(mouseX, mouseY, x, width, top)) {
            ctx.fill(x, top, x + width, top + HEIGHT, DropDownGui.ROW_HOVER);
        }

        ctx.drawTextWithShadow(mc.textRenderer, mode.getName(), x + 4, top + 2, DropDownGui.TEXT_DIM);

        String value = mode.getValue();
        int valueWidth = mc.textRenderer.getWidth(value);
        ctx.drawTextWithShadow(mc.textRenderer, value, x + width - valueWidth - 4, top + 2, DropDownGui.ACCENT_SOFT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int width, int top) {
        if (!hovered(mouseX, mouseY, x, width, top)) {
            return false;
        }
        if (button == 0) {
            mode.cycle();
        } else {
            mode.cycleBack();
        }
        return true;
    }
}
