package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.function.Consumer;

/**
 * 颜色选择器行组件 - 左侧标签 + 右侧颜色预览 + 点击展开RGB滑块编辑
 */
public class ColorPicker extends Component {

    private final String label;
    private Color color;
    private final Consumer<Color> onChanged;
    private boolean editing = false;

    private static final float ROW_H = 28.0f;
    private static final float EDITOR_PAD = 6.0f;
    private static final float SLIDER_H = 10.0f;
    private static final float SLIDER_GAP = 4.0f;
    private static final float COLOR_PREVIEW_SIZE = 18.0f;
    private static final float LABEL_W = 30.0f;
    private static final float VAL_W = 28.0f;

    // RGB值
    private double red, green, blue, alpha;

    public ColorPicker(float x, float y, float width, String label, Color defaultValue, Consumer<Color> onChanged) {
        super(x, y, width, ROW_H);
        this.label = label;
        this.color = defaultValue != null ? defaultValue : Color.WHITE;
        this.onChanged = onChanged;
        this.red = color.getRed();
        this.green = color.getGreen();
        this.blue = color.getBlue();
        this.alpha = color.getAlpha();
    }

    public Color getColor() { return color; }
    public String getLabel() { return label; }

    private void updateColor() {
        Color newColor = new Color(
                (int) Math.min(255, Math.max(0, red)),
                (int) Math.min(255, Math.max(0, green)),
                (int) Math.min(255, Math.max(0, blue)),
                (int) Math.min(255, Math.max(0, alpha))
        );
        if (!newColor.equals(color)) {
            color = newColor;
            if (onChanged != null) onChanged.accept(color);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;

        float previewX = x + width - COLOR_PREVIEW_SIZE - 8.0f;
        float previewY = y + (ROW_H - COLOR_PREVIEW_SIZE) / 2.0f;

        if (mouseX >= previewX && mouseX <= previewX + COLOR_PREVIEW_SIZE &&
            mouseY >= previewY && mouseY <= previewY + COLOR_PREVIEW_SIZE) {
            editing = !editing;
            this.height = editing ? ROW_H + EDITOR_PAD + 4 * (SLIDER_H + SLIDER_GAP) + EDITOR_PAD : ROW_H;
            return true;
        }

        if (editing) {
            float baseX = x + EDITOR_PAD + LABEL_W;
            float sliderW = width - EDITOR_PAD * 2.0f - LABEL_W - VAL_W;
            float startY = y + ROW_H + EDITOR_PAD;

            for (int i = 0; i < 4; i++) {
                float sy = startY + i * (SLIDER_H + SLIDER_GAP);
                double val = (i == 0) ? red : (i == 1) ? green : (i == 2) ? blue : alpha;
                double ratio = val / 255.0;
                float knobX = baseX + (float) (ratio * sliderW);
                if (mouseX >= baseX - 5 && mouseX <= baseX + sliderW + 5 && mouseY >= sy - 3 && mouseY <= sy + SLIDER_H + 3) {
                    // Start dragging on this slider
                    updateSliderValue(i, mouseX, baseX, sliderW);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (editing && draggingChannel >= 0) {
            float baseX = x + EDITOR_PAD + LABEL_W;
            float sliderW = width - EDITOR_PAD * 2.0f - LABEL_W - VAL_W;
            updateSliderValue(draggingChannel, mouseX, baseX, sliderW);
            return true;
        }
        return false;
    }

    private int draggingChannel = -1;

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingChannel = -1;
        return false;
    }

    private void updateSliderValue(int channel, double mouseX, float baseX, float sliderW) {
        draggingChannel = channel;
        double ratio = Math.clamp((mouseX - baseX) / sliderW, 0.0, 1.0);
        double val = ratio * 255.0;

        switch (channel) {
            case 0: red = val; break;
            case 1: green = val; break;
            case 2: blue = val; break;
            case 3: alpha = val; break;
        }
        updateColor();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        Color bg = hovered ? new Color(30, 30, 30) : new Color(22, 22, 22);
        GuiRender.drawRoundRect(ctx, x, y, width, height, 6.0f, bg);

        GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) (y + (ROW_H - tr.fontHeight) / 2.0f),
                new Color(200, 200, 200));

        float previewX = x + width - COLOR_PREVIEW_SIZE - 8.0f;
        float previewY = y + (ROW_H - COLOR_PREVIEW_SIZE) / 2.0f;
        GuiRender.drawRoundRect(ctx, previewX, previewY, COLOR_PREVIEW_SIZE, COLOR_PREVIEW_SIZE, 4.0f, color);

        if (editing) {
            float baseX = x + EDITOR_PAD;
            float sliderW = width - EDITOR_PAD * 2.0f - LABEL_W - VAL_W;
            float startY = y + ROW_H + EDITOR_PAD;

            drawChannelSlider(ctx, tr, "R", baseX, startY, sliderW, red, Color.RED);
            drawChannelSlider(ctx, tr, "G", baseX, startY + SLIDER_H + SLIDER_GAP, sliderW, green, new Color(0, 200, 0));
            drawChannelSlider(ctx, tr, "B", baseX, startY + 2 * (SLIDER_H + SLIDER_GAP), sliderW, blue, new Color(50, 50, 255));
            drawChannelSlider(ctx, tr, "A", baseX, startY + 3 * (SLIDER_H + SLIDER_GAP), sliderW, alpha, new Color(180, 180, 180));
        }
    }

    private void drawChannelSlider(DrawContext ctx, TextRenderer tr, String name, float baseX, float baseY, float sliderW, double val, Color accent) {
        // 名称
        GuiRender.drawText(ctx, tr, name, (int) baseX, (int) (baseY + (SLIDER_H - tr.fontHeight) / 2.0f), accent);

        // 数值
        int intVal = (int) val;
        String valText = String.valueOf(intVal);
        float valX = baseX + LABEL_W + sliderW;
        GuiRender.drawText(ctx, tr, valText, (int) valX, (int) (baseY + (SLIDER_H - tr.fontHeight) / 2.0f),
                new Color(180, 180, 180));

        // 滑条背景
        float trackY = baseY + SLIDER_H / 2.0f - 2.5f;
        GuiRender.drawRoundRect(ctx, baseX + LABEL_W, trackY, sliderW, 5.0f, 2.5f,
                new Color(60, 60, 70, 200));

        // 填充
        float ratio = (float) (val / 255.0);
        float fillW = sliderW * ratio;
        if (fillW > 0) {
            GuiRender.drawRoundRect(ctx, baseX + LABEL_W, trackY, fillW, 5.0f, 2.5f,
                    new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 150));
        }

        // 滑块
        float knobX = baseX + LABEL_W + fillW - 5.0f;
        float knobY = baseY + SLIDER_H / 2.0f - 5.0f;
        GuiRender.drawRoundRect(ctx, knobX, knobY, 10.0f, 10.0f, 5.0f, accent);
    }
}
