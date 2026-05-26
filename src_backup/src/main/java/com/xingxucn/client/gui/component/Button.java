package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 按钮组件
 */
public class Button extends Component {

    private final String label;
    private Color backgroundColor;
    private Color textColor;
    private final Runnable onClick;
    private float hoverProgress;
    private float pressProgress;

    public Button(float x, float y, float width, float height, String label, Runnable onClick) {
        super(x, y, width, height);
        this.label = label;
        this.backgroundColor = EpsilonTheme.SECONDARY_CONTAINER;
        this.textColor = EpsilonTheme.ON_SECONDARY_CONTAINER;
        this.onClick = onClick;
        this.hoverProgress = 0.0f;
        this.pressProgress = 0.0f;
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
    }

    public void setTextColor(Color color) {
        this.textColor = color;
    }

    @Override
    public void updateHover(double mouseX, double mouseY) {
        super.updateHover(mouseX, mouseY);
        this.hoverProgress = hovered ? 1.0f : 0.0f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            pressProgress = 1.0f;
            if (onClick != null) onClick.run();
            return true;
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 按下动画
        pressProgress += (0.0f - pressProgress) * 0.3f;

        // 背景
        Color bg = backgroundColor;
        if (hoverProgress > 0.01f) {
            bg = EpsilonTheme.lerp(backgroundColor, EpsilonTheme.lerp(backgroundColor, EpsilonTheme.SURFACE_CONTAINER_HIGHEST, 0.35f), hoverProgress * 0.35f);
        }
        if (pressProgress > 0.01f) {
            bg = EpsilonTheme.lerp(bg, EpsilonTheme.SURFACE_CONTAINER_HIGHEST, pressProgress * 0.2f);
        }
        GuiRender.drawRoundRect(ctx, x, y, width, height, height / 2.0f, bg);

        // 文本
        float textW = tr.getWidth(label);
        float textX = x + (width - textW) / 2.0f;
        float textY = y + (height - tr.fontHeight) / 2.0f;
        GuiRender.drawText(ctx, tr, label, (int)textX, (int)textY, textColor);
    }
}
