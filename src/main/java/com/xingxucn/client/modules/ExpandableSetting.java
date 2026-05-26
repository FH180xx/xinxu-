package com.xingxucn.client.modules;

import java.util.ArrayList;
import java.util.List;

public class ExpandableSetting extends Setting<Void> {
    private List<Setting> children = new ArrayList<>();
    private boolean expanded = false;

    public ExpandableSetting(String name, String description) {
        super(name, description, null);
    }

    public ExpandableSetting(String name, String description, Dependency dependency) {
        super(name, description, null, dependency, null);
    }

    @Override
    public String getType() { return "expandable"; }

    public List<Setting> getChildren() { return children; }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }

    public void addChild(Setting setting) {
        children.add(setting);
    }

    @Override
    public String getValueString() { return expanded ? "\u25BC" : "\u25B6"; }
}
