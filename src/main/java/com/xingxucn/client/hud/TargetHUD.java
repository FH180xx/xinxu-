package com.xingxucn.client.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TargetHUD {

    private static final int CARD_W = 180;
    private static final int CARD_H = 52;
    private static final int CORNER_RADIUS = 8;
    private static final int AVATAR_SIZE = 34;
    private static final int PAD = 9;
    private static final int HEALTH_BAR_H = 7;
    private static final int BAR_RADIUS = 3;

    private static float animHealth = 20.0f;
    private static float animMaxHealth = 20.0f;
    private static String targetName = "";
    private static int targetColor = new Color(200, 60, 60).getRGB();
    private static boolean hasTarget = false;
    private static float fadeProgress = 0.0f;
    private static long targetDisappearTime = 0;
    private static final float FADE_DELAY = 2000; // 目标消失后2秒淡出

    // 实体类型对应的颜色
    private static final Map<String, Integer> ENTITY_COLORS = Map.of(
        "skeleton", new Color(180, 180, 180).getRGB(),
        "zombie", new Color(80, 150, 80).getRGB(),
        "creeper", new Color(80, 180, 80).getRGB(),
        "spider", new Color(100, 60, 60).getRGB(),
        "enderman", new Color(40, 20, 40).getRGB(),
        "blaze", new Color(220, 180, 60).getRGB(),
        "player", new Color(120, 120, 220).getRGB()
    );

    public static void render(DrawContext ctx, TextRenderer textRenderer) {
        if (textRenderer == null || ctx == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        // 查找当前攻击目标
        Entity target = findAttackTarget(mc);

        long currentTime = System.currentTimeMillis();

        if (target != null && target instanceof LivingEntity living) {
            // 有目标
            hasTarget = true;
            fadeProgress = 1.0f;
            targetDisappearTime = 0;

            targetName = living.getName().getString();
            float health = living.getHealth();
            float maxHealth = living.getMaxHealth();

            animHealth += (health - animHealth) * 0.15f;
            animMaxHealth += (maxHealth - animMaxHealth) * 0.15f;

            // 根据实体类型获取颜色
            String entityType = living.getType().getTranslationKey();
            targetColor = getEntityColor(living, entityType);
        } else if (hasTarget) {
            // 目标消失，开始淡出
            if (targetDisappearTime == 0) {
                targetDisappearTime = currentTime;
            }
            if (currentTime - targetDisappearTime > FADE_DELAY) {
                fadeProgress -= 0.02f;
                if (fadeProgress <= 0) {
                    fadeProgress = 0;
                    hasTarget = false;
                    return;
                }
            }
        } else {
            return;
        }

        float ratio = MathHelper.clamp(animHealth / Math.max(animMaxHealth, 1), 0, 1);

        int winW = mc.getWindow().getScaledWidth();
        int winH = mc.getWindow().getScaledHeight();

        // 右侧显示
        float x = winW - CARD_W - 4.0f;
        float y = winH - CARD_H - 40.0f;

        // 应用透明度
        int bgAlpha = (int)(210 * fadeProgress);
        int bgColor = new Color(10, 10, 10, bgAlpha).getRGB();
        drawRoundRect(ctx, (int)x, (int)y, CARD_W, CARD_H, CORNER_RADIUS, bgColor);

        // 外边框
        int borderAlpha = (int)(150 * fadeProgress);
        drawRoundBorder(ctx, (int)x, (int)y, CARD_W, CARD_H, CORNER_RADIUS,
                new Color(40, 40, 40, borderAlpha).getRGB(), 1);

        // 实体头像
        int avatarAlpha = (int)(255 * fadeProgress);
        renderEntityAvatar(ctx, mc, target, (int)x + PAD, (int)y + (CARD_H - AVATAR_SIZE) / 2, AVATAR_SIZE, avatarAlpha);

        // 实体名称
        String name = targetName;
        float nameX = x + PAD + AVATAR_SIZE + PAD;
        float nameY = y + PAD + 2;
        int nameAlpha = (int)(240 * fadeProgress);
        ctx.drawTextWithShadow(textRenderer, name, (int)nameX, (int)nameY,
                new Color(240, 240, 240, nameAlpha).getRGB());

        // 血量文字
        int healthTextColor = getHealthColor(ratio);
        String healthText = String.format("%.1f / %.1f", animHealth, animMaxHealth);
        ctx.drawTextWithShadow(textRenderer, healthText, (int)nameX,
                (int)(nameY + textRenderer.fontHeight + 1),
                new Color(healthTextColor).getRGB() & 0x00FFFFFF | (int)(255 * fadeProgress) << 24);

        // 血条
        float barX = nameX;
        float barY = nameY + textRenderer.fontHeight + 1 + textRenderer.fontHeight + 3;
        float barMaxW = CARD_W - PAD - AVATAR_SIZE - PAD - PAD;
        float barW = Math.max(0, barMaxW * ratio);

        // 血条背景
        int barBgAlpha = (int)(255 * fadeProgress);
        int barBgColor = new Color(25, 25, 25, barBgAlpha).getRGB();
        drawRoundRect(ctx, (int)barX, (int)barY, (int)barMaxW, HEALTH_BAR_H, BAR_RADIUS, barBgColor);

        // 血条前景
        if ((int)barW > 1) {
            drawRoundRect(ctx, (int)barX, (int)barY, (int)barW, HEALTH_BAR_H, BAR_RADIUS,
                    new Color(healthTextColor).getRGB() & 0x00FFFFFF | (int)(255 * fadeProgress) << 24);
        }
    }

    private static Entity findAttackTarget(MinecraftClient mc) {
        // 优先检查KillAura目标
        try {
            Class<?> killAuraClass = Class.forName("com.xingxucn.client.modules.world.combat.killaura.KillAura");
            Object module = com.xingxucn.client.modules.ModuleManager.getModuleByName("KillAura");
            if (module != null && ((com.xingxucn.client.modules.GameModule) module).isEnabled()) {
                java.lang.reflect.Method method = killAuraClass.getMethod("getCurrentTarget");
                Entity target = (Entity) method.invoke(module);
                if (target != null && target.isAlive()) {
                    return target;
                }
            }
        } catch (Exception e) {
            // ignore
        }

        // 检查AutoLock目标
        try {
            Class<?> autoLockClass = Class.forName("com.xingxucn.client.modules.combat.AutoLock");
            Object module = com.xingxucn.client.modules.ModuleManager.getModuleByName("AutoLock");
            if (module != null && ((com.xingxucn.client.modules.GameModule) module).isEnabled()) {
                java.lang.reflect.Method method = autoLockClass.getMethod("getTarget");
                Entity target = (Entity) method.invoke(module);
                if (target != null && target.isAlive()) {
                    return target;
                }
            }
        } catch (Exception e) {
            // ignore
        }

        // 检查准星对准的实体
        if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.ENTITY) {
            net.minecraft.util.hit.EntityHitResult entityHit = (net.minecraft.util.hit.EntityHitResult) mc.crosshairTarget;
            Entity entity = entityHit.getEntity();
            if (entity.isAlive() && entity != mc.player) {
                return entity;
            }
        }

        // 检查攻击的实体
        if (mc.player != null && mc.player.getAttacking() != null) {
            return mc.player.getAttacking();
        }

        return null;
    }

    private static int getEntityColor(LivingEntity entity, String entityType) {
        if (entity instanceof PlayerEntity) {
            return ENTITY_COLORS.getOrDefault("player", new Color(120, 120, 220).getRGB());
        }

        String key = null;
        if (entityType.contains("skeleton")) key = "skeleton";
        else if (entityType.contains("zombie")) key = "zombie";
        else if (entityType.contains("creeper")) key = "creeper";
        else if (entityType.contains("spider")) key = "spider";
        else if (entityType.contains("enderman")) key = "enderman";
        else if (entityType.contains("blaze")) key = "blaze";

        if (key != null) {
            return ENTITY_COLORS.getOrDefault(key, targetColor);
        }

        if (entity instanceof HostileEntity) return new Color(200, 80, 80).getRGB();
        if (entity instanceof AnimalEntity) return new Color(120, 180, 80).getRGB();
        if (entity instanceof MobEntity) return new Color(140, 140, 140).getRGB();

        return targetColor;
    }

    private static void renderEntityAvatar(DrawContext ctx, MinecraftClient mc, Entity entity, int x, int y, int size, int alpha) {
        // 实体类型颜色作为头像背景
        int bgColor = getEntityColor((LivingEntity) entity, entity.getType().getTranslationKey());
        int r = ((bgColor >> 16) & 0xFF) / 3 + 40;
        int g = ((bgColor >> 8) & 0xFF) / 3 + 40;
        int b = (bgColor & 0xFF) / 3 + 40;
        int avatarColor = new Color(r, g, b, alpha).getRGB();

        ctx.fill(x, y, x + size, y + size, avatarColor);

        // 绘制简易头像 - 显示实体类型首字母
        if (entity instanceof LivingEntity living) {
            String name = living.getName().getString();
            if (name.length() > 0) {
                char firstChar = name.charAt(0);
                // 简化为色块，不使用文字渲染
            }
        }

        // 边框
        drawRoundBorder(ctx, x, y, size, size, 4, new Color(50, 50, 50, (int)(180 * alpha / 255f)).getRGB(), 1);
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
