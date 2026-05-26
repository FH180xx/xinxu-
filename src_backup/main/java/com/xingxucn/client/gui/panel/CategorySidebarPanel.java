package com.xingxucn.client.gui.panel;

import com.xingxucn.client.gui.framework.Panel;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.state.GuiState;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.List;

/**
 * 分类侧边栏 - 左侧显示所有分类
 */
public class CategorySidebarPanel extends Panel {

    private static final float ITEM_H = 26.0f;
    private static final float ITEM_GAP = 2.0f;
    private static final float ITEM_R = 6.0f;
    private static final float PAD = 6.0f;

    private final GuiState state;
    private float scroll = 0.0f;
    private float maxScroll = 0.0f;

    public CategorySidebarPanel(float x, float y, float width, float height, GuiState state) {
        super(x, y, width, height);
        this.state = state;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;
        List<String> cats = state.getCategories();
        float startY = y + PAD - scroll;
        for (int i = 0; i < cats.size(); i++) {
            float iy = startY + i * (ITEM_H + ITEM_GAP);
            if (mouseY >= iy && mouseY <= iy + ITEM_H) {
                state.setSelectedCategory(cats.get(i));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!contains(mouseX, mouseY)) return false;
        float totalH = totalHeight();
        maxScroll = Math.max(0.0f, totalH - height + PAD * 2.0f);
        scroll = clamp(scroll - (float) vertical * 8.0f, maxScroll);
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        List<String> cats = state.getCategories();
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        float totalH = totalHeight();
        maxScroll = Math.max(0.0f, totalH - height + PAD * 2.0f);
        scroll = clamp(scroll, maxScroll);

        // 不裁剪，直接渲染
        float startY = y + PAD - scroll;
        float itemX = x + PAD;
        float itemW = width - PAD * 2.0f;

        String selected = state.getSelectedCategory();

        for (int i = 0; i < cats.size(); i++) {
            String name = cats.get(i);
            float iy = startY + i * (ITEM_H + ITEM_GAP);
            boolean sel = name.equals(selected);
            boolean hov = mouseX >= itemX && mouseX <= itemX + itemW && mouseY >= iy && mouseY <= iy + ITEM_H;

            // 背景
            if (sel) {
                GuiRender.drawRoundRect(ctx, itemX, iy, itemW, ITEM_H, ITEM_R,
                        new Color(255, 255, 255, 200));
            } else if (hov) {
                GuiRender.drawRoundRect(ctx, itemX, iy, itemW, ITEM_H, ITEM_R,
                        new Color(40, 40, 40, 160));
            }

            // 文字
            float textScale = 0.85f;
            float textH = tr.fontHeight * textScale;
            float ty = iy + (ITEM_H - textH) / 2.0f;
            Color tc = sel ? Color.BLACK : new Color(200, 200, 200);
            GuiRender.drawText(ctx, tr, name, (int) (itemX + 8.0f), (int) ty, tc);
        }

        // 滚动条
        if (maxScroll > 0.5f) {
            float ratio = (height - PAD * 2.0f) / totalH;
            float sbH = Math.max(14.0f, (height - PAD * 2.0f) * ratio);
            float prog = maxScroll > 0 ? scroll / maxScroll : 0;
            float sbY = y + PAD + (height - PAD * 2.0f - sbH) * prog;
            GuiRender.drawRoundRect(ctx, x + width - 4.0f, sbY, 2.0f, sbH, 1.0f,
                    new Color(100, 100, 100, 80));
        }
    }

    private float totalHeight() {
        return state.getCategories().size() * (ITEM_H + ITEM_GAP) + PAD * 2.0f;
    }

    private float clamp(float v, float max) {
        return Math.clamp(v, 0.0f, max);
    }
}
