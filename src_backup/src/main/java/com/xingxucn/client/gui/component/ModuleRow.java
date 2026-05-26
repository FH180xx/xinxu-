package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

/**
 * 模块行组件 - 显示模块名称、开关和三点设置按钮
 */
public class ModuleRow extends Component {

    private final GameModule module;
    private boolean selected;
    private final boolean hasSettings;

    // 布局常量
    private static final float SWITCH_W = 36.0f;
    private static final float SWITCH_H = 18.0f;
    private static final float SETTINGS_BTN_SIZE = 20.0f;
    private static final float GAP = 6.0f;
    private static final float KEY_PAD = 12.0f;

    public static final float HEIGHT = 34.0f;

    public ModuleRow(float x, float y, float width, GameModule module, boolean selected) {
        super(x, y, width, HEIGHT);
        this.module = module;
        this.selected = selected;
        this.hasSettings = module.hasSettings();
    }

    public GameModule getModule() { return module; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
    public boolean hasSettings() { return hasSettings; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;

        // 三点按钮区域
        if (hasSettings && isInSettingsBtn(mouseX, mouseY)) {
            return false; // 让上层处理
        }

        // 点击行本身 - 切换模块开关
        module.toggle();
        return true;
    }

    /**
     * 检查是否在三点按钮区域内
     */
    public boolean isInSettingsBtn(double mouseX, double mouseY) {
        if (!hasSettings) return false;
        float btnX = x + width - SETTINGS_BTN_SIZE - 4.0f;
        float btnY = y + (height - SETTINGS_BTN_SIZE) / 2.0f;
        return mouseX >= btnX && mouseX <= btnX + SETTINGS_BTN_SIZE &&
               mouseY >= btnY && mouseY <= btnY + SETTINGS_BTN_SIZE;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        boolean enabled = module.isEnabled();

        // 行背景
        if (selected) {
            GuiRender.drawRoundRect(ctx, x, y, width, height, EpsilonTheme.CARD_RADIUS,
                    new Color(30, 30, 30, 180));
        } else if (hovered) {
            GuiRender.drawRoundRect(ctx, x, y, width, height, EpsilonTheme.CARD_RADIUS,
                    new Color(28, 26, 32, 80));
        }

        // 模块名称
        float titleY = y + (height - tr.fontHeight) / 2.0f - 1.0f;
        Color titleColor = enabled ? Color.WHITE : new Color(160, 160, 160);
        GuiRender.drawText(ctx, tr, module.getName(), (int)(x + 8.0f), (int)titleY, titleColor);

        // 按键绑定显示
        String keyText = module.getKeyName();
        if (!"None".equals(keyText) && !"".equals(keyText)) {
            float keyW = tr.getWidth(keyText);
            float keyX = x + width - SETTINGS_BTN_SIZE - 4.0f - GAP - SWITCH_W - GAP - keyW - KEY_PAD;
            float keyH = 16.0f;
            float keyY = y + (height - keyH) / 2.0f;
            GuiRender.drawRoundRect(ctx, keyX, keyY, keyW + 10.0f, keyH, 4.0f,
                    new Color(40, 40, 40, 120));
            GuiRender.drawText(ctx, tr, keyText, (int)(keyX + 5.0f),
                    (int)(keyY + (keyH - tr.fontHeight) / 2.0f), new Color(130, 130, 130));
        }

        // 开关 - 开启时白色/绿色
        float switchX = hasSettings
                ? x + width - SETTINGS_BTN_SIZE - 4.0f - GAP - SWITCH_W
                : x + width - 4.0f - SWITCH_W;
        float switchY = y + (height - SWITCH_H) / 2.0f;
        float toggleProg = enabled ? 1.0f : 0.0f;
        GuiRender.drawSwitch(ctx, switchX, switchY, SWITCH_W, SWITCH_H,
                toggleProg, hovered ? 1.0f : 0.0f);

        // 三点按钮（仅在模块有注册设置时显示）
        if (hasSettings) {
            float btnX = x + width - SETTINGS_BTN_SIZE - 4.0f;
            float btnY = y + (height - SETTINGS_BTN_SIZE) / 2.0f;
            boolean btnHovered = isInSettingsBtn(mouseX, mouseY);

            if (btnHovered) {
                GuiRender.drawRoundRect(ctx, btnX, btnY, SETTINGS_BTN_SIZE, SETTINGS_BTN_SIZE,
                        4.0f, new Color(50, 50, 50, 150));
            }

            // 三点图标
            Color dotColor = btnHovered ? Color.WHITE : new Color(140, 140, 140);
            float dotR = 1.5f;
            float dotX = btnX + SETTINGS_BTN_SIZE / 2.0f;
            float spacing = 4.5f;
            GuiRender.drawRoundRect(ctx, dotX - dotR, btnY + spacing - dotR, dotR * 2, dotR * 2, dotR, dotColor);
            GuiRender.drawRoundRect(ctx, dotX - dotR, btnY + SETTINGS_BTN_SIZE / 2.0f - dotR, dotR * 2, dotR * 2, dotR, dotColor);
            GuiRender.drawRoundRect(ctx, dotX - dotR, btnY + SETTINGS_BTN_SIZE - spacing - dotR, dotR * 2, dotR * 2, dotR, dotColor);
        }
    }
}
