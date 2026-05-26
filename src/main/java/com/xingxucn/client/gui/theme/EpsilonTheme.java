package com.xingxucn.client.gui.theme;

import net.minecraft.util.math.MathHelper;

import java.awt.*;
import java.lang.reflect.Field;

/**
 * Epsilon主题的简化移植版本，适配DrawContext渲染方式。
 * 支持通过 ThemeManager 动态切换配色方案。
 */
public class EpsilonTheme {

    // 表面色
    public static Color SURFACE = new Color(20, 18, 24, 238);
    public static Color SURFACE_DIM = new Color(15, 13, 19, 232);
    public static Color SURFACE_CONTAINER_LOW = new Color(29, 27, 32, 240);
    public static Color SURFACE_CONTAINER = new Color(33, 31, 38, 244);
    public static Color SURFACE_CONTAINER_HIGH = new Color(43, 41, 48, 248);
    public static Color SURFACE_CONTAINER_HIGHEST = new Color(54, 52, 59, 252);

    // 轮廓色
    public static Color OUTLINE = new Color(147, 143, 153, 180);
    public static Color OUTLINE_SOFT = new Color(147, 143, 153, 96);

    // 主色
    public static Color PRIMARY = new Color(208, 188, 255);
    public static Color ON_PRIMARY = new Color(56, 30, 114);
    public static Color PRIMARY_CONTAINER = new Color(79, 55, 139, 236);
    public static Color ON_PRIMARY_CONTAINER = new Color(234, 221, 255);

    // 次要色
    public static Color SECONDARY = new Color(204, 194, 220);
    public static Color ON_SECONDARY = new Color(51, 45, 65);
    public static Color SECONDARY_CONTAINER = new Color(74, 68, 88, 236);
    public static Color ON_SECONDARY_CONTAINER = new Color(232, 222, 248);

    // 文本色
    public static Color TEXT_PRIMARY = new Color(230, 224, 233);
    public static Color TEXT_SECONDARY = new Color(202, 196, 208);
    public static Color TEXT_MUTED = new Color(147, 143, 153);

    // 功能色
    public static Color SUCCESS = new Color(204, 194, 220);
    public static Color ERROR = new Color(242, 184, 181);
    public static Color SHADOW = new Color(0, 0, 0, 56);

    // 圆角常量
    public static final int PANEL_RADIUS = 17;
    public static final int SECTION_RADIUS = 13;
    public static final int CARD_RADIUS = 9;
    public static final int CHIP_RADIUS = 999;

    // 间距常量
    public static final float OUTER_PADDING = 5.0f;
    public static final float SECTION_GAP = 3.0f;
    public static final float INNER_PADDING = 5.0f;
    public static final float ROW_GAP = 3.0f;
    public static final float PANEL_TITLE_INSET = 6.0f;
    public static final float PANEL_VIEWPORT_INSET = 3.0f;
    public static final float ROW_CONTENT_INSET = 5.0f;
    public static final float ROW_TRAILING_INSET = 5.0f;

    // 控件尺寸
    public static final float CONTROL_HEIGHT = 18.0f;
    public static final float CONTROL_RADIUS = 7.0f;
    public static final float COMPACT_CHIP_HEIGHT = 16.0f;
    public static final float SWITCH_WIDTH = 30.0f;
    public static final float SWITCH_HEIGHT = 16.0f;
    public static final float ROW_HEIGHT = 34.0f;

