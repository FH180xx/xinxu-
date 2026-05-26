package com.xingxucn.client.gui.framework;

/**
 * 组件基类 - 位置、尺寸、hover、点击状态管理。
 */
public abstract class Component {

    protected float x, y, width, height;
    protected boolean hovered;
    protected boolean clicked;

    public Component(float x, float y, float width, float height) {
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

    public boolean isHovered() { return hovered; }
    public boolean isClicked() { return clicked; }

    public boolean contains(double mx, double my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public float right() { return x + width; }
    public float bottom() { return y + height; }
    public float centerX() { return x + width / 2.0f; }
    public float centerY() { return y + height / 2.0f; }

    /**
     * 更新hover状态
     */
    public void updateHover(double mouseX, double mouseY) {
        this.hovered = contains(mouseX, mouseY);
    }

    /**
     * 处理鼠标点击
     */
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && contains(mouseX, mouseY)) {
            this.clicked = true;
            return true;
        }
        return false;
    }

    /**
     * 处理鼠标释放
     */
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.clicked) {
            this.clicked = false;
            return true;
        }
        return false;
    }

    /**
     * 处理鼠标拖拽
     */
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return false;
    }

    /**
     * 处理按键
     */
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    /**
     * 处理字符输入
     */
    public boolean charTyped(char chr, int modifiers) {
        return false;
    }

    /**
     * 渲染组件
     */
    public abstract void render(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta);
}
