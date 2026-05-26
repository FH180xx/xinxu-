package com.xingxucn.standalone.core;

import java.io.Serializable;

public class Feature implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private String category;
    private boolean enabled;
    private String description;

    public Feature(String id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.enabled = false;
        this.description = "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    @Override
    public String toString() {
        return name + " [" + (enabled ? "开" : "关") + "]";
    }
}
