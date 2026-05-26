package com.xingxucn.client.ui;

import com.xingxucn.client.modules.GameModule;
import com.xingxucn.client.modules.ModuleManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UIDataManager {
    
    private static UIDataManager instance;
    
    private List<UIModuleItem> moduleItems = new ArrayList<>();
    private List<String> categories = new ArrayList<>();
    private String currentCategory = null;
    private float scrollY = 0;
    
    public static UIDataManager getInstance() {
        if (instance == null) {
            instance = new UIDataManager();
        }
        return instance;
    }
    
    private UIDataManager() {
        refreshModuleItems();
    }
    
    public void refreshModuleItems() {
        moduleItems.clear();
        categories.clear();
        
        Map<String, List<UIModuleItem>> categoryMap = new HashMap<>();
        
        for (GameModule module : ModuleManager.getModules()) {
            UIModuleItem item = new UIModuleItem(module);
            String category = module.getCategory();
            
            if (!categoryMap.containsKey(category)) {
                categoryMap.put(category, new ArrayList<>());
            }
            categoryMap.get(category).add(item);
        }
        
        categories.addAll(categoryMap.keySet());
        
        if (!categories.isEmpty()) {
            currentCategory = categories.get(0);
        }
        
        for (String category : categories) {
            moduleItems.addAll(categoryMap.get(category));
        }
    }
    
    public List<String> getCategories() {
        return categories;
    }
    
    public String getCurrentCategory() {
        return currentCategory;
    }
    
    public void setCurrentCategory(String category) {
        this.currentCategory = category;
        this.scrollY = 0;
    }
    
    public List<UIModuleItem> getModulesByCategory(String category) {
        List<UIModuleItem> result = new ArrayList<>();
        for (UIModuleItem item : moduleItems) {
            if (item.getCategory().equals(category)) {
                result.add(item);
            }
        }
        return result;
    }
    
    public List<UIModuleItem> getCurrentCategoryModules() {
        return getModulesByCategory(currentCategory);
    }
    
    public float getScrollY() {
        return scrollY;
    }
    
    public void setScrollY(float scrollY) {
        this.scrollY = scrollY;
    }
    
    public String getVersion() { return "2.0.0"; }
    
    public static class UIModuleItem {
        private final GameModule module;
        private boolean enabled;
        
        public UIModuleItem(GameModule module) {
            this.module = module;
            this.enabled = module.isEnabled();
        }
        
        public String getName() { return module.getName(); }
        public String getCategory() { return module.getCategory(); }
        public boolean isEnabled() { return enabled; }
        public void toggle() {
            enabled = !enabled;
            module.setEnabled(enabled);
        }
    }
}
