package kava.client.gui;

import kava.client.KavaClient;
import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Меню KavaClient: тёмная тема, лого чита, табы по категориям, один центрированный список.
 * ЛКМ — вкл/выкл · ПКМ — настройки · колесо — скролл.
 */
public class DropDownGui extends Screen {
    public static final int ACCENT = 0xFF8B5CF6;
    public static final int ACCENT_SOFT = 0xFFC4B5FD;
    public static final int PANEL_BG = 0xEF12121F;
    public static final int HEADER_BG = 0xF01B1B2E;
    public static final int HEADER_COLLAPSED = 0xF0161625;
    public static final int ROW_HOVER = 0x2FFFFFFF;
    public static final int TEXT = 0xFFF2F2FA;
    public static final int TEXT_DIM = 0xFF9CA0BC;

    private static final int HEADER_H = 44;
    private static final int TAB_Y = 52;
    private static final int TAB_H = 18;
    private static final int TAB_W = 104;
    private static final int TAB_GAP = 4;

    private Category activeCategory = Category.COMBAT;
    private final List<Panel> panels = new ArrayList<>();

    public DropDownGui() {
        super(Text.literal("KavaClient"));
    }

    @Override
    protected void init() {
        rebuildPanel();
    }

    private void rebuildPanel() {
        panels.clear();
        List<Module> modules = ModuleManager.getByCategory(activeCategory);
        int x = (width - Panel.WIDTH) / 2;
        int y = TAB_Y + TAB_H + 10;
        panels.add(new Panel(this, activeCategory.getDisplayName(), modules, x, y));
    }

    private void switchCategory(Category category) {
        if (category == activeCategory) {
            return;
        }
        activeCategory = category;
        rebuildPanel();
    }

    private int tabStartX() {
        int total = Category.values().length * TAB_W + (Category.values().length - 1) * TAB_GAP;
        return (width - total) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // тёмная тема — весь экран
        ctx.fill(0, 0, width, height, 0xF5090A12);
        ctx.fill(0, 0, width, HEADER_H, 0xF010111D);
        ctx.fill(0, HEADER_H - 1, width, HEADER_H, ACCENT);

        // лого чита
        ctx.fill(14, 11, 32, 29, ACCENT);
        ctx.drawTextWithShadow(textRenderer, "K", 19, 15, 0xFFFFFFFF);
        ctx.drawText(textRenderer,
                Text.literal("KAVA").setStyle(Style.EMPTY.withBold(true).withColor(Formatting.LIGHT_PURPLE)),
                38, 10, 0, false);
        ctx.drawText(textRenderer,
                Text.literal("CLIENT").setStyle(Style.EMPTY.withBold(true).withColor(Formatting.WHITE)),
                38 + textRenderer.getWidth("KAVA") + 4, 10, 0, false);

        String ver = "v" + KavaClient.VERSION + "  ·  MC 1.21.4";
        ctx.drawTextWithShadow(textRenderer, ver, width - textRenderer.getWidth(ver) - 12, 13, TEXT_DIM);

        // табы
        int x = tabStartX();
        for (Category category : Category.values()) {
            boolean active = category == activeCategory;
            ctx.fill(x, TAB_Y, x + TAB_W, TAB_Y + TAB_H, active ? 0xF0252440 : 0xCC161725);
            if (active) {
                ctx.fill(x, TAB_Y + TAB_H - 2, x + TAB_W, TAB_Y + TAB_H, ACCENT);
            }
            String label = category.getDisplayName();
            int tw = textRenderer.getWidth(label);
            ctx.drawTextWithShadow(textRenderer, label, x + (TAB_W - tw) / 2, TAB_Y + 4,
                    active ? ACCENT_SOFT : TEXT_DIM);
            x += TAB_W + TAB_GAP;
        }

        for (Panel panel : panels) {
            panel.render(ctx, mouseX, mouseY);
        }

        String hint = "ЛКМ — вкл/выкл   ·   ПКМ — настройки   ·   колесо — скролл   ·   RShift — закрыть";
        ctx.drawTextWithShadow(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, height - 14, TEXT_DIM);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY >= TAB_Y && mouseY <= TAB_Y + TAB_H) {
            int x = tabStartX();
            for (Category category : Category.values()) {
                if (mouseX >= x && mouseX <= x + TAB_W) {
                    switchCategory(category);
                    return true;
                }
                x += TAB_W + TAB_GAP;
            }
        }
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseDragged(mouseX, mouseY, button)) {
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseReleased(mouseX, mouseY, button)) {
                return true;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseScrolled(mouseX, mouseY, verticalAmount)) {
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (Panel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
