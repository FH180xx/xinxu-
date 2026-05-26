package com.xingxucn.client.modules;

import java.util.*;
import java.util.function.Consumer;

/**
 * 模块设置基类 - 参考Epsilon设置系统设计
 * 支持依赖可见性、默认值、重置、回调等功能
 */
public abstract class Setting<V> {
    protected String name;
    protected String description;
    protected V value;
    protected V defaultValue;
    protected boolean visible = true;
    protected Dependency dependency;
    protected Consumer<V> onChanged;

    public Setting(String name, String description, V defaultValue) {
        this(name, description, defaultValue, null, null);
    }

    public Setting(String name, String description, V defaultValue, Dependency dependency, Consumer<V> onChanged) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
        this.dependency = dependency;
        this.onChanged = onChanged;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }

    public V getValue() { return value; }

    public void setValue(V value) {
        this.value = value;
        if (this.onChanged != null) {
            this.onChanged.accept(value);
        }
    }

    public V getDefaultValue() { return defaultValue; }

    /**
     * 重置为默认值
     */
    public void reset() {
        this.value = this.defaultValue;
    }

    /**
     * 检查是否满足依赖条件（用于UI可见性控制）
     */
    public boolean isAvailable() {
        if (dependency == null) return true;
        return dependency.check();
    }

    public boolean isVisible() {
        return visible && isAvailable();
    }

    public void setVisible(boolean visible) { this.visible = visible; }

    public Dependency getDependency() { return dependency; }

    public Consumer<V> getOnChanged() { return onChanged; }

    public abstract String getType();
    public abstract String getValueString();

    /**
     * 依赖检查接口 - 参考Epsilon Dependency设计
     */
    @FunctionalInterface
    public interface Dependency {
        boolean check();
    }
}
