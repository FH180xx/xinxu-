package com.xingxucn.client.gui.panel;

import com.xingxucn.client.gui.component.SearchBar;
import com.xingxucn.client.gui.framework.Panel;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.state.GuiState;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import com.xingxucn.client.gui.theme.ThemeManager;
import com.xingxucn.client.gui.framework.PanelScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * 顶栏面板 - 包含标题、搜索栏和主题切换
 */
public class TopBar extends Panel {

    private final PanelScreen parentScreen;
    private final GuiState state;
    private SearchBar searchBar;
    private float themeButtonX, themeButtonY, themeButtonW, themeButtonH;
    private boolean themeButtonHovered = false;
    private boolean themeExpanded = false;
    private ThemeManager.ThemeType hoveredTheme = null;

    public TopBar(PanelScreen parentScreen, GuiState state, float x, float y, float width, float height) {
        super(x, y, width, height);
        this.parentScreen = parentScreen;
        this.state = state;
        init();
    }

    private void init() {
        searchBar = new SearchBar(x + width - 144.0f - 12.0f - 80.0f, y + (height - 28.0f) / 2.0f,
                144.0f, 28.0f);
        searchBar.setText(state.getSearchQuery());
        addComponent(searchBar);

        // 主题按钮位置
        themeButtonX = x + width - 80.0f - 8.0f;
        themeButtonY = y + (height - 24.0f) / 2.0f;
        themeButtonW = 72.0f;
        themeButtonH = 24.0f;
    }

    public void updatePositions() {
        searchBar.setPos(x + width - 144.0f - 12.0f - 80.0f, y + (height - 28.0f) / 2.0f);
        themeButtonX = x + width - 80.0f - 8.0f;
        themeButtonY = y + (height - 24.0f) / 2.0f;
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

        // 检查主题按钮点击
        if (isInThemeButton(mouseX, mouseY)) {
            if (button == 0) {
                if (themeExpanded) {
                    // 如果展开，点击主题则选中
                    if (hoveredTheme != null) {
                        ThemeManager.getInstance().setTheme(hoveredTheme);
                        themeExpanded = false;
                    } else {
                        themeExpanded = false;
                    }
                } else {
                    themeExpanded = true;
                }
            }
            return true;
        }

        // 点击外部关闭展开菜单
        if (themeExpanded && !isInThemeExpand(mouseX, mouseY)) {
            themeExpanded = false;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    public void updateHover(double mouseX, double mouseY) {
        themeButtonHovered = isInThemeButton(mouseX, mouseY);

        if (themeExpanded) {
            float itemY = themeButtonY + themeButtonH + 2.0f;
            hoveredTheme = null;
            for (ThemeManager.ThemeType theme : ThemeManager.ThemeType.values()) {
                if (mouseX >= themeButtonX && mouseX <= themeButtonX + themeButtonW &&
                    mouseY >= itemY && mouseY <= itemY + 24.0f) {
                    hoveredTheme = theme;
                    break;
                }
                itemY += 26.0f;
            }
        } else {
            hoveredTheme = null;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        renderThemeButton(ctx, mouseX, mouseY, delta);
    }

    private boolean isInThemeButton(double mx, double my) {
        return mx >= themeButtonX && mx <= themeButtonX + themeButtonW &&
               my >= themeButtonY && my <= themeButtonY + themeButtonH;
    }

    private boolean isInThemeExpand(double mx, double my) {
        if (!themeExpanded) return false;
        float expandY = themeButtonY + themeButtonH + 2.0f;
        float expandH = ThemeManager.ThemeType.values().length * 26.0f + 4.0f;
        return mx >= themeButtonX && mx <= themeButtonX + themeButtonW &&
               my >= expandY && my <= expandY + expandH;
    }

    private void renderThemeButton(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 按钮背景
        Color bgColor = themeButtonHovered ? EpsilonTheme.SURFACE_CONTAINER_HIGH : EpsilonTheme.SURFACE_CONTAINER;
        GuiRender.drawRoundRect(ctx, themeButtonX, themeButtonY, themeButtonW, themeButtonH, 4.0f, bgColor);

        // 当前主题名称
        String currentThemeName = ThemeManager.getInstance().getCurrentThemeType().getDisplayName();
        String displayText = currentThemeName.length() > 6 ? currentThemeName.substring(0, 5) + ".." : currentThemeName;
        GuiRender.drawText(ctx, tr, displayText, (int)(themeButtonX + 4.0f), (int)(themeButtonY + (themeButtonH - tr.fontHeight) / 2.0f), EpsilonTheme.TEXT_PRIMARY);

        // 展开箭头
        String arrow = themeExpanded ? "▲" : "▼";
        float arrowW = tr.getWidth(arrow);
        GuiRender.drawText(ctx, tr, arrow, (int)(themeButtonX + themeButtonW - arrowW - 4.0f), (int)(themeButtonY + (themeButtonH - tr.fontHeight) / 2.0f), EpsilonTheme.TEXT_MUTED);

        // 展开菜单
        if (themeExpanded) {
            float expandY = themeButtonY + themeButtonH + 2.0f;
            // 展开菜单背景
            GuiRender.drawRoundRect(ctx, themeButtonX, expandY, themeButtonW, ThemeManager.ThemeType.values().length * 26.0f + 4.0f, 4.0f, EpsilonTheme.SURFACE_CONTAINER);

            for (ThemeManager.ThemeType theme : ThemeManager.ThemeType.values()) {
                boolean isHovered = hoveredTheme == theme;
                boolean isCurrent = ThemeManager.getInstance().getCurrentThemeType() == theme;

                // 菜单项背景
                Color itemBg = isHovered ? EpsilonTheme.SURFACE_CONTAINER_HIGH : new Color(0, 0, 0, 0);
                if (isCurrent) {
                    itemBg = EpsilonTheme.PRIMARY_CONTAINER;
                }
                GuiRender.drawRoundRect(ctx, themeButtonX + 2.0f, expandY + 2.0f, themeButtonW - 4.0f, 24.0f, 3.0f, itemBg);

                // 菜单项文字
                Color textColor = isCurrent ? EpsilonTheme.ON_PRIMARY_CONTAINER : EpsilonTheme.TEXT_PRIMARY;
                GuiRender.drawText(ctx, tr, theme.getDisplayName(), (int)(themeButtonX + 6.0f), (int)(expandY + (24.0f - tr.fontHeight) / 2.0f + 2.0f), textColor);

                expandY += 26.0f;
            }
        }
    }
}
