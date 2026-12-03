package kava.client.gui;

import kava.client.KavaClient;
import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Dropdown-GUI: колонки по категориям, шапки тащатся, ЛКМ — вкл/выкл, ПКМ — настройки.
 */
public class DropDownGui extends Screen {
    public static final int ACCENT = 0xFF8B5CF6;
    public static final int ACCENT_SOFT = 0xFFB794F6;
    public static final int PANEL_BG = 0xE6161622;
    public static final int HEADER_BG = 0xF023233A;
    public static final int HEADER_COLLAPSED = 0xF01A1A2B;
    public static final int ROW_HOVER = 0x33FFFFFF;
    public static final int TEXT = 0xFFE6E6F2;
    public static final int TEXT_DIM = 0xFF9C9CB8;

    private final List<Panel> panels = new ArrayList<>();

    public DropDownGui() {
        super(Text.literal("KavaClient"));
    }

    @Override
    protected void init() {
        panels.clear();
        int x = 8;
        for (Category category : Category.values()) {
            List<Module> modules = ModuleManager.getByCategory(category);
            if (modules.isEmpty()) {
                continue;
            }
            panels.add(new Panel(this, category.getDisplayName(), modules, x, 8));
            x += Panel.WIDTH + 6;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x8C000000);

        for (Panel panel : panels) {
            panel.render(ctx, mouseX, mouseY);
        }

        String hint = "ЛКМ — вкл/выкл · ПКМ — настройки · шапку можно тащить · колесо — скролл";
        ctx.drawTextWithShadow(textRenderer, hint, 8, height - 12, TEXT_DIM);

        String title = KavaClient.NAME + " " + KavaClient.VERSION;
        ctx.drawTextWithShadow(textRenderer, title, width - textRenderer.getWidth(title) - 8, height - 12, ACCENT_SOFT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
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
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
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
