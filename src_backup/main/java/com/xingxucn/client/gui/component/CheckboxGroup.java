package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 多选框组件 - 圆角风格，点击立即同步
 */
public class CheckboxGroup extends Component {

    private final String label;
    private final String[] options;
    private final Set<Integer> selectedIndices = new HashSet<>();
    private final Consumer<Set<Integer>> onChanged;
    private float hoverProgress;

    private static final float ITEM_H = 22.0f;
    private static final float ITEM_GAP = 2.0f;
    private static final float BOX_SIZE = 14.0f;

    public CheckboxGroup(float x, float y, float width, String label, String[] options, Consumer<Set<Integer>> onChanged) {
        super(x, y, width, computeTotalHeight(options) + 4.0f);
        this.label = label;
        this.options = options;
        this.onChanged = onChanged;
        this.hoverProgress = 0.0f;
    }

    private static float computeTotalHeight(String[] opts) {
        return opts.length * ITEM_H + (opts.length - 1) * ITEM_GAP;
    }

    public Set<Integer> getSelectedIndices() { return selectedIndices; }

    @Override
    public void updateHover(double mouseX, double mouseY) {
        super.updateHover(mouseX, mouseY);
        this.hoverProgress = hovered ? 1.0f : 0.0f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;

        float startY = y + 4.0f;
        for (int i = 0; i < options.length; i++) {
            float iy = startY + i * (ITEM_H + ITEM_GAP);
            if (mouseY >= iy && mouseY <= iy + ITEM_H) {
                if (selectedIndices.contains(i)) {
                    selectedIndices.remove(i);
                } else {
                    selectedIndices.add(i);
                }
                if (onChanged != null) onChanged.accept(selectedIndices);
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 标签
        GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) y, new Color(140, 140, 140));

        float startY = y + 18.0f;
        for (int i = 0; i < options.length; i++) {
            float iy = startY + i * (ITEM_H + ITEM_GAP);
            boolean sel = selectedIndices.contains(i);
            boolean hov = mouseX >= x && mouseX <= x + width && mouseY >= iy && mouseY <= iy + ITEM_H;

            // 行背景 - 圆角
            if (hov) {
                GuiRender.drawRoundRect(ctx, x + 4.0f, iy, width - 8.0f, ITEM_H, 4.0f,
                        new Color(30, 30, 30, 160));
            }

            // 勾选框 - 圆角
            Color boxColor = sel ? Color.WHITE : new Color(50, 50, 50);
            GuiRender.drawRoundRect(ctx, x + 8.0f, iy + (ITEM_H - BOX_SIZE) / 2.0f,
                    BOX_SIZE, BOX_SIZE, 3.0f, boxColor);

            // 勾选标记
            if (sel) {
                GuiRender.drawText(ctx, tr, "\u2713", (int) (x + 8.0f + (BOX_SIZE - tr.getWidth("\u2713")) / 2.0f),
                        (int) (iy + (ITEM_H - tr.fontHeight) / 2.0f), Color.BLACK);
            }

            // 选项文字
            GuiRender.drawText(ctx, tr, options[i], (int) (x + 28.0f),
                    (int) (iy + (ITEM_H - tr.fontHeight) / 2.0f), new Color(200, 200, 200));
        }
    }
}
