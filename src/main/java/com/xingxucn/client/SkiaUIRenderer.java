package com.xingxucn.client;

import com.xingxucn.client.ui.UIDataManager;
import com.xingxucn.client.ui.UIDataManager.UIModuleItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.ColorHelper;

import java.util.List;

public class SkiaUIRenderer {
    
    private static SkiaUIRenderer instance;
    
    private static final int WINDOW_WIDTH = 320;
    private static final int WINDOW_HEIGHT = 220;
    private static final int SIDEBAR_WIDTH = 80;
    private static final int MODULE_ITEM_HEIGHT = 32;
    private static final int MODULE_ITEM_GAP = 6;
    
    private static final int BG_COLOR = 0xFF121212;
    private static final int SIDEBAR_COLOR = 0xFF1E1E1E;
    private static final int SIDEBAR_SELECTED_COLOR = 0xFF2D2D2D;
    private static final int MODULE_BG_OFF = 0xFF252525;
    private static final int MODULE_BG_ON = 0xFF303030;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0xFFAAAAAA;
    private static final int SWITCH_OFF = 0xFF555555;
    private static final int SWITCH_ON = 0xFF4CAF50;
    private static final int SWITCH_KNOB = 0xFFFFFFFF;
    
    private int windowX = 0, windowY = 0;
    private boolean isOpen = false;
    private long lastClickTime = 0;
    private static final long CLICK_DELAY = 150;
    
    public static SkiaUIRenderer getInstance() {
        if (instance == null) {
            instance = new SkiaUIRenderer();
        }
        return instance;
    }
    
    private SkiaUIRenderer() {}
    
    public void toggleOpen() {
        isOpen = !isOpen;
        System.out.println("[SkiaUIRenderer] UI toggled, isOpen=" + isOpen);
        if (isOpen) {
            UIDataManager.getInstance().refreshModuleItems();
            UIDataManager.getInstance().setScrollY(0);
        }
    }
    
    public boolean isOpen() { return isOpen; }
    
    public void refreshModules() {
        UIDataManager.getInstance().refreshModuleItems();
    }
    
    public void onMessage(String type, Object data) {
        if ("UPDATE_MODULES".equals(type)) {
            UIDataManager.getInstance().refreshModuleItems();
        }
    }
    
    public void render(DrawContext context, MinecraftClient client) {
        System.out.println("[SkiaUIRenderer] render called, isOpen=" + isOpen);
        if (!isOpen) return;
        if (client == null || client.getWindow() == null) return;
        if (context == null) {
            System.out.println("[SkiaUIRenderer] ERROR: context is null!");
            return;
        }
        
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        windowX = (screenWidth - WINDOW_WIDTH) / 2;
        windowY = (screenHeight - WINDOW_HEIGHT) / 2;
        
        renderBackground(context, screenWidth, screenHeight);
        renderWindow(context, client.textRenderer);
        System.out.println("[SkiaUIRenderer] Render completed successfully");
    }
    
    private void renderBackground(DrawContext context, int screenWidth, int screenHeight) {
        context.fill(0, 0, screenWidth, screenHeight, 0x66000000);
    }
    
    private void renderWindow(DrawContext context, TextRenderer textRenderer) {
        context.fill(windowX, windowY, windowX + WINDOW_WIDTH, windowY + WINDOW_HEIGHT, BG_COLOR);
        
        int sidebarX = windowX;
        int sidebarY = windowY;
        
        context.fill(sidebarX, sidebarY, sidebarX + SIDEBAR_WIDTH, sidebarY + WINDOW_HEIGHT, SIDEBAR_COLOR);
        context.fill(sidebarX + SIDEBAR_WIDTH - 1, sidebarY + 15, sidebarX + SIDEBAR_WIDTH, sidebarY + WINDOW_HEIGHT - 15, 0x22FFFFFF);
        
        renderTitle(context, textRenderer, sidebarX, sidebarY);
        renderSidebarCategories(context, textRenderer, sidebarX, sidebarY);
        renderContent(context, textRenderer, sidebarX + SIDEBAR_WIDTH, sidebarY);
    }
    
    private void renderTitle(DrawContext context, TextRenderer textRenderer, int x, int y) {
        drawText(context, textRenderer, "星序", x + 12, y + 14, TEXT_PRIMARY, 1.2f);
    }
    
    private void renderSidebarCategories(DrawContext context, TextRenderer textRenderer, int x, int y) {
        UIDataManager dm = UIDataManager.getInstance();
        List<String> categories = dm.getCategories();
        String currentCategory = dm.getCurrentCategory();
        
        int startY = y + 38;
        int categoryHeight = 28;
        
        for (int i = 0; i < categories.size(); i++) {
            String category = categories.get(i);
            int catY = startY + i * categoryHeight;
            
            boolean isSelected = category.equals(currentCategory);
            
            if (isSelected) {
                context.fill(x + 5, catY, x + SIDEBAR_WIDTH - 5, catY + categoryHeight - 3, SIDEBAR_SELECTED_COLOR);
            }
            
            drawText(context, textRenderer, category, x + 8, catY + 8, isSelected ? TEXT_PRIMARY : TEXT_SECONDARY, 0.9f);
        }
    }
    
