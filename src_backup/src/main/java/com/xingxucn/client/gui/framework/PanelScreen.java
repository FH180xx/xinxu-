package com.xingxucn.client.gui.framework;

import com.xingxucn.client.gui.component.KeyBindPopup;
import com.xingxucn.client.gui.panel.CategorySidebarPanel;
import com.xingxucn.client.gui.panel.ModuleListPanel;
import com.xingxucn.client.gui.panel.SettingsPanel;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.state.GuiState;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.Color;

/**
 * 主面板 - 左侧分类导航 + 右侧功能模块列表
 */
public class PanelScreen extends Screen {

    public static final PanelScreen INSTANCE = new PanelScreen();

    private final GuiState state = new GuiState();
    private CategorySidebarPanel categoryPanel;
    private ModuleListPanel modulePanel;
    private SettingsPanel settingsPanel;

    // 面板位置和尺寸
    private float panelX, panelY, panelW, panelH;
    private boolean dragging = false;
    private int dragOffX, dragOffY;
    private boolean pendingClose = false;

    // 背景屏幕（用于恢复）
    private Screen bgScreen = null;

    // 布局常量
    private static final float SIDEBAR_W = 80.0f;
    private static final float GAP = 4.0f;
    private static final float PAD = 8.0f;
    private static final float SETTINGS_W = 220.0f;
    private static final float SETTINGS_H = 220.0f;

    private PanelScreen() {
        super(Text.literal("XingXuCN Client"));
    }

    @Override
    protected void init() {
        super.init();
        computeLayout();
        buildPanels();
        settingsPanel = new SettingsPanel();
    }

    private void computeLayout() {
        float maxW = Math.max(260.0f, width - 40.0f);
        float maxH = Math.max(200.0f, height - 40.0f);
        panelW = Math.min(Math.min(width * 0.42f, 400.0f), maxW);
        panelH = Math.min(Math.min(height * 0.55f, 380.0f), maxH);
        panelW = Math.max(260.0f, panelW);
        panelH = Math.max(200.0f, panelH);
        panelX = (width - panelW) / 2.0f;
        panelY = (height - panelH) / 2.0f;
    }

    private void buildPanels() {
        float cx = panelX + PAD;
        float cy = panelY + PAD;
        float cw = panelW - PAD * 2.0f;
        float ch = panelH - PAD * 2.0f;

        categoryPanel = new CategorySidebarPanel(cx, cy, SIDEBAR_W, ch, state);
        modulePanel = new ModuleListPanel(this, state, cx + SIDEBAR_W + GAP, cy, cw - SIDEBAR_W - GAP, ch);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (pendingClose) {
            pendingClose = false;
            close();
            return;
        }

        // 1. 渲染背景
        if (bgScreen != null) {
            bgScreen.render(ctx, mouseX, mouseY, delta);
        } else {
            ctx.fill(0, 0, width, height, 0x88000000);
        }

        boolean settingsOpen = settingsPanel != null && settingsPanel.isOpen();

        // === 图层1: 主面板背景（始终渲染）===
        GuiRender.drawRoundRect(ctx, panelX, panelY, panelW, panelH, EpsilonTheme.PANEL_RADIUS,
                new Color(8, 8, 8, 250));

        if (!settingsOpen) {
            // === 图层2: 内部区域背景和内容 ===
            float cx = panelX + PAD;
            float cy = panelY + PAD;
            float cw = panelW - PAD * 2.0f;
            float ch = panelH - PAD * 2.0f;

            // 分类区域背景
            GuiRender.drawRoundRect(ctx, cx, cy, SIDEBAR_W, ch, EpsilonTheme.SECTION_RADIUS,
                    new Color(14, 14, 14, 240));

            // 模块区域背景
            GuiRender.drawRoundRect(ctx, cx + SIDEBAR_W + GAP, cy, cw - SIDEBAR_W - GAP, ch,
                    EpsilonTheme.SECTION_RADIUS, new Color(16, 16, 16, 240));

            // 渲染分类和模块内容
            if (categoryPanel != null) categoryPanel.render(ctx, mouseX, mouseY, delta);
            if (modulePanel != null) modulePanel.render(ctx, mouseX, mouseY, delta);
        }

        // === 图层3: 设置面板（最顶层，完全覆盖）===
        if (settingsPanel != null) settingsPanel.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        com.xingxucn.client.XingXuCNClient.guiOpen = false;
        if (bgScreen != null) {
            Screen saved = bgScreen;
            bgScreen = null;
            MinecraftClient.getInstance().setScreen(saved);
        } else {
            super.close();
        }
    }

