package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

/**
 * 搜索栏组件
 */
public class SearchBar extends Component {

    private String text = "";
    private boolean focused;
    private float hoverProgress;
    private float focusProgress;
    private int cursorIndex;
    private long lastBlinkTime;
    private boolean cursorVisible;

    public SearchBar(float x, float y, float width, float height) {
        super(x, y, width, height);
        this.focused = false;
        this.hoverProgress = 0.0f;
        this.focusProgress = 0.0f;
        this.cursorIndex = 0;
        this.lastBlinkTime = 0;
        this.cursorVisible = true;
    }

    public String getText() { return text; }

    public void setText(String text) {
        this.text = text;
        this.cursorIndex = text.length();
    }

    public boolean isFocused() { return focused; }

    @Override
    public void updateHover(double mouseX, double mouseY) {
        super.updateHover(mouseX, mouseY);
        this.hoverProgress = hovered ? 1.0f : 0.0f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            focused = true;
            cursorIndex = text.length();
            return true;
        }
        return false;
    }

    public void unfocus() {
        focused = false;
    }

    @SuppressWarnings("deprecation")
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused) return false;

        return switch (keyCode) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                focused = false;
                yield true;
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (cursorIndex > 0 && !text.isEmpty()) {
                    text = text.substring(0, cursorIndex - 1) + text.substring(cursorIndex);
                    cursorIndex--;
                }
                yield true;
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (cursorIndex < text.length()) {
                    text = text.substring(0, cursorIndex) + text.substring(cursorIndex + 1);
                }
                yield true;
            }
            case GLFW.GLFW_KEY_LEFT -> {
                cursorIndex = Math.max(0, cursorIndex - 1);
                yield true;
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                cursorIndex = Math.min(text.length(), cursorIndex + 1);
                yield true;
            }
            default -> false;
        };
    }

    @SuppressWarnings("deprecation")
    public boolean charTyped(char chr, int modifiers) {
        if (!focused) return false;
        text = text.substring(0, cursorIndex) + chr + text.substring(cursorIndex);
        cursorIndex++;
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 动画进度
        float targetFocus = focused ? 1.0f : 0.0f;
        focusProgress += (targetFocus - focusProgress) * 0.2f;

        // 背景
        float fieldHover = Math.max(hoverProgress, focusProgress * 0.85f);
        Color bgColor = EpsilonTheme.filledFieldSurface(focused, fieldHover);
        GuiRender.drawRoundRect(ctx, x, y, width, height, 8.0f, bgColor);

        // 文本/占位符
        String displayText = text.isEmpty() && !focused ? "搜索..." : text;
        float textY = y + (height - tr.fontHeight) / 2.0f;
        Color textColor = (text.isEmpty() && !focused)
                ? EpsilonTheme.lerp(EpsilonTheme.TEXT_MUTED, EpsilonTheme.TEXT_PRIMARY, focusProgress)
                : EpsilonTheme.TEXT_PRIMARY;
        GuiRender.drawText(ctx, tr, displayText, (int)(x + 8.0f), (int)textY, textColor);

        // 光标
        if (focused) {
            long now = System.currentTimeMillis();
            if (now - lastBlinkTime > 500) {
                cursorVisible = !cursorVisible;
                lastBlinkTime = now;
            }
            if (cursorVisible) {
                String subText = text.substring(0, Math.min(cursorIndex, text.length()));
                float cursorX = x + 8.0f + tr.getWidth(subText) * 0.72f;
                GuiRender.drawRect(ctx, cursorX, textY, 1.5f, tr.fontHeight * 0.72f,
                        EpsilonTheme.PRIMARY);
            }
        }
    }
}