    private void renderContent(DrawContext context, TextRenderer textRenderer, int x, int y) {
        UIDataManager dm = UIDataManager.getInstance();
        List<UIModuleItem> modules = dm.getCurrentCategoryModules();
        
        int contentX = x + 8;
        int contentY = y + 10;
        int contentHeight = WINDOW_HEIGHT - 20;
        
        float scrollY = dm.getScrollY();
        int itemY = contentY - (int)scrollY;
        
        for (UIModuleItem module : modules) {
            renderModuleItem(context, textRenderer, contentX, itemY, module);
            itemY += MODULE_ITEM_HEIGHT + MODULE_ITEM_GAP;
        }
        
        float totalHeight = modules.size() * (MODULE_ITEM_HEIGHT + MODULE_ITEM_GAP) - MODULE_ITEM_GAP;
        if (totalHeight > contentHeight) {
            renderScrollbar(context, x + (WINDOW_WIDTH - SIDEBAR_WIDTH) - 12, contentY, contentHeight, totalHeight, scrollY);
        }
    }
    
    private void renderModuleItem(DrawContext context, TextRenderer textRenderer, int x, int y, UIModuleItem module) {
        int width = (WINDOW_WIDTH - SIDEBAR_WIDTH) - 24;
        int height = MODULE_ITEM_HEIGHT;
        
        int bgColor = module.isEnabled() ? MODULE_BG_ON : MODULE_BG_OFF;
        context.fill(x, y, x + width, y + height, bgColor);
        
        drawText(context, textRenderer, module.getName(), x + 10, y + 10, TEXT_PRIMARY, 0.95f);
        
        int switchX = x + width - 42;
        int switchY = y + 8;
        int switchWidth = 34;
        int switchHeight = 16;
        
        int switchColor = module.isEnabled() ? SWITCH_ON : SWITCH_OFF;
        context.fill(switchX, switchY, switchX + switchWidth, switchY + switchHeight, switchColor);
        
        int knobX = module.isEnabled() ? switchX + switchWidth - 14 : switchX + 2;
        int knobY = switchY + 2;
        context.fill(knobX, knobY, knobX + 12, knobY + 12, SWITCH_KNOB);
    }
    
    private void renderScrollbar(DrawContext context, int x, int y, int viewHeight, float totalHeight, float scrollY) {
        int barWidth = 4;
        int barHeight = (int)(viewHeight * ((float)viewHeight / totalHeight));
        int barY = y + (int)((scrollY / (totalHeight - viewHeight)) * (viewHeight - barHeight));
        
        context.fill(x, y, x + barWidth, y + viewHeight, 0x22FFFFFF);
        context.fill(x, barY, x + barWidth, barY + barHeight, 0x66FFFFFF);
    }
    
    private void drawText(DrawContext context, TextRenderer textRenderer, String text, int x, int y, int color, float scale) {
        context.drawText(textRenderer, Text.of(text), x, y, color, false);
    }
    
    private void drawText(DrawContext context, TextRenderer textRenderer, String text, int x, int y, int color) {
        drawText(context, textRenderer, text, x, y, color, 1.0f);
    }
    
    public boolean handleClick(int mouseX, int mouseY, int button) {
        System.out.println("[SkiaUIRenderer] handleClick called: " + mouseX + "," + mouseY + " button=" + button);
        if (!isOpen) return false;
        
        long now = System.currentTimeMillis();
        if (now - lastClickTime < CLICK_DELAY) return false;
        lastClickTime = now;
        
        UIDataManager dm = UIDataManager.getInstance();
        
        int sidebarX = windowX;
        int sidebarY = windowY;
        
        if (mouseX >= sidebarX && mouseX <= sidebarX + SIDEBAR_WIDTH) {
            List<String> categories = dm.getCategories();
            int startY = sidebarY + 38;
            int categoryHeight = 28;
            
            for (int i = 0; i < categories.size(); i++) {
                int catY = startY + i * categoryHeight;
                if (mouseY >= catY && mouseY <= catY + categoryHeight) {
                    dm.setCurrentCategory(categories.get(i));
                    playClick();
                    System.out.println("[SkiaUIRenderer] Category selected: " + categories.get(i));
                    return true;
                }
            }
        }
        
        int contentX = sidebarX + SIDEBAR_WIDTH + 8;
        int contentY = sidebarY + 10;
        
        if (mouseX >= contentX - 2 && mouseX <= contentX + (WINDOW_WIDTH - SIDEBAR_WIDTH) - 14) {
            List<UIModuleItem> modules = dm.getCurrentCategoryModules();
            float scrollY = dm.getScrollY();
            int itemY = contentY - (int)scrollY;
            
            for (UIModuleItem module : modules) {
                if (mouseY >= itemY && mouseY <= itemY + MODULE_ITEM_HEIGHT) {
                    module.toggle();
                    playClick();
                    System.out.println("[SkiaUIRenderer] Module toggled: " + module.getName() + " enabled=" + module.isEnabled());
                    return true;
                }
                itemY += MODULE_ITEM_HEIGHT + MODULE_ITEM_GAP;
            }
        }
        
        System.out.println("[SkiaUIRenderer] No hit");
        return false;
    }
    
    public void handleMouseScroll(int mouseX, int mouseY, double amount) {
        if (!isOpen) return;
        
        UIDataManager dm = UIDataManager.getInstance();
        List<UIModuleItem> modules = dm.getCurrentCategoryModules();
        
        int contentHeight = WINDOW_HEIGHT - 20;
        float totalHeight = modules.size() * (MODULE_ITEM_HEIGHT + MODULE_ITEM_GAP) - MODULE_ITEM_GAP;
        
        if (totalHeight <= contentHeight) return;
        
        float newScrollY = dm.getScrollY() - (float)(amount * 25);
        newScrollY = Math.max(0, Math.min(newScrollY, totalHeight - contentHeight));
        dm.setScrollY(newScrollY);
    }
    
    public void handleKeyTyped(char typedChar, int keyCode) {}
    
    private void playClick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }
}
