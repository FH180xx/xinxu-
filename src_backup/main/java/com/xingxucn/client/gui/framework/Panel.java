package com.xingxucn.client.gui.framework;

import java.util.ArrayList;
import java.util.List;

/**
 * 面板基类 - 管理子组件、事件传递和布局。
 */
public abstract class Panel {

    protected float x, y, width, height;
    protected final List<Component> children = new ArrayList<>();

    public Panel(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }

    public void setPos(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public void addComponent(Component child) {
        children.add(child);
    }

    public void removeComponent(Component child) {
        children.remove(child);
    }

    public List<Component> getChildren() {
        return children;
    }

    public boolean contains(double mx, double my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public float right() { return x + width; }
    public float bottom() { return y + height; }

    /**
     * 将鼠标事件传递给子组件（从后向前，优先处理最上层的组件）
     */
    protected boolean routeMouseEventToChildren(double mouseX, double mouseY, int button, MouseAction action) {
        for (int i = children.size() - 1; i >= 0; i--) {
            Component child = children.get(i);
            switch (action) {
                case CLICK -> {
                    if (child.mouseClicked(mouseX, mouseY, button)) return true;
                }
                case RELEASE -> {
                    if (child.mouseReleased(mouseX, mouseY, button)) return true;
                }
            }
        }
        return false;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return routeMouseEventToChildren(mouseX, mouseY, button, MouseAction.CLICK);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return routeMouseEventToChildren(mouseX, mouseY, button, MouseAction.RELEASE);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        return false;
    }

    /**
     * 更新所有子组件的hover状态
     */
    protected void updateChildrenHover(double mouseX, double mouseY) {
        for (Component child : children) {
            child.updateHover(mouseX, mouseY);
        }
    }

    /**
     * 渲染面板及其子组件
     */
    public void render(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
        updateChildrenHover(mouseX, mouseY);
        renderBackground(ctx, mouseX, mouseY, delta);
        for (Component child : children) {
            child.render(ctx, mouseX, mouseY, delta);
        }
        renderForeground(ctx, mouseX, mouseY, delta);
    }

    protected void renderBackground(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    protected void renderForeground(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    protected enum MouseAction {
        CLICK, RELEASE
    }
}
