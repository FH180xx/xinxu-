package com.xingxucn.client.gui.panel;

import com.xingxucn.client.gui.component.SearchBar;
import com.xingxucn.client.gui.framework.Panel;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.state.GuiState;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import com.xingxucn.client.gui.framework.PanelScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.util.List;

/**
 * 顶栏面板 - 包含标题和搜索栏
 */
public class TopBar extends Panel {

    private final PanelScreen parentScreen;
    private final GuiState state;
    private SearchBar searchBar;

    public TopBar(PanelScreen parentScreen, GuiState state, float x, float y, float width, float height) {
        super(x, y, width, height);
        this.parentScreen = parentScreen;
        this.state = state;
        init();
    }

    private void init() {
        searchBar = new SearchBar(x + width - 144.0f - 12.0f, y + (height - 28.0f) / 2.0f,
                144.0f, 28.0f);
        searchBar.setText(state.getSearchQuery());
        addComponent(searchBar);
    }

    public void updatePositions() {
        searchBar.setPos(x + width - 144.0f - 12.0f, y + (height - 28.0f) / 2.0f);
    }

    @SuppressWarnings("deprecation")
    public boolean charTyped(char chr, int modifiers) {
        if (searchBar.isFocused()) {
            if (searchBar.charTyped(chr, modifiers)) {
                state.setSearchQuery(searchBar.getText());
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("deprecation")
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchBar.isFocused()) {
            if (searchBar.keyPressed(keyCode, scanCode, modifiers)) {
                state.setSearchQuery(searchBar.getText());
                return true;
            }
        }
        return false;
    }

    @Override
    protected void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // 标题
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float titleScale = 1.1f;
        float titleY = y + (height - tr.fontHeight * titleScale) / 2.0f;
        GuiRender.drawText(ctx, tr, "XingXuCN Client", (int)(x + 14.0f), (int)titleY, EpsilonTheme.TEXT_PRIMARY);

        // 版本号
        String version = "v1.0.0";
        float verScale = 0.6f;
        float verX = x + 14.0f + GuiRender.getTextWidth(tr, "XingXuCN Client") + 10.0f;
        float verY = y + (height - tr.fontHeight * verScale) / 2.0f;
        GuiRender.drawText(ctx, tr, version, (int)verX, (int)verY, EpsilonTheme.TEXT_MUTED);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // 如果点击的不是搜索栏，取消搜索栏焦点
        if (!searchBar.contains(mouseX, mouseY)) {
            searchBar.unfocus();
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
