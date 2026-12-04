package kava.client.gui;

import kava.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Панель одной категории: шапка + строки модулей (с настройками).
 */
public class Panel {
    public static final int WIDTH = 300;
    public static final int HEADER_H = 18;
    public static final int ROW_H = 14;

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final DropDownGui gui;
    private final String title;
    private final List<ModuleComponent> components = new ArrayList<>();

    private int x;
    private int y;
    private boolean expanded = true;
    private boolean dragging;
    private boolean dragged;
    private double dragOffsetX;
    private double dragOffsetY;
    private int scroll;

    public Panel(DropDownGui gui, String title, List<Module> modules, int x, int y) {
        this.gui = gui;
        this.title = title;
        this.x = x;
        this.y = y;
        for (Module module : modules) {
            components.add(new ModuleComponent(this, module));
        }
    }

    public DropDownGui getGui() {
        return gui;
    }

    public int getX() {
        return x;
    }

    public boolean isExpanded() {
        return expanded;
    }

    private int contentHeight() {
        int h = 0;
        for (ModuleComponent component : components) {
            h += component.height();
        }
        return h;
    }

    private int visibleHeight() {
        if (!expanded) {
            return 0;
        }
        int max = mc.getWindow().getScaledHeight() - y - HEADER_H - 24;
        return Math.max(0, Math.min(contentHeight(), max));
    }

    public int height() {
        return HEADER_H + visibleHeight();
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - visibleHeight());
    }

    public void render(DrawContext ctx, int mouseX, int mouseY) {
        int h = height();

        ctx.fill(x, y, x + WIDTH, y + h, DropDownGui.PANEL_BG);
        ctx.fill(x, y, x + WIDTH, y + HEADER_H,
                expanded ? DropDownGui.HEADER_BG : DropDownGui.HEADER_COLLAPSED);
        ctx.fill(x, y, x + 2, y + HEADER_H, DropDownGui.ACCENT);

        ctx.drawTextWithShadow(mc.textRenderer, title, x + 6, y + 4, DropDownGui.TEXT);

        String marker = expanded ? "v" : ">";
        ctx.drawTextWithShadow(mc.textRenderer, marker,
                x + WIDTH - mc.textRenderer.getWidth(marker) - 5, y + 4, DropDownGui.TEXT_DIM);

        if (!expanded) {
            return;
        }

        ctx.enableScissor(x, y + HEADER_H, x + WIDTH, y + h);

        int rowTop = y + HEADER_H - scroll;
        for (ModuleComponent component : components) {
            int componentHeight = component.height();
            if (rowTop + componentHeight > y + HEADER_H && rowTop < y + h) {
                component.render(ctx, mouseX, mouseY, rowTop);
            }
            rowTop += componentHeight;
        }

        ctx.disableScissor();
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX < x || mouseX > x + WIDTH) {
            return false;
        }

        if (mouseY >= y && mouseY <= y + HEADER_H) {
            dragging = true;
            dragged = false;
            dragOffsetX = mouseX - x;
            dragOffsetY = mouseY - y;
            return true;
        }

        if (!expanded || mouseY <= y + HEADER_H || mouseY > y + height()) {
            return false;
        }

        int rowTop = y + HEADER_H - scroll;
        for (ModuleComponent component : components) {
            int componentHeight = component.height();
            if (mouseY >= rowTop && mouseY < rowTop + componentHeight) {
                if (component.mouseClicked(mouseX, mouseY, button, rowTop)) {
                    return true;
                }
            }
            rowTop += componentHeight;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button) {
        if (dragging) {
            int newX = (int) Math.round(mouseX - dragOffsetX);
            int newY = (int) Math.round(mouseY - dragOffsetY);
            if (newX != x || newY != y) {
                dragged = true;
            }
            x = Math.max(0, Math.min(newX, mc.getWindow().getScaledWidth() - WIDTH));
            y = Math.max(0, Math.min(newY, mc.getWindow().getScaledHeight() - HEADER_H));
            return true;
        }

        for (ModuleComponent component : components) {
            if (component.mouseDragged(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging) {
            dragging = false;
            if (!dragged) {
                expanded = !expanded;
            }
            dragged = false;
            return true;
        }

        for (ModuleComponent component : components) {
            if (component.mouseReleased(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!expanded) {
            return false;
        }
        if (mouseX < x || mouseX > x + WIDTH || mouseY < y || mouseY > y + height()) {
            return false;
        }
        int before = scroll;
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.round(amount * 12)));
        return scroll != before;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (ModuleComponent component : components) {
            if (component.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return false;
    }
}
