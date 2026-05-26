package com.xingxucn.client.gui.panel;

import com.xingxucn.client.gui.component.ModuleRow;
import com.xingxucn.client.gui.framework.Panel;
import com.xingxucn.client.gui.framework.PanelScreen;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.state.GuiState;
import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * 模块列表面板 - 右侧显示当前分类下的所有功能模块
 */
public class ModuleListPanel extends Panel {

    private static final float ROW_H = 36.0f;
    private static final float ROW_GAP = 3.0f;
    private static final float PAD = 8.0f;
    private static final float HEADER_H = 32.0f;

    private final PanelScreen parent;
    private final GuiState state;
    private float scroll = 0.0f;
    private float maxScroll = 0.0f;

    private final List<ModuleRow> rows = new ArrayList<>();
    private String lastCategory = "";

    public ModuleListPanel(PanelScreen parent, GuiState state, float x, float y, float width, float height) {
        super(x, y, width, height);
        this.parent = parent;
        this.state = state;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !contains(mouseX, mouseY)) return false;
        // 交给 handleClick 统一处理
        return handleClick(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!contains(mouseX, mouseY)) return false;
        float totalH = rows.size() * (ROW_H + ROW_GAP) + PAD * 2.0f + HEADER_H;
        maxScroll = Math.max(0.0f, totalH - height);
        scroll = clamp(scroll - (float) vertical * 6.0f, maxScroll);
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // 检查分类变化，重建行
        String cat = state.getSelectedCategory();
        if (!cat.equals(lastCategory)) {
            lastCategory = cat;
            buildRows();
            scroll = 0.0f;
        }

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float totalH = rows.size() * (ROW_H + ROW_GAP) + PAD * 2.0f + HEADER_H;
        maxScroll = Math.max(0.0f, totalH - height);
        scroll = clamp(scroll, maxScroll);

        // 顶部标题
        GuiRender.drawText(ctx, tr, cat, (int)(x + PAD + 4.0f),
                (int)(y + PAD + (HEADER_H - tr.fontHeight) / 2.0f), new Color(220, 220, 220));

        // 模块行 - 添加裁切防止超出
        float startY = y + PAD + HEADER_H - scroll;
        float rowX = x + PAD;
        float rowW = width - PAD * 2.0f;

        // 计算裁切区域（内容区域，不包括标题）
        float contentTop = y + PAD + HEADER_H;
        float contentBottom = y + height;

        // 启用裁切
        int scissorX = (int)(x * 1.0); // 窗口坐标
        int scissorY = (int)(MinecraftClient.getInstance().getWindow().getHeight() - contentBottom * 1.0);
        int scissorW = (int)(width * 1.0);
        int scissorH = (int)((contentBottom - contentTop) * 1.0);

        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(scissorX, scissorY, scissorW, scissorH);

        for (int i = 0; i < rows.size(); i++) {
            float iy = startY + i * (ROW_H + ROW_GAP);
            ModuleRow row = rows.get(i);
            row.setPos(rowX, iy);
            row.setSize(rowW, ROW_H);
            row.render(ctx, mouseX, mouseY, delta);
        }

        // 禁用裁切
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // 滚动条（在裁切区域外绘制）
        if (maxScroll > 0.5f) {
            float ratio = (height - PAD * 2.0f) / totalH;
            float sbH = Math.max(14.0f, (height - PAD * 2.0f) * ratio);
            float prog = maxScroll > 0 ? scroll / maxScroll : 0;
            float sbY = y + PAD + (height - PAD * 2.0f - sbH) * prog;
            GuiRender.drawRoundRect(ctx, x + width - 4.0f, sbY, 2.0f, sbH, 1.0f,
                    new Color(100, 100, 100, 80));
        }
    }

    private void buildRows() {
        rows.clear();
        GameModule selected = state.getSelectedModule();
        for (GameModule module : state.getVisibleModules()) {
            ModuleRow row = new ModuleRow(0, 0, 0, module, module.equals(selected));
            rows.add(row);
        }
    }

    /**
     * 处理左键点击：行点击=切换开关，三点按钮=打开设置面板
     */
    public boolean handleClick(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) return false;

        float startY = y + PAD + HEADER_H - scroll;
        for (int i = 0; i < rows.size(); i++) {
            float iy = startY + i * (ROW_H + ROW_GAP);
            if (mouseX >= x + PAD && mouseX <= x + width - PAD && mouseY >= iy && mouseY <= iy + ROW_H) {
                ModuleRow row = rows.get(i);
                if (row == null) continue;

                // 三点按钮 - 独立碰撞检测
                if (row.isInSettingsBtn(mouseX, mouseY)) {
                    parent.openSettings(row.getModule());
                    return true;
                }

                // 点击行本身 - 切换模块开关
                row.getModule().toggle();
                return true;
            }
        }
        return false;
    }

    /**
     * 查找鼠标位置对应的模块
     */
    public GameModule findModuleAt(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) return null;
        float startY = y + PAD + HEADER_H - scroll;
        for (int i = 0; i < rows.size(); i++) {
            float iy = startY + i * (ROW_H + ROW_GAP);
            if (mouseX >= x + PAD && mouseX <= x + width - PAD && mouseY >= iy && mouseY <= iy + ROW_H) {
                ModuleRow row = rows.get(i);
                return row != null ? row.getModule() : null;
            }
        }
        return null;
    }

    private float clamp(float v, float max) {
        return Math.clamp(v, 0.0f, max);
    }
}
