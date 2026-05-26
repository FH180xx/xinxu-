package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 开关组件
 */
public class ToggleSwitch extends Component {

    private boolean enabled;
    private float toggleProgress;
    private float hoverProgress;
    private final Runnable onToggle;

    public ToggleSwitch(float x, float y, boolean enabled, Runnable onToggle) {
        super(x, y, EpsilonTheme.SWITCH_WIDTH, EpsilonTheme.SWITCH_HEIGHT);
        this.enabled = enabled;
        this.toggleProgress = enabled ? 1.0f : 0.0f;
        this.hoverProgress = 0.0f;
        this.onToggle = onToggle;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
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
            if (onToggle != null) onToggle.run();
            return true;
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // 平滑过渡动画
        float targetToggle = enabled ? 1.0f : 0.0f;
        toggleProgress += (targetToggle - toggleProgress) * 0.3f;

        GuiRender.drawSwitch(ctx, x, y, width, height, toggleProgress, hoverProgress);
    }
}
