package kava.client.gui.component;

import kava.client.gui.DropDownGui;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.ModeSetting;
import kava.client.module.setting.MultiBoxSetting;
import kava.client.module.setting.Setting;
import kava.client.module.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Базовый компонент настройки внутри строки модуля.
 */
public abstract class SettingComponent {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();
    public static final int HEIGHT = 11;

    protected final Setting<?> setting;

    protected SettingComponent(Setting<?> setting) {
        this.setting = setting;
    }

    public static SettingComponent create(Setting<?> setting) {
        if (setting instanceof BooleanSetting booleanSetting) {
            return new BooleanComponent(booleanSetting);
        }
        if (setting instanceof ModeSetting modeSetting) {
            return new ModeComponent(modeSetting);
        }
        if (setting instanceof SliderSetting sliderSetting) {
            return new SliderComponent(sliderSetting);
        }
        if (setting instanceof MultiBoxSetting multiBoxSetting) {
            return new MultiBoxComponent(multiBoxSetting);
        }
        return null;
    }

    public int height() {
        return HEIGHT;
    }

    public abstract void render(DrawContext ctx, int x, int width, int top, int mouseX, int mouseY);

    public abstract boolean mouseClicked(double mouseX, double mouseY, int button, int x, int width, int top);

    public boolean mouseDragged(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    protected static boolean hovered(double mouseX, double mouseY, int x, int width, int top) {
        return mouseX >= x && mouseX <= x + width && mouseY >= top && mouseY < top + HEIGHT;
    }
}
