package com.xingxucn.client.gui.render;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import com.xingxucn.client.gui.theme.EpsilonTheme;

import java.awt.*;

/**
 * 使用DrawContext实现的基础GUI渲染工具类。
 */
public class GuiRender {

    private static final int SUPERSAMPLE = 4;

    /**
     * 绘制填充矩形
     */
    public static void drawRect(DrawContext ctx, float x, float y, float width, float height, Color color) {
        ctx.fill((int) x, (int) y, (int) (x + width), (int) (y + height), color.getRGB());
    }

    /**
     * 绘制垂直渐变矩形
     */
    public static void drawVerticalGradient(DrawContext ctx, float x, float y, float width, float height, Color top, Color bottom) {
        int steps = Math.max(1, (int) height / 2);
        float stepH = height / steps;
        for (int i = 0; i < steps; i++) {
            float t = i / (float) steps;
            int r = (int) (top.getRed() + (bottom.getRed() - top.getRed()) * t);
            int g = (int) (top.getGreen() + (bottom.getGreen() - top.getGreen()) * t);
            int b = (int) (top.getBlue() + (bottom.getBlue() - top.getBlue()) * t);
            int a = (int) (top.getAlpha() + (bottom.getAlpha() - top.getAlpha()) * t);
            ctx.fill((int) x, (int) (y + i * stepH), (int) (x + width), (int) (y + (i + 1) * stepH + 1),
                    new Color(r, g, b, a).getRGB());
        }
    }

    /**
     * 绘制水平渐变矩形
     */
    public static void drawHorizontalGradient(DrawContext ctx, float x, float y, float width, float height, Color left, Color right) {
        int steps = Math.max(1, (int) width / 2);
        float stepW = width / steps;
        for (int i = 0; i < steps; i++) {
            float t = i / (float) steps;
            int r = (int) (left.getRed() + (right.getRed() - left.getRed()) * t);
            int g = (int) (left.getGreen() + (right.getGreen() - left.getGreen()) * t);
            int b = (int) (left.getBlue() + (right.getBlue() - left.getBlue()) * t);
            int a = (int) (left.getAlpha() + (right.getAlpha() - left.getAlpha()) * t);
            ctx.fill((int) (x + i * stepW), (int) y, (int) (x + (i + 1) * stepW + 1), (int) (y + height),
                    new Color(r, g, b, a).getRGB());
        }
    }

    /**
     * 绘制圆角矩形（外凸圆角，使用超采样抗锯齿）
     */
    public static void drawRoundRect(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        int r = Math.min(Math.max(0, (int) radius), Math.min((int) width, (int) height) / 2);
        int x1 = (int) x;
        int y1 = (int) y;
        int x2 = (int) (x + width);
        int y2 = (int) (y + height);

        if (r <= 0) {
            ctx.fill(x1, y1, x2, y2, color.getRGB());
            return;
        }

        // 中间区域（不含四个角的区域）
        // 中间竖条
        ctx.fill(x1 + r, y1, x2 - r, y2, color.getRGB());
        // 左右两侧
        ctx.fill(x1, y1 + r, x1 + r, y2 - r, color.getRGB());
        ctx.fill(x2 - r, y1 + r, x2, y2 - r, color.getRGB());

        // 四个圆角 - 直接传入圆角区域和圆心
        // 左上角: 区域 (x1, y1) -> (x1+r, y1+r), 圆心 (x1+r, y1+r)
        drawCornerArc(ctx, x1, y1, x1 + r, y1 + r, r, color);
        // 右上角: 区域 (x2-r, y1) -> (x2, y1+r), 圆心 (x2-r, y1+r)
        drawCornerArc(ctx, x2 - r, y1, x2 - r, y1 + r, r, color);
        // 左下角: 区域 (x1, y2-r) -> (x1+r, y2), 圆心 (x1+r, y2-r)
        drawCornerArc(ctx, x1, y2 - r, x1 + r, y2 - r, r, color);
        // 右下角: 区域 (x2-r, y2-r) -> (x2, y2), 圆心 (x2-r, y2-r)
        drawCornerArc(ctx, x2 - r, y2 - r, x2 - r, y2 - r, r, color);
    }

