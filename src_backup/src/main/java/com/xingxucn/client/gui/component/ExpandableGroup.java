package com.xingxucn.client.gui.component;

import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.render.GuiRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * 可展开/折叠组件组 - 点击标题展开或折叠子组件
 */
public class ExpandableGroup extends Component {

    private final String label;
    private boolean expanded;
    private final List<Component> children = new ArrayList<>();
    private float hoverProgress;

    private static final float HEADER_H = 32.0f;
    private static final float ITEM_GAP = 2.0f;

    public ExpandableGroup(float x, float y, float width, String label) {
        super(x, y, width, HEADER_H);
        this.label = label;
        this.expanded = false;
        this.hoverProgress = 0.0f;
    }

    /**
     * 添加子组件，由外部在注册回调中调用
     */
    public void addChild(Component child) {
        children.add(child);
        updateHeight();
    }

    /**
     * 获取子组件列表，供外部注册器使用
     */
    public List<Component> getChildren() {
        return children;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
        updateHeight();
    }

    private void updateHeight() {
        float h = HEADER_H;
        if (expanded) {
            for (Component c : children) {
                h += c.getHeight() + ITEM_GAP;
            }
        }
        this.height = h;
    }

    @Override
    public void updateHover(double mouseX, double mouseY) {
        super.updateHover(mouseX, mouseY);
        this.hoverProgress = hovered ? 1.0f : 0.0f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            // 检查是否点击了展开区域
            float headerBottom = y + HEADER_H;
            if (mouseY < headerBottom) {
                // 点击标题行 - 展开/折叠
                expanded = !expanded;
                updateHeight();
                return true;
            }
            // 子组件处理
            float childY = headerBottom;
            for (Component c : children) {
                // 临时设置子组件位置用于点击检测
                c.setPos(c.getX(), childY);
                childY += c.getHeight() + ITEM_GAP;
                if (c.mouseClicked(mouseX, mouseY, button)) return true;
            }
        }
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // 背景（整个组）
        Color bg = hovered ? new Color(28, 28, 28) : new Color(20, 20, 20);
        GuiRender.drawRoundRect(ctx, x, y, width, height, 5.0f, bg);

        // 标题行背景（区分）
        Color headerBg = hovered ? new Color(35, 35, 35) : new Color(24, 24, 24);
        GuiRender.drawRoundRect(ctx, x, y, width, HEADER_H, 5.0f, headerBg);

        // 标题文字
        GuiRender.drawText(ctx, tr, label, (int) (x + 8.0f), (int) (y + (HEADER_H - tr.fontHeight) / 2.0f),
                new Color(220, 220, 220));

        // 展开箭头
        String arrow = expanded ? "\u25B2" : "\u25BC";
        float arrowW = tr.getWidth(arrow);
        GuiRender.drawText(ctx, tr, arrow,
                (int) (x + width - 8.0f - arrowW),
                (int) (y + (HEADER_H - tr.fontHeight) / 2.0f),
                new Color(120, 120, 120));

        // 渲染子组件
        if (expanded) {
            float childY = y + HEADER_H;
            for (Component c : children) {
                c.setPos(c.getX(), childY);
                childY += c.getHeight() + ITEM_GAP;
                c.render(ctx, mouseX, mouseY, delta);
                c.updateHover(mouseX, mouseY);
            }
        }
    }
}
