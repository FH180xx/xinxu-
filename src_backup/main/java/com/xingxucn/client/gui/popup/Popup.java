package com.xingxucn.client.gui.popup;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 弹窗基类
 */
public abstract class Popup extends Component {

    protected String title;
    protected String message;
    protected boolean visible;
    protected float animProgress;

    public Popup(float x, float y, float width, float height, String title, String message) {
        super(x, y, width, height);
        this.title = title;
        this.message = message;
        this.visible = true;
        this.animProgress = 0.0f;
    }

    public boolean isVisible() { return visible; }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void show() {
        visible = true;
    }

    public void hide() {
        visible = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible) return false;
        return button == 0 && contains(mouseX, mouseY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!visible) return;

        // 动画
        float target = visible ? 1.0f : 0.0f;
        animProgress += (target - animProgress) * 0.2f;

        renderPopup(ctx, mouseX, mouseY, delta);
    }

    protected abstract void renderPopup(DrawContext ctx, int mouseX, int mouseY, float delta);

    protected void renderBackground(DrawContext ctx) {
        // 背景
        GuiRender.drawRoundRect(ctx, x, y, width, height, EpsilonTheme.SECTION_RADIUS,
                EpsilonTheme.SURFACE_CONTAINER_HIGH);
    }
}