    // 默认主题颜色（暗紫）
    private static final Color DEFAULT_SURFACE = new Color(20, 18, 24, 238);
    private static final Color DEFAULT_SURFACE_DIM = new Color(15, 13, 19, 232);
    private static final Color DEFAULT_SURFACE_CONTAINER_LOW = new Color(29, 27, 32, 240);
    private static final Color DEFAULT_SURFACE_CONTAINER = new Color(33, 31, 38, 244);
    private static final Color DEFAULT_SURFACE_CONTAINER_HIGH = new Color(43, 41, 48, 248);
    private static final Color DEFAULT_SURFACE_CONTAINER_HIGHEST = new Color(54, 52, 59, 252);
    private static final Color DEFAULT_OUTLINE = new Color(147, 143, 153, 180);
    private static final Color DEFAULT_OUTLINE_SOFT = new Color(147, 143, 153, 96);
    private static final Color DEFAULT_PRIMARY = new Color(208, 188, 255);
    private static final Color DEFAULT_ON_PRIMARY = new Color(56, 30, 114);
    private static final Color DEFAULT_PRIMARY_CONTAINER = new Color(79, 55, 139, 236);
    private static final Color DEFAULT_ON_PRIMARY_CONTAINER = new Color(234, 221, 255);
    private static final Color DEFAULT_SECONDARY = new Color(204, 194, 220);
    private static final Color DEFAULT_ON_SECONDARY = new Color(51, 45, 65);
    private static final Color DEFAULT_SECONDARY_CONTAINER = new Color(74, 68, 88, 236);
    private static final Color DEFAULT_ON_SECONDARY_CONTAINER = new Color(232, 222, 248);
    private static final Color DEFAULT_TEXT_PRIMARY = new Color(230, 224, 233);
    private static final Color DEFAULT_TEXT_SECONDARY = new Color(202, 196, 208);
    private static final Color DEFAULT_TEXT_MUTED = new Color(147, 143, 153);
    private static final Color DEFAULT_SUCCESS = new Color(204, 194, 220);
    private static final Color DEFAULT_ERROR = new Color(242, 184, 181);
    private static final Color DEFAULT_SHADOW = new Color(0, 0, 0, 56);

    private EpsilonTheme() {}

