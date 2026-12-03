package kava.client.module.setting;

public class SliderSetting extends Setting<Float> {
    private final float min;
    private final float max;
    private final float step;

    public SliderSetting(String name, float defaultValue, float min, float max, float step) {
        super(name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        setValue(defaultValue);
    }

    public float getMin() {
        return min;
    }

    public float getMax() {
        return max;
    }

    public float getStep() {
        return step;
    }

    @Override
    public void setValue(Float value) {
        float clamped = Math.max(min, Math.min(max, value));
        if (step > 0.0F) {
            clamped = min + Math.round((clamped - min) / step) * step;
        }
        super.setValue(clamped);
    }

    public double getPercent() {
        if (max - min <= 0.0F) {
            return 0.0;
        }
        return (getValue() - min) / (max - min);
    }

    public void setPercent(double percent) {
        percent = Math.max(0.0, Math.min(1.0, percent));
        setValue((float) (min + (max - min) * percent));
    }
}
