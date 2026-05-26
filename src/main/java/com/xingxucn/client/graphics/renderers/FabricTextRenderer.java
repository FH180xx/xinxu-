package com.xingxucn.client.graphics.renderers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.awt.*;

/**
 * 文本渲染器 - Fabric版本
 */
public class FabricTextRenderer {

    private static final TextRenderer mcTextRenderer = MinecraftClient.getInstance().textRenderer;

    /**
     * 绘制文本
     */
    public static void drawText(DrawContext ctx, String text, float x, float y, Color color) {
        drawText(ctx, text, x, y, color, false);
    }

    /**
     * 绘制带阴影的文本
     */
    public static void drawText(DrawContext ctx, String text, float x, float y, Color color, boolean shadow) {
        ctx.drawText(mcTextRenderer, text, (int) x, (int) y, color.getRGB(), shadow);
    }

    /**
     * 绘制居中文本
     */
    public static void drawCenteredText(DrawContext ctx, String text, float centerX, float y, Color color) {
        drawCenteredText(ctx, text, centerX, y, color, false);
    }

    /**
     * 绘制居中文本（带阴影）
     */
    public static void drawCenteredText(DrawContext ctx, String text, float centerX, float y, Color color, boolean shadow) {
        int width = getWidth(text);
        float x = centerX - width / 2f;
        drawText(ctx, text, x, y, color, shadow);
    }

    /**
     * 绘制右对齐文本
     */
    public static void drawRightAlignedText(DrawContext ctx, String text, float rightX, float y, Color color) {
        drawRightAlignedText(ctx, text, rightX, y, color, false);
    }

    /**
     * 绘制右对齐文本（带阴影）
     */
    public static void drawRightAlignedText(DrawContext ctx, String text, float rightX, float y, Color color, boolean shadow) {
        int width = getWidth(text);
        float x = rightX - width;
        drawText(ctx, text, x, y, color, shadow);
    }

    /**
     * 获取文本宽度
     */
    public static int getWidth(String text) {
        return mcTextRenderer.getWidth(text);
    }

    /**
     * 获取文本高度
     */
    public static int getHeight() {
        return mcTextRenderer.fontHeight;
    }

    /**
     * 获取行高
     */
    public static int getLineHeight() {
        return mcTextRenderer.fontHeight + 2;
    }

    /**
     * 绘制多行文本
     */
    public static void drawMultilineText(DrawContext ctx, String[] lines, float x, float y, Color color, boolean shadow) {
        for (int i = 0; i < lines.length; i++) {
            drawText(ctx, lines[i], x, y + i * getLineHeight(), color, shadow);
        }
    }

    /**
     * 截断文本以适应宽度
     */
    public static String truncateText(String text, int maxWidth) {
        if (getWidth(text) <= maxWidth) {
            return text;
        }

        String truncated = text;
        while (getWidth(truncated + "...") > maxWidth && truncated.length() > 0) {
            truncated = truncated.substring(0, truncated.length() - 1);
        }

        return truncated + "...";
    }
}
