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
 * 滑块行组件 - 左侧标签 + 数值显示 + 滑条
 * 滑条实时跟随鼠标，数值变化时立即同步到 JSON
 */
public class SliderRow extends Component {

    private final String label;
    private double value;
    private final double min, max;
    private final Consumer<Double> onChanged;
    private Runnable onImmediateSave;
    private boolean dragging;
    private double lastChangedValue;
    private long lastChangeTime;
    private boolean hasUnsavedChange;

    private static final float ROW_H = 40.0f;
    private static final float SLIDER_Y_OFFSET = 22.0f;
    private static final float SLIDER_H = 10.0f;
    private static final float SLIDER_PAD = 8.0f;
    private static final long SYNC_DELAY = 750; // 0.75秒延迟同步（保留作为备用）

    public SliderRow(float x, float y, float width, String label, double min, double max,
                     double defaultValue, Consumer<Double> onChanged) {
        super(x, y, width, ROW_H);
        this.label = label;
        this.min = min;
        this.max = max;
        this.value = defaultValue;
        this.lastChangedValue = defaultValue;
        this.onChanged = onChanged;
        this.dragging = false;
        this.hasUnsavedChange = false;
        this.lastChangeTime = 0;
    }

    /**
     * 设置立即保存回调（当值变化时立即调用）
     */
    public void setOnImmediateSave(Runnable callback) {
        this.onImmediateSave = callback;
    }

    public double getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 检查是否需要延迟同步（在 render 中每帧调用）
     * 现在主要通过立即保存回调来保存，延迟同步作为备用
     */
    public boolean checkSync() {
        if (hasUnsavedChange && System.currentTimeMillis() - lastChangeTime >= SYNC_DELAY) {
            hasUnsavedChange = false;
            return true;
        }
        return false;
    }

    public double getUnsavedValue() {
        return value;
    }

    /**
     * 静默设置值，不触发回调和未保存标记（用于从配置重新加载时更新UI）
     * 如果当前正在拖动或值无效，则忽略更新以避免卡顿
     */
    public void setValueSilent(double newValue) {
        if (dragging) return; // 忽略更新，避免拖动时卡顿
        if (newValue < min || newValue > max) return; // 忽略无效值
        value = newValue;
        lastChangedValue = newValue;
        hasUnsavedChange = false;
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
            // 释放时触发立即保存
            triggerImmediateSave();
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

    /**
     * 触发立即保存
     */
    private void triggerImmediateSave() {
        if (onImmediateSave != null) {
            hasUnsavedChange = false; // 标记为已保存，避免重复保存
            onImmediateSave.run();
        }
    }

    private void updateValue(double mouseX) {
        double ratio = Math.clamp((mouseX - (x + SLIDER_PAD)) / (width - SLIDER_PAD * 2.0f), 0.0, 1.0);
        value = min + ratio * (max - min);
        if (onChanged != null) {
            onChanged.accept(value);
        }
        // 标记为未保存，重置计时器
        hasUnsavedChange = true;
        lastChangeTime = System.currentTimeMillis();
        lastChangedValue = value;
        // 立即触发保存
        triggerImmediateSave();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 背景 - 圆角
        Color bg = hovered ? new Color(30, 30, 30) : new Color(22, 22, 22);
        GuiRender.drawRoundRect(ctx, x, y, width, height, 6.0f, bg);

        // 顶部标签
        GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) (y + 6.0f),
                new Color(140, 140, 140));

        // 右侧数值
        String valueText = formatValue(value);
        float valW = tr.getWidth(valueText);
        GuiRender.drawText(ctx, tr, valueText, (int) (x + width - valW - 8.0f),
                (int) (y + 6.0f), Color.WHITE);

        // 滑条
        float sliderX = x + SLIDER_PAD;
        float sliderY = y + SLIDER_Y_OFFSET;
        float sliderW = width - SLIDER_PAD * 2.0f;
        float ratio = (float) ((value - min) / (max - min));

        // 滑条背景 - 圆角
        GuiRender.drawRoundRect(ctx, sliderX, sliderY, sliderW, SLIDER_H, SLIDER_H / 2.0f,
                new Color(60, 60, 70, 200));

        // 滑条填充 - 圆角
        float fillW = sliderW * ratio;
        if (fillW > 0) {
            GuiRender.drawRoundRect(ctx, sliderX, sliderY, fillW, SLIDER_H, SLIDER_H / 2.0f,
                    EpsilonTheme.PRIMARY);
        }

        // 滑块圆钮 - 圆角
        float knobSize = 14.0f;
        float knobX = sliderX + fillW - knobSize / 2.0f;
        float knobY = sliderY + SLIDER_H / 2.0f - knobSize / 2.0f;
        boolean knobHover = mouseX >= knobX && mouseX <= knobX + knobSize
                && mouseY >= knobY && mouseY <= knobY + knobSize;
        Color knobColor = knobHover ? EpsilonTheme.lerp(EpsilonTheme.PRIMARY, EpsilonTheme.ON_PRIMARY_CONTAINER, 0.3f) : EpsilonTheme.PRIMARY;
        GuiRender.drawRoundRect(ctx, knobX, knobY, knobSize, knobSize, knobSize / 2.0f, knobColor);
    }

    private String formatValue(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v)) {
            return String.valueOf((long) v);
        }
        return String.format("%.1f", v);
    }
}
