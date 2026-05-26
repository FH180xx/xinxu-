package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

/**
 * 按键绑定弹出窗口 - 获取用户按下的按键
 */
public class KeyBindPopup {

    private float x, y, width, height;
    private final GameModule module;
    private boolean active = false;

    public KeyBindPopup(GameModule module) {
        this.module = module;
    }

    public void open(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;
    }

    public void close() {
        this.active = false;
    }

    public boolean isActive() { return active; }

    /**
     * 处理按键输入 - 返回true表示已捕获按键
     */
    public boolean handleKeyPress(int keyCode, String keyName) {
        if (!active) return false;

        // ESC 取消
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            active = false;
            return true;
        }

        // 不捕获鼠标按键 (GLFW 3.4+)
        if (keyCode >= 280 && keyCode <= 284) {
            return true;
        }

        // 保存按键并立即持久化
        module.setKeyBindWithSave(keyCode, keyName);
        active = false;
        return true;
    }

    public boolean handleClick(double mouseX, double mouseY, int button) {
        if (!active) return false;
        // 点击外部取消
        if (mouseX < x || mouseX > x + width || mouseY < y || mouseY > y + height) {
            active = false;
            return true;
        }
        return false;
    }

    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!active) return;

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 背景遮罩
        ctx.fill(0, 0, MinecraftClient.getInstance().getWindow().getScaledWidth(),
                MinecraftClient.getInstance().getWindow().getScaledHeight(), 0x66000000);

        // 弹出窗口
        GuiRender.drawRoundRect(ctx, x, y, width, height, 8.0f, new Color(14, 14, 14, 250));

        // 提示文字
        String text = "按下要绑定的按键 (ESC取消)";
        float textW = tr.getWidth(text);
        GuiRender.drawText(ctx, tr, text,
                (int)(x + (width - textW) / 2.0f),
                (int)(y + height / 2.0f - tr.fontHeight / 2.0f),
                new Color(255, 200, 100));
    }
}
