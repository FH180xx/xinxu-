package com.xingxucn.client.gui.theme;

import net.minecraft.util.math.MathHelper;

import java.awt.*;

/**
 * Epsilon主题的简化移植版本，适配DrawContext渲染方式。
 */
public class EpsilonTheme {

    // 表面色
    public static final Color SURFACE = new Color(20, 18, 24, 238);
    public static final Color SURFACE_DIM = new Color(15, 13, 19, 232);
    public static final Color SURFACE_CONTAINER_LOW = new Color(29, 27, 32, 240);
    public static final Color SURFACE_CONTAINER = new Color(33, 31, 38, 244);
    public static final Color SURFACE_CONTAINER_HIGH = new Color(43, 41, 48, 248);
    public static final Color SURFACE_CONTAINER_HIGHEST = new Color(54, 52, 59, 252);

    // 轮廓色
    public static final Color OUTLINE = new Color(147, 143, 153, 180);
    public static final Color OUTLINE_SOFT = new Color(147, 143, 153, 96);

    // 主色
    public static final Color PRIMARY = new Color(208, 188, 255);
    public static final Color ON_PRIMARY = new Color(56, 30, 114);
    public static final Color PRIMARY_CONTAINER = new Color(79, 55, 139, 236);
    public static final Color ON_PRIMARY_CONTAINER = new Color(234, 221, 255);

    // 次要色
    public static final Color SECONDARY = new Color(204, 194, 220);
    public static final Color ON_SECONDARY = new Color(51, 45, 65);
    public static final Color SECONDARY_CONTAINER = new Color(74, 68, 88, 236);
    public static final Color ON_SECONDARY_CONTAINER = new Color(232, 222, 248);

    // 文本色
    public static final Color TEXT_PRIMARY = new Color(230, 224, 233);
    public static final Color TEXT_SECONDARY = new Color(202, 196, 208);
    public static final Color TEXT_MUTED = new Color(147, 143, 153);

    // 功能色
    public static final Color SUCCESS = new Color(204, 194, 220);
    public static final Color ERROR = new Color(242, 184, 181);
    public static final Color SHADOW = new Color(0, 0, 0, 56);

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

    private EpsilonTheme() {}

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