    /**
     * 设置当前主题（通过 ThemeManager 调用）
     * 使用反射更新静态字段，确保所有组件立即生效
     */
    public static void setCurrentTheme(ThemeManager.Theme theme) {
        if (theme == null) return;

        try {
            // 获取所有需要更新的字段
            Field[] fields = EpsilonTheme.class.getDeclaredFields();

            for (Field field : fields) {
                if (field.getType() == Color.class) {
                    String fieldName = field.getName();
                    Color newColor = null;

                    // 根据字段名获取对应的新颜色
                    switch (fieldName) {
                        case "SURFACE" -> newColor = theme.SURFACE;
                        case "SURFACE_DIM" -> newColor = theme.SURFACE_DIM;
                        case "SURFACE_CONTAINER_LOW" -> newColor = theme.SURFACE_CONTAINER_LOW;
                        case "SURFACE_CONTAINER" -> newColor = theme.SURFACE_CONTAINER;
                        case "SURFACE_CONTAINER_HIGH" -> newColor = theme.SURFACE_CONTAINER_HIGH;
                        case "SURFACE_CONTAINER_HIGHEST" -> newColor = theme.SURFACE_CONTAINER_HIGHEST;
                        case "OUTLINE" -> newColor = theme.OUTLINE;
                        case "OUTLINE_SOFT" -> newColor = theme.OUTLINE_SOFT;
                        case "PRIMARY" -> newColor = theme.PRIMARY;
                        case "ON_PRIMARY" -> newColor = theme.ON_PRIMARY;
                        case "PRIMARY_CONTAINER" -> newColor = theme.PRIMARY_CONTAINER;
                        case "ON_PRIMARY_CONTAINER" -> newColor = theme.ON_PRIMARY_CONTAINER;
                        case "SECONDARY" -> newColor = theme.SECONDARY;
                        case "ON_SECONDARY" -> newColor = theme.ON_SECONDARY;
                        case "SECONDARY_CONTAINER" -> newColor = theme.SECONDARY_CONTAINER;
                        case "ON_SECONDARY_CONTAINER" -> newColor = theme.ON_SECONDARY_CONTAINER;
                        case "TEXT_PRIMARY" -> newColor = theme.TEXT_PRIMARY;
                        case "TEXT_SECONDARY" -> newColor = theme.TEXT_SECONDARY;
                        case "TEXT_MUTED" -> newColor = theme.TEXT_MUTED;
                        case "SUCCESS" -> newColor = theme.SUCCESS;
                        case "ERROR" -> newColor = theme.ERROR;
                    }

                    if (newColor != null) {
                        field.setAccessible(true);
                        field.set(null, newColor);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[EpsilonTheme] Failed to set theme: " + e.getMessage());
        }
    }

    /**
     * 重置为默认主题（暗紫）
     */
    public static void resetToDefault() {
        try {
            SURFACE = DEFAULT_SURFACE;
            SURFACE_DIM = DEFAULT_SURFACE_DIM;
            SURFACE_CONTAINER_LOW = DEFAULT_SURFACE_CONTAINER_LOW;
            SURFACE_CONTAINER = DEFAULT_SURFACE_CONTAINER;
            SURFACE_CONTAINER_HIGH = DEFAULT_SURFACE_CONTAINER_HIGH;
            SURFACE_CONTAINER_HIGHEST = DEFAULT_SURFACE_CONTAINER_HIGHEST;
            OUTLINE = DEFAULT_OUTLINE;
            OUTLINE_SOFT = DEFAULT_OUTLINE_SOFT;
            PRIMARY = DEFAULT_PRIMARY;
            ON_PRIMARY = DEFAULT_ON_PRIMARY;
            PRIMARY_CONTAINER = DEFAULT_PRIMARY_CONTAINER;
            ON_PRIMARY_CONTAINER = DEFAULT_ON_PRIMARY_CONTAINER;
            SECONDARY = DEFAULT_SECONDARY;
            ON_SECONDARY = DEFAULT_ON_SECONDARY;
            SECONDARY_CONTAINER = DEFAULT_SECONDARY_CONTAINER;
            ON_SECONDARY_CONTAINER = DEFAULT_ON_SECONDARY_CONTAINER;
            TEXT_PRIMARY = DEFAULT_TEXT_PRIMARY;
            TEXT_SECONDARY = DEFAULT_TEXT_SECONDARY;
            TEXT_MUTED = DEFAULT_TEXT_MUTED;
            SUCCESS = DEFAULT_SUCCESS;
            ERROR = DEFAULT_ERROR;
            SHADOW = DEFAULT_SHADOW;
        } catch (Exception e) {
            System.err.println("[EpsilonTheme] Failed to reset to default: " + e.getMessage());
        }
    }

    public static Color withAlpha(Color color, int alpha) {
        int clampedAlpha = MathHelper.clamp(alpha, 0, 255);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), clampedAlpha);
    }

    public static Color lerp(Color start, Color end, float delta) {
        float t = MathHelper.clamp(delta, 0.0f, 1.0f);
        int r = (int) (start.getRed() + (end.getRed() - start.getRed()) * t);
        int g = (int) (start.getGreen() + (end.getGreen() - start.getGreen()) * t);
        int b = (int) (start.getBlue() + (end.getBlue() - start.getBlue()) * t);
        int a = (int) (start.getAlpha() + (end.getAlpha() - start.getAlpha()) * t);
        return new Color(r, g, b, a);
    }

    public static Color rowSurface(float hoverProgress) {
        return lerp(SURFACE_CONTAINER, SURFACE_CONTAINER_HIGH, hoverProgress);
    }

    public static Color filledFieldSurface(boolean focused, float hoverProgress) {
        if (focused) {
            return lerp(SURFACE_CONTAINER_HIGH, PRIMARY_CONTAINER, 0.42f);
        }
        return lerp(SURFACE_CONTAINER_LOW, SURFACE_CONTAINER_HIGHEST, MathHelper.clamp(hoverProgress * 0.85f, 0.0f, 1.0f));
    }

    public static Color stateLayer(Color color, float progress, int maxAlpha) {
        return withAlpha(color, (int) (MathHelper.clamp(progress, 0.0f, 1.0f) * MathHelper.clamp(maxAlpha, 0, 255)));
    }
}