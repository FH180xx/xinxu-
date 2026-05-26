package com.xingxucn.client.hud;

import com.xingxucn.client.modules.GameModule;
import com.xingxucn.client.modules.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class ModuleHUD {

    private static final int PAD = 6;
    private static final int BAR_WIDTH = 3;
    private static final int CORNER_RADIUS = 4;
    private static final int GAP = 4;

    public static void render(DrawContext ctx, TextRenderer textRenderer) {
        if (textRenderer == null || ctx == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int winW = mc.getWindow().getScaledWidth();

        List<GameModule> activeModules = new ArrayList<>();
        for (GameModule module : ModuleManager.getModules()) {
            if (module.isEnabled()) {
                activeModules.add(module);
            }
        }

        if (activeModules.isEmpty()) return;

        // 计算每个卡片的尺寸和总高度
        int cardH = 20;
        float startY = 4.0f;

        for (GameModule module : activeModules) {
            int textW = textRenderer.getWidth(module.getName());
            int cardW = textW + BAR_WIDTH + PAD * 3;

            float x = winW - cardW - 4.0f;
            float y = startY;

            // 圆角背景卡片
            int bg = new Color(8, 8, 8, 200).getRGB();
            drawRoundRect(ctx, (int)x, (int)y, cardW, cardH, CORNER_RADIUS, bg);

            // 左侧彩色条
            int accent = getAccentColor(module.getCategory());
            ctx.fill((int)(x + PAD), (int)(y + PAD + 1), (int)(x + PAD + BAR_WIDTH), (int)(y + cardH - PAD - 1), accent);

            // 模块名
            ctx.drawTextWithShadow(textRenderer, module.getName(),
                    (int)(x + PAD + BAR_WIDTH + PAD), (int)(y + PAD + 2),
                    new Color(230, 230, 230).getRGB());

            startY += cardH + GAP;
        }
    }

    private static int getAccentColor(String category) {
        return switch (category) {
            case "战斗" -> 0xFFFF4444;
            case "运动", "玩家" -> 0xFF44AAFF;
            case "渲染" -> 0xFFAA66FF;
            case "其他" -> 0xFFFFAA44;
            default -> 0xFF66DD88;
        };
    }

    private static void drawRoundRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        int radius = Math.min(r, Math.min(w, h) / 2);
        if (radius <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        // 中间区域
        ctx.fill(x + radius, y, x + w - radius, y + h, color);
        // 左右两侧
        ctx.fill(x, y + radius, x + radius, y + h - radius, color);
        ctx.fill(x + w - radius, y + radius, x + w, y + h - radius, color);
        // 四角
        ctx.fill(x + radius, y, x + w - radius, y + radius, color);
        ctx.fill(x + radius, y + h - radius, x + w - radius, y + h, color);
    }
}
