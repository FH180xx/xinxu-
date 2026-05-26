package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.util.List;

/**
 * 标签栏组件 - 带指示器的标签切换
 */
public class TabBar extends Component {

    private final List<String> tabs;
    private int activeTab;
    private float indicatorProgress;
    private float[] hoverProgress;

    public TabBar(float x, float y, float width, float height, List<String> tabs) {
        super(x, y, width, height);
        this.tabs = tabs;
        this.activeTab = 0;
        this.indicatorProgress = 0.0f;
        this.hoverProgress = new float[tabs.size()];
    }

    public int getActiveTab() { return activeTab; }

    public void setActiveTab(int tab) {
        this.activeTab = tab;
        this.indicatorProgress = tab;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            float tabWidth = width / tabs.size();
            int tab = (int) ((mouseX - x) / tabWidth);
            tab = Math.clamp(tab, 0, tabs.size() - 1);
            activeTab = tab;
            return true;
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 平滑指示器动画
        indicatorProgress += (activeTab - indicatorProgress) * 0.2f;

        float tabWidth = width / tabs.size();

        for (int i = 0; i < tabs.size(); i++) {
            float tabX = x + tabWidth * i;
            boolean active = i == activeTab;
            boolean tabHovered = mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= y && mouseY <= y + height;
            hoverProgress[i] = tabHovered ? 1.0f : 0.0f;

            // hover效果
            if (hoverProgress[i] > 0.01f) {
                GuiRender.drawRoundRect(ctx, tabX, y, tabWidth, height, 6.0f,
                        EpsilonTheme.stateLayer(EpsilonTheme.TEXT_PRIMARY, hoverProgress[i], 8));
            }

            // 文本
            String label = tabs.get(i);
            float textW = tr.getWidth(label);
            float textX = tabX + (tabWidth - textW) / 2.0f;
            float textY = y + (height - tr.fontHeight - 2.5f) / 2.0f;
            Color textColor = active ? EpsilonTheme.PRIMARY : EpsilonTheme.TEXT_MUTED;
            GuiRender.drawText(ctx, tr, label, (int)textX, (int)textY, textColor);
        }

        // 分隔线
        GuiRender.drawRect(ctx, x, y + height - 1.0f, width, 1.0f,
                EpsilonTheme.withAlpha(EpsilonTheme.OUTLINE, 40));

        // 指示器
        float indicatorWidth = Math.min(56.0f, tabWidth - 24.0f);
        float indicatorX = x + indicatorProgress * tabWidth + (tabWidth - indicatorWidth) / 2.0f;
        float indicatorY = y + height - 2.5f;
        GuiRender.drawRoundRect(ctx, indicatorX, indicatorY, indicatorWidth, 2.5f,
                1.25f, EpsilonTheme.PRIMARY);
    }
}
