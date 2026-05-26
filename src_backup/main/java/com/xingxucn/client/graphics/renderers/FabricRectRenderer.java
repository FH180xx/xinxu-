package com.xingxucn.client.graphics.renderers;

import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 矩形渲染器 - Fabric版本
 */
public class FabricRectRenderer {

    /**
     * 绘制矩形
     */
    public static void drawRect(DrawContext ctx, float x, float y, float width, float height, Color color) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int wi = (int) Math.ceil(width);
        int hi = (int) Math.ceil(height);

        ctx.fill(xi, yi, xi + wi, yi + hi, color.getRGB());
    }

    /**
     * 绘制垂直渐变矩形
     */
    public static void drawVerticalGradient(DrawContext ctx, float x, float y, float width, float height, 
                                             Color topColor, Color bottomColor) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int wi = (int) Math.ceil(width);
        int hi = (int) Math.ceil(height);

        int steps = Math.max(1, hi / 4);
        int stripHeight = Math.max(1, hi / steps);

        for (int i = 0; i < steps; i++) {
            int stripY = yi + i * stripHeight;
            if (stripY >= yi + hi) break;

            int nextStripY = Math.min(stripY + stripHeight, yi + hi);
            if (nextStripY - stripY <= 0) continue;

            float t = (float) i / steps;
            int r = (int) (topColor.getRed() * (1 - t) + bottomColor.getRed() * t);
            int g = (int) (topColor.getGreen() * (1 - t) + bottomColor.getGreen() * t);
            int b = (int) (topColor.getBlue() * (1 - t) + bottomColor.getBlue() * t);
            int a = (int) (topColor.getAlpha() * (1 - t) + bottomColor.getAlpha() * t);
            Color stripColor = new Color(r, g, b, a);

            ctx.fill(xi, stripY, xi + wi, nextStripY, stripColor.getRGB());
        }
    }

    /**
     * 绘制水平渐变矩形
     */
    public static void drawHorizontalGradient(DrawContext ctx, float x, float y, float width, float height, 
                                               Color leftColor, Color rightColor) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int wi = (int) Math.ceil(width);
        int hi = (int) Math.ceil(height);

        int steps = Math.max(1, wi / 4);
        int stripWidth = Math.max(1, wi / steps);

        for (int i = 0; i < steps; i++) {
            int stripX = xi + i * stripWidth;
            if (stripX >= xi + wi) break;

            int nextStripX = Math.min(stripX + stripWidth, xi + wi);
            if (nextStripX - stripX <= 0) continue;

            float t = (float) i / steps;
            int r = (int) (leftColor.getRed() * (1 - t) + rightColor.getRed() * t);
            int g = (int) (leftColor.getGreen() * (1 - t) + rightColor.getGreen() * t);
            int b = (int) (leftColor.getBlue() * (1 - t) + rightColor.getBlue() * t);
            int a = (int) (leftColor.getAlpha() * (1 - t) + rightColor.getAlpha() * t);
            Color stripColor = new Color(r, g, b, a);

            ctx.fill(stripX, yi, nextStripX, yi + hi, stripColor.getRGB());
        }
    }
}
