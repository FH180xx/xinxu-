package com.xingxucn.client.gui.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * 裁剪辅助类 - 使用DrawContext的enableScissor/disableScissor
 * 注意：1.21+ enableScissor 使用的是屏幕坐标，Y轴原点在顶部
 */
public class ScissorHelper {

    /**
     * 设置裁剪区域
     * @param x 屏幕X坐标
     * @param y 屏幕Y坐标（原点在顶部）
     * @param width 宽度
     * @param height 高度
     */
    public static void pushScissor(DrawContext ctx, float x, float y, float width, float height) {
        MinecraftClient client = MinecraftClient.getInstance();
        int scaleFactor = (int) client.getWindow().getScaleFactor();
        int windowHeight = client.getWindow().getScaledHeight();

        // enableScissor 接受屏幕缩放坐标，Y轴原点在顶部
        int x1 = (int) (x * scaleFactor);
        int y1 = (int) (y * scaleFactor);
        int x2 = (int) ((x + width) * scaleFactor);
        int y2 = (int) ((y + height) * scaleFactor);

        ctx.enableScissor(x1, y1, x2, y2);
    }

    /**
     * 弹出裁剪（恢复之前状态）
     */
    public static void popScissor(DrawContext ctx) {
        ctx.disableScissor();
    }
}
