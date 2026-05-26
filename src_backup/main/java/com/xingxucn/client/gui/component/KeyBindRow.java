package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

/**
 * 按键绑定行 - 显示当前按键，点击弹出按键捕获
 */
public class KeyBindRow extends Component {

    private final GameModule module;

    public KeyBindRow(float x, float y, float width, GameModule module) {
        super(x, y, width, 32.0f);
        this.module = module;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;
        return true; // 让上层处理打开popup
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 背景
        Color bg = hovered ? new Color(30, 30, 30) : new Color(20, 20, 20);
        GuiRender.drawRoundRect(ctx, x, y, width, height, 5.0f, bg);

        // 标签
        GuiRender.drawText(ctx, tr, "按键绑定", (int)(x + 8.0f), (int)(y + (height - tr.fontHeight) / 2.0f),
                new Color(140, 140, 140));

        // 当前按键
        String keyText = module.getKeyName();
        float keyW = tr.getWidth(keyText);
        Color keyColor = new Color(200, 200, 200);
        GuiRender.drawText(ctx, tr, keyText, (int)(x + width - keyW - 8.0f),
                (int)(y + (height - tr.fontHeight) / 2.0f), keyColor);
    }
}
