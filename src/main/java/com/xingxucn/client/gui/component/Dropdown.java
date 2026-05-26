package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.function.IntConsumer;

/**
 * 下拉列表组件（单选）- 全圆角风格，点击立即同步
 */
public class Dropdown extends Component {

    private final String label;
    private final String[] options;
    private int selectedIndex = 0;
    private boolean expanded = false;
    private float hoverProgress;
    private final IntConsumer onChanged;

    private static final float ITEM_H = 24.0f;
    private static final float ITEM_GAP = 1.0f;

    public Dropdown(float x, float y, float width, String label, String[] options, IntConsumer onChanged) {
        super(x, y, width, 0);
        this.label = label;
        this.options = options;
        this.onChanged = onChanged;
        this.hoverProgress = 0.0f;
        computeHeight();
    }

    private void computeHeight() {
        if (expanded) {
            this.height = 28.0f + options.length * (ITEM_H + ITEM_GAP) + 4.0f;
        } else {
            this.height = 28.0f;
        }
    }

    public int getSelectedIndex() { return selectedIndex; }
    public String getSelectedOption() { return options[selectedIndex]; }
    public String getLabel() { return label; }

    /**
     * 静默设置选中索引，不触发回调（用于从配置重新加载时更新UI）
     * 如果当前是展开状态或索引无效，则忽略更新
     */
    public void setSelectedIndexSilent(int newIndex) {
        if (expanded) return; // 忽略更新，避免选择时卡顿
        if (newIndex < 0 || newIndex >= options.length) return; // 忽略无效索引
        this.selectedIndex = newIndex;
    }

    @Override
    public void updateHover(double mouseX, double mouseY) {
        super.updateHover(mouseX, mouseY);
        this.hoverProgress = hovered ? 1.0f : 0.0f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;

        // 主按钮区域
        if (mouseY >= y && mouseY <= y + 28.0f) {
            expanded = !expanded;
            computeHeight();
            return true;
        }

        // 展开项
        if (expanded) {
            float startY = y + 32.0f;
            for (int i = 0; i < options.length; i++) {
                float iy = startY + i * (ITEM_H + ITEM_GAP);
                if (mouseY >= iy && mouseY <= iy + ITEM_H) {
                    selectedIndex = i;
                    expanded = false;
                    computeHeight();
                    if (onChanged != null) onChanged.accept(i);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        if (expanded) {
            // 展开时：整体圆角容器
            float totalH = 28.0f + options.length * (ITEM_H + ITEM_GAP) + 4.0f;

            // 整体背景 - 大圆角
            GuiRender.drawRoundRect(ctx, x, y, width, totalH, 6.0f, new Color(16, 16, 16, 255));

            // 主按钮底部细线
            ctx.fill((int)(x + 6), (int)(y + 27), (int)(x + width - 6), (int)(y + 28),
                    new Color(40, 40, 40, 200).getRGB());

            // 标签
            GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) (y + 6.0f), new Color(140, 140, 140));

            // 当前值
            String value = options[selectedIndex];
            float valW = tr.getWidth(value);
            GuiRender.drawText(ctx, tr, value, (int) (x + width - valW - 28.0f), (int) (y + 6.0f), Color.WHITE);

            // 展开箭头
            String arrow = "\u25B2";
            float arrowW = tr.getWidth(arrow);
            GuiRender.drawText(ctx, tr, arrow, (int) (x + width - 8.0f - arrowW), (int) (y + 6.0f), new Color(120, 120, 120));

            // 展开项
            float startY = y + 32.0f;
            for (int i = 0; i < options.length; i++) {
                float iy = startY + i * (ITEM_H + ITEM_GAP);
                boolean sel = i == selectedIndex;
                boolean hov = mouseX >= x && mouseX <= x + width && mouseY >= iy && mouseY <= iy + ITEM_H;

                if (sel) {
                    GuiRender.drawRoundRect(ctx, x + 4.0f, iy, width - 8.0f, ITEM_H, 4.0f, new Color(255, 255, 255, 30));
                } else if (hov) {
                    GuiRender.drawRoundRect(ctx, x + 4.0f, iy, width - 8.0f, ITEM_H, 4.0f, new Color(40, 40, 40, 120));
                }

                GuiRender.drawText(ctx, tr, options[i], (int) (x + 8.0f), (int) (iy + (ITEM_H - tr.fontHeight) / 2.0f),
                        sel ? Color.WHITE : new Color(180, 180, 180));
            }
        } else {
            // 未展开时：单个圆角按钮
            Color bg = hovered ? new Color(30, 30, 30) : new Color(22, 22, 22);
            GuiRender.drawRoundRect(ctx, x, y, width, 28.0f, 6.0f, bg);

            // 标签
            GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) (y + 6.0f), new Color(140, 140, 140));

            // 当前值
            String value = options[selectedIndex];
            float valW = tr.getWidth(value);
            GuiRender.drawText(ctx, tr, value, (int) (x + width - valW - 28.0f), (int) (y + 6.0f), Color.WHITE);

            // 收起箭头
            String arrow = "\u25BC";
            float arrowW = tr.getWidth(arrow);
            GuiRender.drawText(ctx, tr, arrow, (int) (x + width - 8.0f - arrowW), (int) (y + 6.0f), new Color(120, 120, 120));
        }
    }
}
