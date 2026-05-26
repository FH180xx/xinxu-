package com.xingxucn.client.graphics.renderers;

import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 高性能SDF圆角矩形渲染器 - Fabric版本
 * 使用像素级SDF算法实现平滑抗锯齿圆角
 */
public class SdfRoundRectRenderer {

    private static final int AA_RADIUS = 1;

    /**
     * 绘制SDF圆角矩形
     */
    public static void drawSdfRoundRect(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        drawSdfRoundRect(ctx, x, y, width, height, radius, radius, radius, radius, color);
    }

    /**
     * 绘制四角不同半径的SDF圆角矩形
     */
    public static void drawSdfRoundRect(DrawContext ctx, float x, float y, float width, float height, 
                                         float rTL, float rTR, float rBR, float rBL, Color color) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int wi = (int) Math.ceil(width);
        int hi = (int) Math.ceil(height);

        int riTL = (int) Math.min(rTL, Math.min(width, height) / 2);
        int riTR = (int) Math.min(rTR, Math.min(width, height) / 2);
        int riBR = (int) Math.min(rBR, Math.min(width, height) / 2);
        int riBL = (int) Math.min(rBL, Math.min(width, height) / 2);

        int maxR = Math.max(Math.max(riTL, riTR), Math.max(riBR, riBL));

        if (maxR <= 0) {
            ctx.fill(xi, yi, xi + wi, yi + hi, color.getRGB());
            return;
        }

        ctx.fill(xi + maxR, yi, xi + wi - maxR, yi + hi, color.getRGB());
        ctx.fill(xi, yi + maxR, xi + wi, yi + hi - maxR, color.getRGB());

        drawSolidCorner(ctx, xi + riTL, yi + riTL, riTL - AA_RADIUS, color, 0);
        drawSolidCorner(ctx, xi + wi - riTR, yi + riTR, riTR - AA_RADIUS, color, 1);
        drawSolidCorner(ctx, xi + riBL, yi + hi - riBL, riBL - AA_RADIUS, color, 2);
        drawSolidCorner(ctx, xi + wi - riBR, yi + hi - riBR, riBR - AA_RADIUS, color, 3);

