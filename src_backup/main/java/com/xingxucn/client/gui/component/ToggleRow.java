package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.function.Consumer;

/**
 * 开关行组件 - 左侧标签 + 右侧滑轨开关
 * 点击即同步到 JSON
 */
public class ToggleRow extends Component {

    private final String label;
    private boolean enabled;
    private final Consumer<Boolean> onChanged;
    private float toggleProgress;
    private float hoverProgress;

    private static final float ROW_H = 32.0f;

    public ToggleRow(float x, float y, float width, String label, boolean defaultValue, Consumer<Boolean> onChanged) {
        super(x, y, width, ROW_H);
        this.label = label;
        this.enabled = defaultValue;
        this.toggleProgress = defaultValue ? 1.0f : 0.0f;
        this.onChanged = onChanged;
        this.hoverProgress = 0.0f;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getLabel() {
        return label;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (onChanged != null) {
            onChanged.accept(enabled);
        }
    }

    /**
     * 静默设置值，不触发回调（用于从配置重新加载时更新UI）
     */
    public void setValueSilent(boolean newValue) {
        this.enabled = newValue;
        this.toggleProgress = newValue ? 1.0f : 0.0f;
    }

    @Override
    public void updateHover(double mouseX, double mouseY) {
        super.updateHover(mouseX, mouseY);
        this.hoverProgress = hovered ? 1.0f : 0.0f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            enabled = !enabled;
            toggleProgress = enabled ? 1.0f : 0.0f;
            if (onChanged != null) {
                onChanged.accept(enabled);
            }
            return true;
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 背景 - 圆角
        Color bg = hovered ? new Color(30, 30, 30) : new Color(22, 22, 22);
        GuiRender.drawRoundRect(ctx, x, y, width, height, 6.0f, bg);

        // 左侧标签
        GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) (y + (height - tr.fontHeight) / 2.0f),
                new Color(200, 200, 200));

        // 右侧开关
        float switchX = x + width - EpsilonTheme.SWITCH_WIDTH - 8.0f;
        float switchY = y + (height - EpsilonTheme.SWITCH_HEIGHT) / 2.0f;

        // 平滑过渡动画
        float targetToggle = enabled ? 1.0f : 0.0f;
        toggleProgress += (targetToggle - toggleProgress) * 0.3f;

        GuiRender.drawSwitch(ctx, switchX, switchY, EpsilonTheme.SWITCH_WIDTH, EpsilonTheme.SWITCH_HEIGHT,
                toggleProgress, hoverProgress);
    }
}
