package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/**
 * 滑块组件
 */
public class Slider extends Component {

    private final DoubleSupplier valueSupplier;
    private final DoubleConsumer valueSetter;
    private final double min, max;
    private boolean dragging;

    public Slider(float x, float y, float width, float height, double min, double max,
                  DoubleSupplier valueSupplier, DoubleConsumer valueSetter) {
        super(x, y, width, height);
        this.min = min;
        this.max = max;
        this.valueSupplier = valueSupplier;
        this.valueSetter = valueSetter;
        this.dragging = false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            dragging = true;
            updateValue(mouseX);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging) {
            dragging = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            updateValue(mouseX);
            return true;
        }
        return false;
    }

    private void updateValue(double mouseX) {
        double ratio = Math.clamp((mouseX - x) / width, 0.0, 1.0);
        double value = min + ratio * (max - min);
        valueSetter.accept(value);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        double value = valueSupplier.getAsDouble();
        float ratio = (float) ((value - min) / (max - min));

        // 滑条背景
        GuiRender.drawRoundRect(ctx, x, y + height / 2.0f - 2.5f, width, 5.0f, 2.5f,
                new Color(60, 60, 70, 200));

        // 滑条填充
        float fillWidth = width * ratio;
        if (fillWidth > 0) {
            GuiRender.drawRoundRect(ctx, x, y + height / 2.0f - 2.5f, fillWidth, 5.0f, 2.5f,
                    EpsilonTheme.PRIMARY);
        }

        // 滑块
        float knobSize = 10.0f;
        float knobX = x + fillWidth - knobSize / 2.0f;
        float knobY = y + height / 2.0f - knobSize / 2.0f;
        boolean hovering = contains(mouseX, mouseY);
        Color knobColor = hovering ? EpsilonTheme.lerp(EpsilonTheme.PRIMARY, EpsilonTheme.ON_PRIMARY_CONTAINER, 0.3f) : EpsilonTheme.PRIMARY;
        GuiRender.drawRoundRect(ctx, knobX, knobY, knobSize, knobSize, knobSize / 2.0f, knobColor);
    }
}
