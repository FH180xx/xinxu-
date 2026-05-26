package com.xingxucn.client.gui.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import com.xingxucn.client.gui.theme.EpsilonTheme;

import java.awt.*;

/**
 * 使用DrawContext实现的基础GUI渲染工具类。
 * 优化版本：圆角矩形使用快速分段绘制，不再使用超采样抗锯齿
 */
public class GuiRender {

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
     * 绘制圆角矩形 - 优化版本
     * 使用分段近似圆角，避免超采样计算
     */
    public static void drawRoundRect(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        int r = Math.min(Math.max(0, (int) Math.min(radius, Math.min(width, height) / 2.0f)), 8);
        int x1 = (int) x;
        int y1 = (int) y;
        int x2 = (int) (x + width);
        int y2 = (int) (y + height);
        int rgb = color.getRGB();

        if (r <= 0) {
            ctx.fill(x1, y1, x2, y2, rgb);
            return;
        }

        // 中间区域（不含四个角）
        // 中间矩形
        ctx.fill(x1 + r, y1, x2 - r, y2, rgb);
        // 左侧矩形
        ctx.fill(x1, y1 + r, x1 + r, y2 - r, rgb);
        // 右侧矩形
        ctx.fill(x2 - r, y1 + r, x2, y2 - r, rgb);

        // 四个圆角 - 使用快速分段绘制
        drawFastCorner(ctx, x1, y1, r, true, true, rgb);   // 左上
        drawFastCorner(ctx, x2 - r, y1, r, false, true, rgb);  // 右上
        drawFastCorner(ctx, x1, y2 - r, r, true, false, rgb);  // 左下
        drawFastCorner(ctx, x2 - r, y2 - r, r, false, false, rgb); // 右下
    }

    /**
     * 快速绘制圆角 - 使用简单的像素距离判断
     * 不使用超采样，直接检查像素中心是否在圆内
     */
    private static void drawFastCorner(DrawContext ctx, int cornerX, int cornerY, int radius,
                                        boolean left, boolean top, int color) {
        int r2 = radius * radius;

        // 圆心位置
        int centerX = left ? cornerX + radius : cornerX;
        int centerY = top ? cornerY + radius : cornerY;

        // 遍历圆角区域
        int startX = left ? cornerX : cornerX;
        int startY = top ? cornerY : cornerY;

        for (int py = 0; py < radius; py++) {
            for (int px = 0; px < radius; px++) {
                // 检查像素中心点
                int checkX = startX + px;
                int checkY = startY + py;

                float dx = checkX + 0.5f - centerX;
                float dy = checkY + 0.5f - centerY;
                float dist2 = dx * dx + dy * dy;

                if (dist2 <= r2) {
                    ctx.fill(checkX, checkY, checkX + 1, checkY + 1, color);
                }
            }
        }
    }

    /**
     * 绘制文本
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
        int r = Math.min(Math.max(0, (int) Math.min(radius, Math.min(width, height) / 2.0f)), 8);
        int x1 = (int) x;
        int y1 = (int) y;
        int x2 = (int) (x + width);
        int y2 = (int) (y + height);
        int rgb = color.getRGB();

        if (r <= 0) {
            ctx.fill(x1, y1, x2, y2, rgb);
            return;
        }

        // 中间区域
        ctx.fill(x1 + r, y1, x2 - r, y2, rgb);
        // 左右两侧
        ctx.fill(x1, y1 + r, x1 + r, y2, rgb);
        ctx.fill(x2 - r, y1 + r, x2, y2, rgb);

        // 顶部圆角
        drawFastCorner(ctx, x1, y1, r, true, true, rgb);
        drawFastCorner(ctx, x2 - r, y1, r, false, true, rgb);
    }
}