        drawSdfCorner(ctx, xi + riTL, yi + riTL, riTL, color, 0);
        drawSdfCorner(ctx, xi + wi - riTR, yi + riTR, riTR, color, 1);
        drawSdfCorner(ctx, xi + riBL, yi + hi - riBL, riBL, color, 2);
        drawSdfCorner(ctx, xi + wi - riBR, yi + hi - riBR, riBR, color, 3);
    }

    private static void drawSolidCorner(DrawContext ctx, int cx, int cy, int r, Color color, int quadrant) {
        if (r <= 0) return;
        int colorInt = color.getRGB();
        for (int dx = 0; dx <= r; dx++) {
            int dy = (int) Math.sqrt(r * r - dx * dx);
            switch (quadrant) {
                case 0 -> ctx.fill(cx - dx, cy - dy, cx, cy, colorInt);
                case 1 -> ctx.fill(cx, cy - dy, cx + dx, cy, colorInt);
                case 2 -> ctx.fill(cx - dx, cy, cx, cy + dy, colorInt);
                case 3 -> ctx.fill(cx, cy, cx + dx, cy + dy, colorInt);
            }
        }
    }

    private static void drawSdfCorner(DrawContext ctx, int cx, int cy, int radius, Color color, int quadrant) {
        int aa = AA_RADIUS;
        int colorInt = color.getRGB();
        float baseAlpha = ((colorInt >> 24) & 0xFF) / 255f;
        int rgb = colorInt & 0xFFFFFF;

        for (int dx = 0; dx <= radius + aa; dx++) {
            for (int dy = 0; dy <= radius + aa; dy++) {
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float sdf = dist - radius;
                if (sdf > aa) continue;

                float alpha;
                if (sdf < -aa) {
                    alpha = 1.0f;
                } else {
                    alpha = 1.0f - (sdf + aa) / (2f * aa);
                    alpha = Math.max(0f, Math.min(1f, alpha));
                }

                alpha *= baseAlpha;
                int alphaInt = (int) (alpha * 255);
                int pixelColor = (alphaInt << 24) | rgb;

                int px = cx, py = cy;
                switch (quadrant) {
                    case 0 -> { px -= dx; py -= dy; }
                    case 1 -> { px += dx; py -= dy; }
                    case 2 -> { px -= dx; py += dy; }
                    case 3 -> { px += dx; py += dy; }
                }

                ctx.fill(px, py, px + 1, py + 1, pixelColor);
            }
        }
    }

    /**
     * 绘制垂直渐变圆角矩形
     */
    public static void drawVerticalGradient(DrawContext ctx, float x, float y, float width, float height, 
                                             float radius, Color topColor, Color bottomColor) {
        drawVerticalGradient(ctx, x, y, width, height, radius, radius, radius, radius, topColor, bottomColor);
    }

    /**
     * 绘制垂直渐变圆角矩形（四角不同半径）
     */
    public static void drawVerticalGradient(DrawContext ctx, float x, float y, float width, float height,
                                             float rTL, float rTR, float rBR, float rBL,
                                             Color topColor, Color bottomColor) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int wi = (int) Math.ceil(width);
        int hi = (int) Math.ceil(height);

        int riTL = (int) Math.min(rTL, Math.min(width, height) / 2);
        int riTR = (int) Math.min(rTR, Math.min(width, height) / 2);
        int riBR = (int) Math.min(rBR, Math.min(width, height) / 2);
        int riBL = (int) Math.min(rBL, Math.min(width, height) / 2);

        int maxR = Math.max(Math.max(riTL, riTR), Math.max(riBR, riBL));

        drawGradientBody(ctx, xi, yi, wi, hi, maxR, topColor, bottomColor);

        drawSolidCorner(ctx, xi + riTL, yi + riTL, riTL - AA_RADIUS, topColor, 0);
        drawSolidCorner(ctx, xi + wi - riTR, yi + riTR, riTR - AA_RADIUS, topColor, 1);
        drawSolidCorner(ctx, xi + riBL, yi + hi - riBL, riBL - AA_RADIUS, bottomColor, 2);
        drawSolidCorner(ctx, xi + wi - riBR, yi + hi - riBR, riBR - AA_RADIUS, bottomColor, 3);

        drawSdfCorner(ctx, xi + riTL, yi + riTL, riTL, topColor, 0);
        drawSdfCorner(ctx, xi + wi - riTR, yi + riTR, riTR, topColor, 1);
        drawSdfCorner(ctx, xi + riBL, yi + hi - riBL, riBL, bottomColor, 2);
        drawSdfCorner(ctx, xi + wi - riBR, yi + hi - riBR, riBR, bottomColor, 3);
    }

    private static void drawGradientBody(DrawContext ctx, int x, int y, int w, int h, 
                                          int maxR, Color topColor, Color bottomColor) {
        int steps = 20;
        int stripHeight = Math.max(1, h / steps);

        for (int i = 0; i < steps; i++) {
            int stripY = y + i * stripHeight;
            if (stripY >= y + h) break;

            int nextStripY = Math.min(stripY + stripHeight, y + h);
            if (nextStripY - stripY <= 0) continue;

            float t = (float) i / steps;
            int r = (int) (topColor.getRed() * (1 - t) + bottomColor.getRed() * t);
            int g = (int) (topColor.getGreen() * (1 - t) + bottomColor.getGreen() * t);
            int b = (int) (topColor.getBlue() * (1 - t) + bottomColor.getBlue() * t);
            int a = (int) (topColor.getAlpha() * (1 - t) + bottomColor.getAlpha() * t);
            Color stripColor = new Color(r, g, b, a);

            ctx.fill(x + maxR, stripY, x + w - maxR, nextStripY, stripColor.getRGB());
            ctx.fill(x, stripY, x + w, nextStripY, stripColor.getRGB());
        }
    }
}
