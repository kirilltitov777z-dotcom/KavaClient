package kava.client.gui.component;

import kava.client.gui.DropDownGui;
import kava.client.module.setting.BooleanSetting;
import net.minecraft.client.gui.DrawContext;

public class BooleanComponent extends SettingComponent {
    private final BooleanSetting bool;

    public BooleanComponent(BooleanSetting setting) {
        super(setting);
        this.bool = setting;
    }

    @Override
    public void render(DrawContext ctx, int x, int width, int top, int mouseX, int mouseY) {
        if (hovered(mouseX, mouseY, x, width, top)) {
            ctx.fill(x, top, x + width, top + HEIGHT, DropDownGui.ROW_HOVER);
        }

        ctx.drawTextWithShadow(mc.textRenderer, bool.getName(), x + 4, top + 2, DropDownGui.TEXT_DIM);

        int boxX = x + width - 12;
        ctx.fill(boxX, top + 2, boxX + 10, top + 9,
                bool.getValue() ? DropDownGui.ACCENT : 0x55000000);

        if (bool.getValue()) {
            ctx.drawTextWithShadow(mc.textRenderer, "v", boxX + 3, top + 2, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int width, int top) {
        if (!hovered(mouseX, mouseY, x, width, top)) {
            return false;
        }
        bool.toggle();
        return true;
    }
}
