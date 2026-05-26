package com.xingxucn.client.gui.state;

import com.xingxucn.client.modules.GameModule;
import com.xingxucn.client.modules.ModuleManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * GUI状态管理，保存当前选中的分类、模块、搜索、滚动等信息。
 */
public class GuiState {

    public enum SortMode {
        NAME,
        ENABLED_FIRST
    }

    private String selectedCategory = "";
    private GameModule selectedModule;
    private String searchQuery = "";
    private SortMode sortMode = SortMode.NAME;
    private boolean sidebarExpanded;
    private float moduleScroll;
    private float detailScroll;
    private float maxModuleScroll;
    private float maxDetailScroll;
    private float settingsScroll;
    private float maxSettingsScroll;

    public GuiState() {
        ensureValidSelection();
    }

    public String getSelectedCategory() {
        // 如果当前选择的分类为空或不存在，自动选择第一个
        List<String> categories = getCategories();
        if (categories.isEmpty()) return "";
        if (selectedCategory.isEmpty() || !categories.contains(selectedCategory)) {
            selectedCategory = categories.getFirst();
        }
        return selectedCategory;
    }

    public void setSelectedCategory(String category) {
        // 确保选择的分类存在
        List<String> categories = getCategories();
        if (categories.isEmpty() || !categories.contains(category)) {
            if (!categories.isEmpty()) {
                selectedCategory = categories.getFirst();
            }
            moduleScroll = 0.0f;
            ensureValidSelection();
            return;
        }
        selectedCategory = category;
        moduleScroll = 0.0f;
        ensureValidSelection();
    }

    public GameModule getSelectedModule() {
        ensureValidSelection();
        return selectedModule;
    }

    public void setSelectedModule(GameModule module) {
        selectedModule = module;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery == null ? "" : searchQuery;
        moduleScroll = 0.0f;
        ensureValidSelection();
    }

    public SortMode getSortMode() {
        return sortMode;
    }

    public void setSortMode(SortMode sortMode) {
        this.sortMode = sortMode == null ? SortMode.NAME : sortMode;
    }

    public boolean isSidebarExpanded() {
        return sidebarExpanded;
    }

    public void setSidebarExpanded(boolean expanded) {
        this.sidebarExpanded = expanded;
    }

    public void toggleSidebarExpanded() {
        sidebarExpanded = !sidebarExpanded;
    }

    public List<GameModule> getVisibleModules() {
        // 使用 getSelectedCategory() 确保自动选择第一个分类
        String currentCategory = getSelectedCategory();
        String loweredSearch = searchQuery.toLowerCase();
        List<GameModule> modules = new ArrayList<>(ModuleManager.getModules().stream()
                .filter(module -> module.getCategory().equals(currentCategory))
                .filter(module -> loweredSearch.isBlank() || matchesSearch(module, loweredSearch))
                .sorted(getComparator())
                .toList());

        if (!modules.isEmpty() && (selectedModule == null || !modules.contains(selectedModule))) {
            selectedModule = modules.getFirst();
        }

        return modules;
    }

    public List<String> getCategories() {
        return ModuleManager.getModules().stream()
                .map(GameModule::getCategory)
                .distinct()
                .sorted()
                .toList();
    }

    public float getModuleScroll() { return moduleScroll; }

    public void scrollModules(double amount) {
        moduleScroll = clampScroll(moduleScroll + (float) amount, maxModuleScroll);
    }

    public void setModuleScroll(float scroll) {
        this.moduleScroll = clampScroll(scroll, maxModuleScroll);
    }

    public float getMaxModuleScroll() { return maxModuleScroll; }

    public void setMaxModuleScroll(float max) {
        this.maxModuleScroll = Math.max(0.0f, max);
        moduleScroll = clampScroll(moduleScroll, this.maxModuleScroll);
    }

    public float getDetailScroll() { return detailScroll; }

    public void scrollDetail(double amount) {
        detailScroll = clampScroll(detailScroll + (float) amount, maxDetailScroll);
    }

    public void setDetailScroll(float scroll) {
        this.detailScroll = clampScroll(scroll, maxDetailScroll);
    }

    public float getMaxDetailScroll() { return maxDetailScroll; }

    public void setMaxDetailScroll(float max) {
        this.maxDetailScroll = Math.max(0.0f, max);
        detailScroll = clampScroll(detailScroll, this.maxDetailScroll);
    }

    public float getSettingsScroll() { return settingsScroll; }

    public void scrollSettings(double amount) {
        settingsScroll = clampScroll(settingsScroll + (float) amount, maxSettingsScroll);
    }

    public void setSettingsScroll(float scroll) {
        this.settingsScroll = clampScroll(scroll, maxSettingsScroll);
    }

    public float getMaxSettingsScroll() { return maxSettingsScroll; }

    public void setMaxSettingsScroll(float max) {
        this.maxSettingsScroll = Math.max(0.0f, max);
        settingsScroll = clampScroll(settingsScroll, this.maxSettingsScroll);
    }

    private void ensureValidSelection() {
        // 先确保分类有效
        getSelectedCategory();
        String currentCategory = selectedCategory;
        String loweredSearch = searchQuery.toLowerCase();
        List<GameModule> modules = ModuleManager.getModules().stream()
                .filter(module -> module.getCategory().equals(currentCategory))
                .filter(module -> loweredSearch.isBlank() || matchesSearch(module, loweredSearch))
                .sorted(getComparator())
                .toList();
        if (modules.isEmpty()) {
            selectedModule = null;
            return;
        }
        if (!modules.contains(selectedModule)) {
            selectedModule = modules.getFirst();
        }
    }

    private Comparator<GameModule> getComparator() {
        Comparator<GameModule> comparator = Comparator.comparing(GameModule::getName);
        if (sortMode == SortMode.ENABLED_FIRST) {
            comparator = Comparator.comparing(GameModule::isEnabled).reversed().thenComparing(GameModule::getName);
        }
        return comparator;
    }

    private boolean matchesSearch(GameModule module, String loweredSearch) {
        return module.getName().toLowerCase().contains(loweredSearch)
                || module.getDescription().toLowerCase().contains(loweredSearch)
                || module.getCategory().toLowerCase().contains(loweredSearch);
    }

    private float clampScroll(float scroll, float maxScroll) {
        return Math.clamp(scroll, 0, maxScroll);
    }
}
