package kava.client.gui.component;

import kava.client.gui.DropDownGui;
import kava.client.module.setting.MultiBoxSetting;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class MultiBoxComponent extends SettingComponent {
    private final MultiBoxSetting multi;
    private final List<String> keys = new ArrayList<>();
    private boolean expanded;

    public MultiBoxComponent(MultiBoxSetting setting) {
        super(setting);
        this.multi = setting;
        this.keys.addAll(setting.keys());
    }

    @Override
    public int height() {
        return HEIGHT + (expanded ? keys.size() * HEIGHT : 0);
    }

    @Override
    public void render(DrawContext ctx, int x, int width, int top, int mouseX, int mouseY) {
        if (hovered(mouseX, mouseY, x, width, top)) {
            ctx.fill(x, top, x + width, top + HEIGHT, DropDownGui.ROW_HOVER);
        }

        ctx.drawTextWithShadow(mc.textRenderer, multi.getName(), x + 4, top + 2, DropDownGui.TEXT_DIM);

        int on = 0;
        for (String key : keys) {
            if (multi.get(key)) {
                on++;
            }
        }
        String counter = on + "/" + keys.size();
        int counterWidth = mc.textRenderer.getWidth(counter);
        ctx.drawTextWithShadow(mc.textRenderer, counter, x + width - counterWidth - 4, top + 2, DropDownGui.ACCENT_SOFT);

        if (!expanded) {
            return;
        }

        int childTop = top + HEIGHT;
        for (String key : keys) {
            boolean childHovered = mouseX >= x && mouseX <= x + width
                    && mouseY >= childTop && mouseY < childTop + HEIGHT;
            if (childHovered) {
                ctx.fill(x, childTop, x + width, childTop + HEIGHT, DropDownGui.ROW_HOVER);
            }

            ctx.drawTextWithShadow(mc.textRenderer, key, x + 10, childTop + 2, DropDownGui.TEXT);

            int boxX = x + width - 12;
            ctx.fill(boxX, childTop + 2, boxX + 10, childTop + 9,
                    multi.get(key) ? DropDownGui.ACCENT : 0x55000000);
            if (multi.get(key)) {
                ctx.drawTextWithShadow(mc.textRenderer, "v", boxX + 3, childTop + 2, 0xFFFFFFFF);
            }

            childTop += HEIGHT;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int width, int top) {
        if (hovered(mouseX, mouseY, x, width, top)) {
            expanded = !expanded;
            return true;
        }

        if (!expanded) {
            return false;
        }

        int childTop = top + HEIGHT;
        for (String key : keys) {
            if (mouseX >= x && mouseX <= x + width
                    && mouseY >= childTop && mouseY < childTop + HEIGHT) {
                multi.toggle(key);
                return true;
            }
            childTop += HEIGHT;
        }
        return false;
    }
}
