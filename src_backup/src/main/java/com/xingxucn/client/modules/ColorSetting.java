package com.xingxucn.client.modules;

import java.awt.Color;

/**
 * 颜色设置类 - 参考Epsilon ColorSetting设计
 * 支持RGBA颜色、透明度、依赖可见性
 */
public class ColorSetting extends Setting<Color> {
    private boolean allowAlpha;

    public ColorSetting(String name, String description, Color defaultValue) {
        this(name, description, defaultValue, true, null, null);
    }

    public ColorSetting(String name, String description, Color defaultValue, boolean allowAlpha, Dependency dependency, java.util.function.Consumer<Color> onChanged) {
        super(name, description, defaultValue, dependency, onChanged);
        this.allowAlpha = allowAlpha;
    }

    @Override
    public String getType() { return "color"; }

    @Override
    public String getValueString() {
        Color c = getValue();
        return String.format("#%02X%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
    }

    public boolean isAllowAlpha() {
        return allowAlpha;
    }
}
