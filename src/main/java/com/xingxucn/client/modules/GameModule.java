package com.xingxucn.client.modules;

import com.xingxucn.client.gui.component.ExpandableGroup;
import com.xingxucn.client.gui.framework.ComponentRegistry;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public abstract class GameModule {
    private String name;
    private String description;
    private String category;
    private boolean enabled;
    private List<Setting> settings = new ArrayList<>();

    // 按键绑定
    protected int keyCode = GLFW.GLFW_KEY_UNKNOWN;
    protected String keyName = "无";

    // 组件注册
    protected List<Consumer<ComponentRegistry>> componentBuilders = new ArrayList<>();
    protected Map<String, Object> savedSettings = new HashMap<>();

    // 保存注册时设置的回调，用于加载配置时自动应用
    protected Map<String, Consumer<Double>> sliderCallbacks = new HashMap<>();
    protected Map<String, IntConsumer> dropdownCallbacks = new HashMap<>();
    protected Map<String, Consumer<Boolean>> toggleCallbacks = new HashMap<>();
    protected Map<String, Consumer<java.util.Set<Integer>>> checkboxCallbacks = new HashMap<>();

    public GameModule(String name, String description, String category) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = false;
        initSettings();
    }

    public GameModule(String name, String description) {
        this(name, description, "Misc");
    }

    /**
     * 子类重写此方法来初始化设置
     */
    protected void initSettings() {}

    public MinecraftClient getClient() {
        return MinecraftClient.getInstance();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        try {
            this.enabled = enabled;
            if (enabled) {
                onEnable();
            } else {
                onDisable();
            }
            // 保存启用状态
            try {
                Class<?> xingxuClass = Class.forName("com.xingxucn.client.XingXuCNClient");
                java.lang.reflect.Method saveMethod = xingxuClass.getMethod("saveModuleConfig",
                        String.class, boolean.class, int.class, String.class, java.util.Map.class);
                saveMethod.invoke(null, name, enabled, keyCode, keyName, savedSettings);
                System.out.println("[GameModule] Saved config for module: " + name + ", enabled=" + enabled);
            } catch (Exception e) {
                System.err.println("[GameModule] Failed to save config for " + name + ": " + e.getClass().getName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
            this.enabled = false;
            System.err.println("[GameModule] Failed to set enabled state for " + name + ": " + e.getMessage());
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public abstract void onEnable();
    public abstract void onDisable();
    public abstract void onTick();

    /**
     * 按键触发回调（子类可重写）
     * 默认实现：切换模块开关状态
     */
    public void onKeyPress() {
        toggle();
    }

    // ===== 设置相关 =====
    public List<Setting> getSettings() {
        return settings;
    }

    protected void addSetting(Setting setting) {
        settings.add(setting);
    }

    public Setting getSetting(String name) {
        for (Setting s : settings) {
            if (s.getName().equals(name)) return s;
            if (s instanceof ExpandableSetting) {
                for (Setting child : ((ExpandableSetting) s).getChildren()) {
                    if (child.getName().equals(name)) return child;
                }
            }
        }
        return null;
    }

    /**
     * 获取所有可见的扁平设置列表（展开可展开项）
     */
    public List<Setting> getVisibleSettings() {
        List<Setting> result = new ArrayList<>();
        for (Setting s : settings) {
            if (!s.isVisible()) continue;
            result.add(s);
            if (s instanceof ExpandableSetting && ((ExpandableSetting) s).isExpanded()) {
                for (Setting child : ((ExpandableSetting) s).getChildren()) {
                    if (child.isVisible()) {
                        result.add(child);
                    }
                }
            }
        }
        return result;
    }

    // ===== 按键绑定 =====

    public int getKeyCode() {
        return keyCode;
    }

    public String getKeyName() {
        return keyName;
    }

    public void setKeyBind(int keyCode, String keyName) {
        this.keyCode = keyCode;
        this.keyName = keyName;
    }

    /**
     * 设置按键绑定并立即保存配置（供UI调用）
     */
    public void setKeyBindWithSave(int keyCode, String keyName) {
        this.keyCode = keyCode;
        this.keyName = keyName;
        saveKeyBindConfig();
    }

    /**
     * 保存按键绑定配置到JSON
     */
    private void saveKeyBindConfig() {
        try {
            Class<?> xingXuCNClientClass = Class.forName("com.xingxucn.client.XingXuCNClient");
            java.lang.reflect.Method saveMethod = xingXuCNClientClass.getMethod("saveModuleConfig",
                    String.class, boolean.class, int.class, String.class, java.util.Map.class);
            saveMethod.invoke(null, name, enabled, keyCode, keyName, savedSettings);
        } catch (Exception e) {
            System.err.println("[GameModule] Failed to save key bind config: " + e.getMessage());
        }
    }

    // ===== 配置保存/加载 =====

    /**
     * 从保存的配置中设置一个值，并触发对应的回调
     */
    public void setSettingValue(String key, Object value) {
        savedSettings.put(key, value);
        applySetting(key, value);
    }

    /**
     * 应用一个设置值到模块变量
     */
    private void applySetting(String key, Object value) {
        if (value instanceof Number && sliderCallbacks.containsKey(key)) {
            sliderCallbacks.get(key).accept(((Number) value).doubleValue());
        } else if (value instanceof Number && dropdownCallbacks.containsKey(key)) {
            dropdownCallbacks.get(key).accept(((Number) value).intValue());
        } else if (value instanceof Boolean && toggleCallbacks.containsKey(key)) {
            toggleCallbacks.get(key).accept((Boolean) value);
        } else if (value instanceof Color && checkboxCallbacks.containsKey(key)) {
            // Color values stored as integer RGBA
        }
    }

    /**
     * 获取保存的配置值
     */
    public Object getSavedSetting(String key, Object defaultValue) {
        return savedSettings.getOrDefault(key, defaultValue);
    }

    /**
     * 获取所有保存的设置
     */
    public Map<String, Object> getSavedSettings() {
        return savedSettings;
    }

    /**
     * 从保存的配置重新应用到所有模块变量
     */
    public void applyAllSettings() {
        for (Map.Entry<String, Object> entry : savedSettings.entrySet()) {
            applySetting(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 获取模块名称（用于配置）
     */
    public String getConfigName() {
        return name;
    }

    // ===== 组件注册 =====

    public List<Consumer<ComponentRegistry>> getComponentBuilders() {
        return componentBuilders;
    }

    /**
     * 判断是否有任何注册的设置项
     */
    public boolean hasSettings() {
        return componentBuilders != null && !componentBuilders.isEmpty();
    }

    /**
     * 注册下拉列表（单选）
     */
    protected void registerDropdown(String label, String[] options, IntConsumer onChanged) {
        dropdownCallbacks.put(label, onChanged);
        componentBuilders.add(reg -> reg.addDropdown(label, options, onChanged));
    }

    /**
     * 注册多选框
     */
    protected void registerCheckboxGroup(String label, String[] options, Consumer<java.util.Set<Integer>> onChanged) {
        checkboxCallbacks.put(label, onChanged);
        componentBuilders.add(reg -> reg.addCheckboxGroup(label, options, onChanged));
    }

    /**
     * 注册数值滑块
     */
    protected void registerSlider(String label, double min, double max, double defaultValue, Consumer<Double> onChanged) {
        sliderCallbacks.put(label, onChanged);
        componentBuilders.add(reg -> reg.addSlider(label, min, max, defaultValue, onChanged));
    }

    /**
     * 注册数值滑块（带依赖可见性）
     */
    protected void registerSlider(String label, double min, double max, double defaultValue, Consumer<Double> onChanged, Setting.Dependency dependency) {
        sliderCallbacks.put(label, onChanged);
        componentBuilders.add(reg -> reg.addSlider(label, min, max, defaultValue, onChanged, dependency));
    }

    /**
     * 注册开关切换
     */
    protected void registerToggle(String label, boolean defaultValue, Consumer<Boolean> onChanged) {
        toggleCallbacks.put(label, onChanged);
        componentBuilders.add(reg -> reg.addToggle(label, defaultValue, onChanged));
    }

    /**
     * 注册颜色选择器
     */
    protected void registerColor(String label, Color defaultValue, Consumer<Color> onChanged) {
        // 暂时通过toggle模拟，后续添加完整颜色选择器支持
    }

    /**
     * 注册可展开分组（回调中可添加子组件）
     */
    protected void registerExpandable(String label, Consumer<ExpandableGroup> onGroupReady) {
        componentBuilders.add(reg -> {
            ExpandableGroup group = reg.addExpandable(label);
            onGroupReady.accept(group);
        });
    }
}