    public void setBackgroundScreen(Screen screen) {
        this.bgScreen = screen;
    }

    // === 公开方法 ===

    /**
     * 打开模块设置面板
     */
    public void openSettings(GameModule module) {
        if (module == null) return;
        // 设置面板覆盖整个主面板区域
        settingsPanel.openAt(panelX, panelY, panelW, panelH, module);
    }

    // === Mouse events ===

    @Override
    public boolean mouseClicked(Click click, boolean used) {
        double mx = click.x();
        double my = click.y();

        // 设置面板优先处理
        if (settingsPanel != null && settingsPanel.isOpen()) {
            KeyBindPopup popup = settingsPanel.getKeyBindPopup();
            if (popup != null && popup.isActive()) {
                popup.handleClick(mx, my, click.button());
                return true;
            }
            if (settingsPanel.handleClick(mx, my, click.button())) return true;
            // 点击设置面板外关闭
            if (!settingsPanel.contains(mx, my)) {
                settingsPanel.close();
            }
            return true;
        }

        if (click.button() != 0) return super.mouseClicked(click, used);

        if (!contains(mx, my)) {
            com.xingxucn.client.XingXuCNClient.guiOpen = false;
            Screen saved = bgScreen;
            bgScreen = null;
            MinecraftClient.getInstance().setScreen(saved);
            return false;
        }
        if (categoryPanel != null && categoryPanel.mouseClicked(mx, my, 0)) return true;
        if (modulePanel != null && modulePanel.handleClick(mx, my)) return true;
        // 顶部拖拽
        if (my <= panelY + 14.0f) {
            dragging = true;
            dragOffX = (int) (mx - panelX);
            dragOffY = (int) (my - panelY);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        double mx = click.x();
        double my = click.y();
        if (!contains(mx, my)) return super.mouseReleased(click);
        if (categoryPanel != null && categoryPanel.mouseReleased(mx, my, click.button())) return true;
        if (modulePanel != null && modulePanel.mouseReleased(mx, my, click.button())) return true;
        if (click.button() == 0) dragging = false;
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && click.button() == 0) {
            panelX = (float) (click.x() - dragOffX);
            panelY = (float) (click.y() - dragOffY);
            buildPanels();
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (settingsPanel != null && settingsPanel.isOpen() && settingsPanel.contains(mouseX, mouseY)) {
            return settingsPanel.mouseScrolled(mouseX, mouseY, horizontal, vertical);
        }
        if (categoryPanel != null && categoryPanel.mouseScrolled(mouseX, mouseY, horizontal, vertical)) return true;
        if (modulePanel != null && modulePanel.mouseScrolled(mouseX, mouseY, horizontal, vertical)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    public boolean handleKeyPress(int keyCode, int scanCode, int modifiers) {
        if (settingsPanel != null && settingsPanel.isOpen()) {
            KeyBindPopup popup = settingsPanel.getKeyBindPopup();
            if (popup != null && popup.isActive()) {
                String keyName = org.lwjgl.glfw.GLFW.glfwGetKeyName(keyCode, scanCode);
                if (keyName == null) keyName = "Key " + keyCode;
                if (popup.handleKeyPress(keyCode, keyName)) return true;
            }
        }
        return false;
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return true; }

    public GuiState getState() { return state; }

    private boolean contains(double mx, double my) {
        return mx >= panelX && mx <= panelX + panelW && my >= panelY && my <= panelY + panelH;
    }

    /**
     * 查找鼠标位置对应的模块
     */
    private GameModule findModuleAt(double mx, double my) {
        if (modulePanel == null) return null;
        return modulePanel.findModuleAt(mx, my);
    }
}