    /**
     * 绘制单个圆角弧线
     * @param ctx 绘制上下文
     * @param regionX 圆角区域左上X
     * @param regionY 圆角区域左上Y
     * @param centerX 圆心X
     * @param centerY 圆心Y
     * @param radius 半径
     * @param color 颜色
     */
    private static void drawCornerArc(DrawContext ctx, int regionX, int regionY, float centerX, float centerY, int radius, Color color) {
        int samples = SUPERSAMPLE * SUPERSAMPLE;
        float r2 = (float) radius * radius;
        int a = (color.getRGB() >> 24) & 0xFF;
        int rgb = color.getRGB() & 0xFFFFFF;

        for (int py = 0; py < radius; py++) {
            for (int px = 0; px < radius; px++) {
                int count = 0;
                for (int sy = 0; sy < SUPERSAMPLE; sy++) {
                    for (int sx = 0; sx < SUPERSAMPLE; sx++) {
                        float sx2 = regionX + px + (sx + 0.5f) / SUPERSAMPLE;
                        float sy2 = regionY + py + (sy + 0.5f) / SUPERSAMPLE;
                        float dx = sx2 - centerX;
                        float dy = sy2 - centerY;
                        if (dx * dx + dy * dy <= r2) {
                            count++;
                        }
                    }
                }

                int screenX = regionX + px;
                int screenY = regionY + py;

                if (count >= samples - 1) {
                    ctx.fill(screenX, screenY, screenX + 1, screenY + 1, color.getRGB());
                } else if (count > 0) {
                    int newAlpha = (a * count + samples / 2) / samples;
                    ctx.fill(screenX, screenY, screenX + 1, screenY + 1, (newAlpha << 24) | rgb);
                }
            }
        }
    }

    /**
     * 绘制文本（直接绘制，不使用矩阵变换）
     */
    public static void drawText(DrawContext ctx, TextRenderer textRenderer, String text, int x, int y, Color color) {
        ctx.drawText(textRenderer, text, x, y, color.getRGB(), false);
    }

    /**
     * 获取文本宽度
     */
    public static int getTextWidth(TextRenderer textRenderer, String text) {
        return textRenderer.getWidth(text);
    }

    /**
     * 获取文本高度
     */
    public static int getTextHeight(TextRenderer textRenderer) {
        return textRenderer.fontHeight;
    }

    /**
     * 绘制开关（Toggle Switch）
     */
    public static void drawSwitch(DrawContext ctx, float x, float y, float width, float height, float toggleProgress, float hoverProgress) {
        Color trackOn = new Color(76, 175, 80, 255);
        Color track = EpsilonTheme.lerp(EpsilonTheme.SURFACE_CONTAINER_HIGHEST, trackOn, toggleProgress);
        Color knob = EpsilonTheme.lerp(EpsilonTheme.OUTLINE, Color.WHITE, toggleProgress);

        float knobSize = 8.0f + 3.0f * toggleProgress;
        float knobTravel = width - 10.0f - knobSize;
        float knobX = x + 5.0f + knobTravel * toggleProgress;
        float knobY = y + (height - knobSize) / 2.0f;

        drawRoundRect(ctx, x, y, width, height, height / 2.0f, track);

        // hover光晕
        if (hoverProgress > 0.02f) {
            float haloSize = 16.0f;
            float haloX = knobX + knobSize / 2.0f - haloSize / 2.0f;
            float haloY = y + height / 2.0f - haloSize / 2.0f;
            drawRoundRect(ctx, haloX, haloY, haloSize, haloSize, haloSize / 2.0f,
                    EpsilonTheme.stateLayer(EpsilonTheme.TEXT_PRIMARY, hoverProgress, 18));
        }

        drawRoundRect(ctx, knobX, knobY, knobSize, knobSize, knobSize / 2.0f, knob);
    }

    /**
     * 绘制仅顶部有圆角的矩形（底部直角）
     */
    public static void drawRoundRectTopOnly(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        int r = Math.min(Math.max(0, (int) radius), Math.min((int) width, (int) height) / 2);
        int x1 = (int) x;
        int y1 = (int) y;
        int x2 = (int) (x + width);
        int y2 = (int) (y + height);

        if (r <= 0) {
            ctx.fill(x1, y1, x2, y2, color.getRGB());
            return;
        }

        // 中间区域
        ctx.fill(x1 + r, y1, x2 - r, y2, color.getRGB());
        // 左右两侧
        ctx.fill(x1, y1 + r, x1 + r, y2, color.getRGB());
        ctx.fill(x2 - r, y1 + r, x2, y2, color.getRGB());

        // 顶部圆角（底部不画圆角）
        drawCornerArc(ctx, x1, y1, x1 + r, y1 + r, r, color);
        drawCornerArc(ctx, x2 - r, y1, x2 - r, y1 + r, r, color);
    }
}
