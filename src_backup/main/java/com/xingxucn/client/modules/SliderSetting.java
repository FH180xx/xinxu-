package com.xingxucn.client.modules;

public class SliderSetting extends Setting<Float> {
    private float min;
    private float max;
    private float step;
    private String unit = "";

    public SliderSetting(String name, String description, float value, float min, float max, float step, String unit) {
        this(name, description, value, min, max, step, unit, null, null);
    }

    public SliderSetting(String name, float value, float min, float max) {
        this(name, "", value, min, max, 1, "");
    }

    public SliderSetting(String name, String description, float value, float min, float max, float step, String unit, Dependency dependency, java.util.function.Consumer<Float> onChanged) {
        super(name, description, value, dependency, onChanged);
        this.min = min;
        this.max = max;
        this.step = step;
        this.unit = unit;
    }

    @Override
    public String getType() { return "slider"; }

    public float getFloatValue() { return getValue(); }
    public int getIntValue() { return getValue().intValue(); }
    public float getMin() { return min; }
    public float getMax() { return max; }
    public float getStep() { return step; }
    public String getUnit() { return unit; }

    @Override
    public void setValue(Float value) {
        super.setValue(Math.max(min, Math.min(max, Math.round(value / step) * step)));
    }

    @Override
    public String getValueString() {
        float v = getValue();
        if (step == 1) return (int) v + unit;
        return String.format("%.1f", v) + unit;
    }

    public float getNormalizedValue() {
        return (getValue() - min) / (max - min);
    }

    public void setFromNormalized(float normalized) {
        setValue(min + normalized * (max - min));
    }
}
