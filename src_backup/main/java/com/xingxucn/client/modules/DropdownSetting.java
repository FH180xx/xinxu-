package com.xingxucn.client.modules;

import java.util.List;

public class DropdownSetting extends Setting<Integer> {
    private List<String> options;

    public DropdownSetting(String name, String description, List<String> options, int defaultIndex) {
        this(name, description, options, defaultIndex, null, null);
    }

    public DropdownSetting(String name, String description, List<String> options, int defaultIndex, Dependency dependency, java.util.function.Consumer<Integer> onChanged) {
        super(name, description, defaultIndex, dependency, onChanged);
        this.options = options;
    }

    @Override
    public String getType() { return "dropdown"; }

    public List<String> getOptions() { return options; }
    public int getSelectedIndex() { return getValue(); }
    public String getSelectedValue() { return options.get(getValue()); }

    @Override
    public void setValue(Integer index) {
        super.setValue(Math.max(0, Math.min(index, options.size() - 1)));
    }

    @Override
    public String getValueString() { return getSelectedValue(); }
}
