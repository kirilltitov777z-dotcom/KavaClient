package kava.client.module.setting;

import java.util.LinkedHashMap;
import java.util.Set;

public class MultiBoxSetting extends Setting<LinkedHashMap<String, Boolean>> {

    public MultiBoxSetting(String name, BooleanSetting... entries) {
        super(name, new LinkedHashMap<>());
        for (BooleanSetting entry : entries) {
            getValue().put(entry.getName(), entry.getValue());
        }
    }

    public boolean get(String key) {
        return getValue().getOrDefault(key, false);
    }

    public void set(String key, boolean value) {
        getValue().put(key, value);
    }

    public void toggle(String key) {
        getValue().put(key, !get(key));
    }

    public Set<String> keys() {
        return getValue().keySet();
    }
}
