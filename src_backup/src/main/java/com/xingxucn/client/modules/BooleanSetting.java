package com.xingxucn.client.modules;

public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public BooleanSetting(String name, String description, boolean defaultValue, Dependency dependency, java.util.function.Consumer<Boolean> onChanged) {
        super(name, description, defaultValue, dependency, onChanged);
    }

    @Override
    public String getType() { return "boolean"; }

    public boolean getBooleanValue() { return getValue(); }

    @Override
    public String getValueString() { return getValue() ? "ON" : "OFF"; }
}
