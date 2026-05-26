package com.xingxucn.client.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;

public class PlayerHUD {

    private static final int CARD_W = 180;
    private static final int CARD_H = 52;
    private static final int CORNER_RADIUS = 8;
    private static final int AVATAR_SIZE = 34;
    private static final int PAD = 9;
    private static final int HEALTH_BAR_H = 7;
    private static final int BAR_RADIUS = 3;

    private static float animHealth = 20.0f;

    public static void render(DrawContext ctx, TextRenderer textRenderer) {
        if (textRenderer == null || ctx == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        PlayerEntity player = mc.player;
        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();

        // 平滑动画过渡
        animHealth += (currentHealth - animHealth) * 0.15f;

        float x = 4.0f;
        float y = 4.0f;

        // 背景卡片
        int bgColor = new Color(10, 10, 10, 210).getRGB();
        drawRoundRect(ctx, (int)x, (int)y, CARD_W, CARD_H, CORNER_RADIUS, bgColor);

        // 外边框
        drawRoundBorder(ctx, (int)x, (int)y, CARD_W, CARD_H, CORNER_RADIUS,
                new Color(40, 40, 40, 150).getRGB(), 1);

        // 玩家头像
        renderAvatar(ctx, mc, player, (int)x + PAD, (int)y + (CARD_H - AVATAR_SIZE) / 2, AVATAR_SIZE);

        // 玩家名称
        String name = player.getName().getString();
        float nameX = x + PAD + AVATAR_SIZE + PAD;
        float nameY = y + PAD + 2;
        ctx.drawTextWithShadow(textRenderer, name, (int)nameX, (int)nameY, new Color(240, 240, 240).getRGB());

        // 血量文字
        float ratio = MathHelper.clamp(animHealth / maxHealth, 0, 1);
        int healthTextColor = getHealthColor(ratio);
        String healthText = String.format("%.1f / %.1f", animHealth, maxHealth);
        ctx.drawTextWithShadow(textRenderer, healthText, (int)nameX,
                (int)(nameY + textRenderer.fontHeight + 1), healthTextColor);

        // 血条
        float barX = nameX;
        float barY = nameY + textRenderer.fontHeight + 1 + textRenderer.fontHeight + 3;
        float barMaxW = CARD_W - PAD - AVATAR_SIZE - PAD - PAD;
        float barW = Math.max(0, barMaxW * ratio);

        // 血条背景
        int barBgColor = new Color(25, 25, 25).getRGB();
        drawRoundRect(ctx, (int)barX, (int)barY, (int)barMaxW, HEALTH_BAR_H, BAR_RADIUS, barBgColor);

        // 血条前景
        if ((int)barW > 1) {
            drawRoundRect(ctx, (int)barX, (int)barY, (int)barW, HEALTH_BAR_H, BAR_RADIUS, healthTextColor);
        }
    }

    private static void renderAvatar(DrawContext ctx, MinecraftClient mc, PlayerEntity player, int x, int y, int size) {
        // 头像背景 - 用玩家皮肤颜色
        int faceColor = getFaceColor(player);
        ctx.fill(x, y, x + size, y + size, faceColor);

        // 头像边框
        drawRoundBorder(ctx, x, y, size, size, 4, new Color(50, 50, 50, 180).getRGB(), 1);
    }

    private static int getFaceColor(PlayerEntity player) {
        // 基于玩家UUID生成一个稳定的颜色
        String uuid = player.getUuidAsString();
        int hash = uuid.hashCode();
        int r = 40 + Math.abs(hash % 40);
        int g = 40 + Math.abs((hash >> 8) % 40);
        int b = 60 + Math.abs((hash >> 16) % 40);
        return new Color(r, g, b).getRGB();
    }

    private static int getHealthColor(float ratio) {
        int r, g;
        if (ratio >= 0.5f) {
            r = (int)(255 * (1.0f - ratio) * 2);
            g = 200;
        } else {
            r = 220;
            g = (int)(200 * ratio * 2);
        }
        return new Color(r, g, 60).getRGB();
    }

    private static void drawRoundRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        int radius = Math.min(r, Math.min(w, h) / 2);
        if (radius <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x + radius, y, x + w - radius, y + h, color);
        ctx.fill(x, y + radius, x + radius, y + h - radius, color);
        ctx.fill(x + w - radius, y + radius, x + w, y + h - radius, color);
        ctx.fill(x + radius, y, x + w - radius, y + radius, color);
        ctx.fill(x + radius, y + h - radius, x + w - radius, y + h, color);
    }

    private static void drawRoundBorder(DrawContext ctx, int x, int y, int w, int h, int r, int color, int thickness) {
        ctx.fill(x + r, y, x + w - r, y + thickness, color);
        ctx.fill(x + r, y + h - thickness, x + w - r, y + h, color);
        ctx.fill(x, y + r, x + thickness, y + h - r, color);
        ctx.fill(x + w - thickness, y + r, x + w, y + h - r, color);
        ctx.fill(x, y + r, x + r, y + thickness, color);
        ctx.fill(x, y + h - thickness, x + r, y + h - r, color);
        ctx.fill(x + w - r, y + r, x + w, y + thickness, color);
        ctx.fill(x + w - r, y + h - thickness, x + w, y + h - r, color);
    }
}
