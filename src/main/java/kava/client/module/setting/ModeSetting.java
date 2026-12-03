package kava.client.module.setting;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String defaultValue, String... modes) {
        super(name, defaultValue);
        this.modes = Arrays.asList(modes);
    }

    public boolean is(String mode) {
        return getValue().equalsIgnoreCase(mode);
    }

    public List<String> getModes() {
        return modes;
    }

    public void cycle() {
        int index = modes.indexOf(getValue());
        if (index < 0) {
            index = 0;
        }
        setValue(modes.get((index + 1) % modes.size()));
    }

    public void cycleBack() {
        int index = modes.indexOf(getValue());
        if (index < 0) {
            index = 0;
        }
        setValue(modes.get((index - 1 + modes.size()) % modes.size()));
    }
}
