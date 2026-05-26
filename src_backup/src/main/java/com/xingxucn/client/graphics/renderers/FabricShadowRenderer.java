package com.xingxucn.client.graphics.renderers;

import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 阴影渲染器 - Fabric版本
 * 使用多层半透明绘制模拟阴影效果
 */
public class FabricShadowRenderer {

    /**
     * 绘制阴影
     */
    public static void drawShadow(DrawContext ctx, float x, float y, float width, float height, 
                                   float radius, float blurRadius, Color shadowColor) {
        drawShadow(ctx, x, y, width, height, radius, radius, radius, radius, blurRadius, shadowColor);
    }

    /**
     * 绘制四角不同半径的阴影
     */
    public static void drawShadow(DrawContext ctx, float x, float y, float width, float height,
                                   float rTL, float rTR, float rBR, float rBL, 
                                   float blurRadius, Color shadowColor) {
        int layers = Math.max(1, (int) blurRadius / 2);
        
        for (int i = layers; i >= 1; i--) {
            float offset = i * 1.5f;
            float alpha = shadowColor.getAlpha() * (1f - (float) i / (layers + 1));
            Color layerColor = new Color(
                    shadowColor.getRed(),
                    shadowColor.getGreen(),
                    shadowColor.getBlue(),
                    (int) Math.max(0, Math.min(255, alpha))
            );

            SdfRoundRectRenderer.drawSdfRoundRect(
                    ctx,
                    x - offset, y - offset + offset * 0.5f,
                    width, height,
                    rTL, rTR, rBR, rBL,
                    layerColor
            );
        }
    }

    /**
     * 绘制柔和阴影（更高质量）
     */
    public static void drawSoftShadow(DrawContext ctx, float x, float y, float width, float height,
                                       float radius, float blurRadius, Color shadowColor) {
        int layers = Math.max(2, (int) blurRadius);
        
        for (int i = layers; i >= 1; i--) {
            float offset = i * 1.0f;
            float alphaFactor = 1f - (float) i / layers;
            alphaFactor = alphaFactor * alphaFactor;
            
            float alpha = shadowColor.getAlpha() * alphaFactor * 0.5f;
            Color layerColor = new Color(
                    shadowColor.getRed(),
                    shadowColor.getGreen(),
                    shadowColor.getBlue(),
                    (int) Math.max(0, Math.min(255, alpha))
            );

            SdfRoundRectRenderer.drawSdfRoundRect(
                    ctx,
                    x - offset, y - offset + offset * 0.5f,
                    width + offset * 2, height + offset * 2,
                    radius + offset * 0.5f,
                    layerColor
            );
        }
    }
}
