package kava.client.gui.component;

import kava.client.gui.DropDownGui;
import kava.client.module.setting.SliderSetting;
import net.minecraft.client.gui.DrawContext;

public class SliderComponent extends SettingComponent {
    private final SliderSetting slider;
    private boolean dragging;
    private int dragX;
    private int dragWidth;

    public SliderComponent(SliderSetting setting) {
        super(setting);
        this.slider = setting;
    }

    @Override
    public void render(DrawContext ctx, int x, int width, int top, int mouseX, int mouseY) {
        if (hovered(mouseX, mouseY, x, width, top)) {
            ctx.fill(x, top, x + width, top + HEIGHT, DropDownGui.ROW_HOVER);
        }

        ctx.drawTextWithShadow(mc.textRenderer, slider.getName(), x + 4, top + 1, DropDownGui.TEXT_DIM);

        String value = format(slider.getValue());
        int valueWidth = mc.textRenderer.getWidth(value);
        ctx.drawTextWithShadow(mc.textRenderer, value, x + width - valueWidth - 4, top + 1, DropDownGui.ACCENT_SOFT);

        int barY = top + HEIGHT - 3;
        ctx.fill(x, barY, x + width, barY + 2, 0x44000000);
        int filled = (int) Math.round(width * slider.getPercent());
        ctx.fill(x, barY, x + Math.max(0, filled), barY + 2, DropDownGui.ACCENT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int width, int top) {
        if (!hovered(mouseX, mouseY, x, width, top)) {
            return false;
        }
        dragging = true;
        dragX = x;
        dragWidth = Math.max(1, width);
        update(mouseX);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button) {
        if (!dragging) {
            return false;
        }
        update(mouseX);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!dragging) {
            return false;
        }
        dragging = false;
        return true;
    }

    private void update(double mouseX) {
        slider.setPercent((mouseX - dragX) / (double) dragWidth);
    }

    private String format(float value) {
        if (slider.getStep() >= 1.0F) {
            return String.valueOf((int) value);
        }
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
