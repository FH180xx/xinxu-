package com.xingxucn.client.gui.popup;

import com.xingxucn.client.gui.component.Button;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 确认弹窗
 */
public class ConfirmPopup extends Popup {

    private final Runnable onConfirm;
    private final Runnable onCancel;
    private Button confirmButton;
    private Button cancelButton;

    public ConfirmPopup(float x, float y, float width, float height,
                        String title, String message, Runnable onConfirm, Runnable onCancel) {
        super(x, y, width, height, title, message);
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;

        float btnWidth = (width - 40.0f) / 2.0f;
        float btnHeight = 28.0f;
        float btnY = y + height - 42.0f;

        cancelButton = new Button(x + 10.0f, btnY, btnWidth, btnHeight, "取消", onCancel);
        confirmButton = new Button(x + 20.0f + btnWidth, btnY, btnWidth, btnHeight, "确认", onConfirm);
        confirmButton.setBackgroundColor(EpsilonTheme.PRIMARY);
        confirmButton.setTextColor(EpsilonTheme.ON_PRIMARY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible) return false;

        if (confirmButton.mouseClicked(mouseX, mouseY, button)) return true;
        if (cancelButton.mouseClicked(mouseX, mouseY, button)) return true;

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderPopup(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 标题
        GuiRender.drawText(ctx, tr, title, (int)(x + 14.0f), (int)(y + 12.0f), EpsilonTheme.PRIMARY);

        // 消息
        GuiRender.drawText(ctx, tr, message, (int)(x + 14.0f), (int)(y + 28.0f), EpsilonTheme.TEXT_SECONDARY);

        // 按钮
        cancelButton.render(ctx, mouseX, mouseY, delta);
        confirmButton.render(ctx, mouseX, mouseY, delta);
    }
}
