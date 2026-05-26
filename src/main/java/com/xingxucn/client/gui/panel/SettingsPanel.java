package com.xingxucn.client.gui.panel;

import com.xingxucn.client.XingXuCNClient;
import com.xingxucn.client.gui.component.CheckboxGroup;
import com.xingxucn.client.gui.component.ColorPicker;
import com.xingxucn.client.gui.component.Dropdown;
import com.xingxucn.client.gui.component.ExpandableGroup;
import com.xingxucn.client.gui.component.KeyBindPopup;
import com.xingxucn.client.gui.component.KeyBindRow;
import com.xingxucn.client.gui.component.SliderRow;
import com.xingxucn.client.gui.component.ToggleRow;
import com.xingxucn.client.gui.framework.Component;
import com.xingxucn.client.gui.framework.ComponentRegistry;
import com.xingxucn.client.gui.render.GuiRender;
import com.xingxucn.client.gui.theme.EpsilonTheme;
import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * 设置面板 - 覆盖整个主面板，显示模块的按键绑定和注册设置
 */
public class SettingsPanel extends Component implements ComponentRegistry {

    private GameModule module;
    private float x, y, width, height;
    private final List<Component> components = new ArrayList<>();
    private final List<SettingEntry> settingEntries = new ArrayList<>();
    private float contentHeight = 0.0f;
    private float scroll = 0.0f;
    private float maxScroll = 0.0f;
    private boolean open = false;
    private KeyBindPopup keyBindPopup = null;
    private long lastConfigReloadTime = 0;
    private static final long CONFIG_RELOAD_INTERVAL = 1000; // 1秒重新读取配置

    // 布局常量
    private static final float PAD = 10.0f;
    private static final float HEADER_H = 36.0f;
    private static final float ITEM_GAP = 6.0f;
    private static final float BACK_BTN_SIZE = 24.0f;
    private static final float KEYBIND_H = 36.0f;

    // 用于保存设置值
    private static class SettingEntry {
        String label;
        Object value;
        String type; // "slider", "toggle", "dropdown", "checkbox"

        SettingEntry(String label, Object value, String type) {
            this.label = label;
            this.value = value;
            this.type = type;
        }
    }

    public SettingsPanel() {
        super(0, 0, 0, 0);
    }

    public void openAt(float x, float y, float width, float height, GameModule module) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.module = module;
        this.open = true;
        this.scroll = 0.0f;
        this.keyBindPopup = new KeyBindPopup(module);
        this.lastConfigReloadTime = System.currentTimeMillis();
        settingEntries.clear();

        // 从模块的保存配置加载
        Map<String, Object> savedSettings = module.getSavedSettings();
        for (Map.Entry<String, Object> entry : savedSettings.entrySet()) {
            String type = "unknown";
            if (entry.getValue() instanceof Boolean) type = "toggle";
            else if (entry.getValue() instanceof Number) type = "slider";
            else if (entry.getValue() instanceof java.util.List) type = "checkbox";
            settingEntries.add(new SettingEntry(entry.getKey(), entry.getValue(), type));
        }

        buildComponents(savedSettings);
    }

    public void close() {
        // 保存设置
        if (module != null) {
            Map<String, Object> settings = new HashMap<>();
            for (SettingEntry entry : settingEntries) {
                settings.put(entry.label, entry.value);
            }
            XingXuCNClient.saveModuleConfig(
                    module.getConfigName(),
                    module.isEnabled(),
                    module.getKeyCode(),
                    module.getKeyName(),
                    settings
            );
        }

        this.open = false;
        this.module = null;
        this.components.clear();
        this.settingEntries.clear();
        if (keyBindPopup != null) keyBindPopup.close();
        keyBindPopup = null;
    }

    public boolean isOpen() { return open; }
    public KeyBindPopup getKeyBindPopup() { return keyBindPopup; }

    private void buildComponents(Map<String, Object> savedSettings) {
        components.clear();
        if (module == null) return;

        // 按键绑定行
        Component keyBindRow = new KeyBindRow(0, 0, width - PAD * 2.0f, module);
        components.add(keyBindRow);

        // 模块注册的设置
        List<Consumer<ComponentRegistry>> builders = module.getComponentBuilders();
        if (builders != null && !builders.isEmpty()) {
            for (Consumer<ComponentRegistry> builder : builders) {
                builder.accept(this);
            }
        }

        // 计算总内容高度
        contentHeight = PAD * 2.0f + HEADER_H;
        contentHeight += KEYBIND_H + ITEM_GAP;
        for (Component c : components) {
            contentHeight += c.getHeight() + ITEM_GAP;
        }
        maxScroll = Math.max(0.0f, contentHeight - (height - HEADER_H));
    }

    public void addDropdown(String label, String[] options, IntConsumer onChanged) {
        // 加载保存的值
        int savedIndex = 0;
        for (SettingEntry entry : settingEntries) {
            if (entry.label.equals(label) && entry.value instanceof Number) {
                savedIndex = ((Number) entry.value).intValue();
                break;
            }
        }

        Dropdown dd = new Dropdown(0, 0, width - PAD * 2.0f, label, options, idx -> {
            // 保存值
            boolean found = false;
            for (SettingEntry entry : settingEntries) {
                if (entry.label.equals(label)) {
                    entry.value = idx;
                    found = true;
                    break;
                }
            }
            if (!found) settingEntries.add(new SettingEntry(label, idx, "dropdown"));
            if (onChanged != null) onChanged.accept(idx);

            // 立即保存到 JSON
            if (module != null) {
                module.setSettingValue(label, idx);
                XingXuCNClient.saveModuleConfig(
                        module.getConfigName(),
                        module.isEnabled(),
                        module.getKeyCode(),
                        module.getKeyName(),
                        module.getSavedSettings()
                );
            }
        });
        components.add(dd);
    }

    public void addCheckboxGroup(String label, String[] options, Consumer<java.util.Set<Integer>> onChanged) {
        CheckboxGroup cg = new CheckboxGroup(0, 0, width - PAD * 2.0f, label, options, val -> {
            boolean found = false;
            for (SettingEntry entry : settingEntries) {
                if (entry.label.equals(label)) {
                    entry.value = new ArrayList<>(val);
                    found = true;
                    break;
                }
            }
            if (!found) settingEntries.add(new SettingEntry(label, new ArrayList<>(val), "checkbox"));
            if (onChanged != null) onChanged.accept(val);

            // 立即保存到 JSON
            if (module != null) {
                module.setSettingValue(label, new ArrayList<>(val));
                XingXuCNClient.saveModuleConfig(
                        module.getConfigName(),
                        module.isEnabled(),
                        module.getKeyCode(),
                        module.getKeyName(),
                        module.getSavedSettings()
                );
            }
        });
        components.add(cg);
    }

    public void addSlider(String label, double min, double max, double defaultValue, Consumer<Double> onChanged) {
        // 加载保存的值
        double savedValue = defaultValue;
        for (SettingEntry entry : settingEntries) {
            if (entry.label.equals(label) && entry.value instanceof Number) {
                savedValue = ((Number) entry.value).doubleValue();
                break;
            }
        }

        SliderRow slider = new SliderRow(0, 0, width - PAD * 2.0f, label, min, max, savedValue, val -> {
            boolean found = false;
            for (SettingEntry entry : settingEntries) {
                if (entry.label.equals(label)) {
                    entry.value = val;
                    found = true;
                    break;
                }
            }
            if (!found) settingEntries.add(new SettingEntry(label, val, "slider"));
            if (onChanged != null) onChanged.accept(val);
        });

        // 设置立即保存回调
        slider.setOnImmediateSave(() -> {
            if (module != null) {
                // 更新模块的保存设置
                for (SettingEntry entry : settingEntries) {
                    if (entry.label.equals(label)) {
                        module.setSettingValue(label, entry.value);
                        break;
                    }
                }
                // 立即保存到 JSON
                XingXuCNClient.saveModuleConfig(
                        module.getConfigName(),
                        module.isEnabled(),
                        module.getKeyCode(),
                        module.getKeyName(),
                        module.getSavedSettings()
                );
            }
        });

        components.add(slider);
    }

    public void addToggle(String label, boolean defaultValue, Consumer<Boolean> onChanged) {
        // 加载保存的值
        boolean savedValue = defaultValue;
        for (SettingEntry entry : settingEntries) {
            if (entry.label.equals(label) && entry.value instanceof Boolean) {
                savedValue = (Boolean) entry.value;
                break;
            }
        }

        ToggleRow toggle = new ToggleRow(0, 0, width - PAD * 2.0f, label, savedValue, val -> {
            boolean found = false;
            for (SettingEntry entry : settingEntries) {
                if (entry.label.equals(label)) {
                    entry.value = val;
                    found = true;
                    break;
                }
            }
            if (!found) settingEntries.add(new SettingEntry(label, val, "toggle"));
            if (onChanged != null) onChanged.accept(val);

            // 立即保存到 JSON
            if (module != null) {
                module.setSettingValue(label, val);
                XingXuCNClient.saveModuleConfig(
                        module.getConfigName(),
                        module.isEnabled(),
                        module.getKeyCode(),
                        module.getKeyName(),
                        module.getSavedSettings()
                );
            }
        });
        components.add(toggle);
    }

    public ExpandableGroup addExpandable(String label) {
        ExpandableGroup group = new ExpandableGroup(0, 0, width - PAD * 2.0f, label);
        components.add(group);
        return group;
    }

    public void addColor(String label, Color defaultValue, Consumer<Color> onChanged) {
        ColorPicker picker = new ColorPicker(0, 0, width - PAD * 2.0f, label, defaultValue, val -> {
            boolean found = false;
            for (SettingEntry entry : settingEntries) {
                if (entry.label.equals(label)) {
                    entry.value = val;
                    found = true;
                    break;
                }
            }
            if (!found) settingEntries.add(new SettingEntry(label, val, "color"));
            if (onChanged != null) onChanged.accept(val);

            // 立即保存到 JSON
            if (module != null) {
                module.setSettingValue(label, val);
                XingXuCNClient.saveModuleConfig(
                        module.getConfigName(),
                        module.isEnabled(),
                        module.getKeyCode(),
                        module.getKeyName(),
                        module.getSavedSettings()
                );
            }
        });
        components.add(picker);
    }

    /**
     * 检查是否在返回按钮区域内
     */
    public boolean isInBackButton(double mouseX, double mouseY) {
        float btnX = x + PAD;
        float btnY = y + (HEADER_H - BACK_BTN_SIZE) / 2.0f;
        return mouseX >= btnX && mouseX <= btnX + BACK_BTN_SIZE &&
               mouseY >= btnY && mouseY <= btnY + BACK_BTN_SIZE;
    }

    public boolean handleClick(double mouseX, double mouseY, int button) {
        if (!open || !contains(mouseX, mouseY)) return false;

        // 返回按钮
        if (isInBackButton(mouseX, mouseY)) {
            close();
            return true;
        }

        // 检查 keybind popup
        if (keyBindPopup != null && keyBindPopup.isActive()) {
            if (keyBindPopup.handleClick(mouseX, mouseY, button)) return true;
        }

        // 检查是否点击了 KeyBindRow（第一个组件）
        float startY = y + HEADER_H + PAD - scroll;
        if (!components.isEmpty() && components.get(0) instanceof KeyBindRow) {
            KeyBindRow kbr = (KeyBindRow) components.get(0);
            if (kbr.contains(mouseX, mouseY)) {
                if (keyBindPopup != null) {
                    keyBindPopup.open(x + PAD * 2.0f, y + (height - 40.0f) / 2.0f, width - PAD * 4.0f, 40.0f);
                }
                return true;
            }
        }

        // 其他组件
        for (int i = 1; i < components.size(); i++) {
            Component c = components.get(i);
            if (c.mouseClicked(mouseX, mouseY, button)) return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!open || !contains(mouseX, mouseY)) return false;
        scroll = clamp(scroll - (float) vertical * 6.0f, maxScroll);
        return true;
    }

    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!open) return;

        // 每隔一段时间重新读取配置，保证变化的实时性
        long now = System.currentTimeMillis();
        if (now - lastConfigReloadTime >= CONFIG_RELOAD_INTERVAL) {
            lastConfigReloadTime = now;
            reloadConfigFromModule();
        }

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        // === 图层1: 实心背景（完全遮挡下层）===
        ctx.fill((int)x, (int)y, (int)(x + width), (int)(y + height),
                new Color(8, 8, 8, 255).getRGB());

        // === 图层2: 标题区域 ===
        ctx.fill((int)x, (int)y, (int)(x + width), (int)(y + HEADER_H),
                new Color(14, 14, 14, 255).getRGB());

        // 返回按钮 (<)
        boolean backHovered = isInBackButton(mouseX, mouseY);
        float btnX = x + PAD;
        float btnY = y + (HEADER_H - BACK_BTN_SIZE) / 2.0f;
        if (backHovered) {
            GuiRender.drawRoundRect(ctx, btnX, btnY, BACK_BTN_SIZE, BACK_BTN_SIZE,
                    4.0f, new Color(50, 50, 50, 255));
        }
        GuiRender.drawText(ctx, tr, "<",
                (int)(btnX + BACK_BTN_SIZE / 2.0f - tr.getWidth("<") / 2.0f),
                (int)(btnY + (BACK_BTN_SIZE - tr.fontHeight) / 2.0f),
                backHovered ? Color.WHITE : new Color(200, 200, 200));

        // 标题文字
        String title = module != null ? module.getName() : "设置";
        float titleX = btnX + BACK_BTN_SIZE + 8.0f;
        GuiRender.drawText(ctx, tr, title,
                (int)titleX, (int)(y + PAD + (HEADER_H - tr.fontHeight) / 2.0f),
                new Color(220, 220, 220));

        // 分割线
        ctx.fill((int)x, (int)(y + HEADER_H - 1), (int)(x + width), (int)(y + HEADER_H),
                new Color(40, 40, 40, 255).getRGB());

        // === 图层3: 内容组件 ===
        float contentAreaH = height - HEADER_H;
        float contentY = y + HEADER_H + PAD - scroll;
        for (Component c : components) {
            c.setPos(x + PAD, contentY);
            c.setSize(c.getWidth(), c.getHeight());

            // 检查 SliderRow 是否需要延迟同步
            if (c instanceof SliderRow) {
                SliderRow slider = (SliderRow) c;
                if (slider.checkSync()) {
                    // 数值已稳定，立即同步到 JSON
                    if (module != null) {
                        module.setSettingValue(slider.getLabel(), slider.getUnsavedValue());
                        XingXuCNClient.saveModuleConfig(
                                module.getConfigName(),
                                module.isEnabled(),
                                module.getKeyCode(),
                                module.getKeyName(),
                                module.getSavedSettings()
                        );
                    }
                }
            }

            c.render(ctx, mouseX, mouseY, delta);
            c.updateHover(mouseX, mouseY);
            contentY += c.getHeight() + ITEM_GAP;
        }

        // === 图层4: 滚动条 ===
        float ratio = contentAreaH / contentHeight;
        float sbH = Math.max(14.0f, contentAreaH * ratio);
        float prog = maxScroll > 0 ? scroll / maxScroll : 0;
        float sbY = y + HEADER_H + (contentAreaH - sbH) * prog;
        if (maxScroll > 0.5f) {
            ctx.fill((int)(x + width - 4), (int)sbY, (int)(x + width - 2), (int)(sbY + sbH),
                    new Color(100, 100, 100, 80).getRGB());
        }

        // === 图层5: 按键绑定弹窗 ===
        if (keyBindPopup != null) keyBindPopup.render(ctx, mouseX, mouseY, delta);
    }

    public boolean contains(double mx, double my) {
        return open && mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    private float clamp(float v, float max) {
        return Math.clamp(v, 0.0f, max);
    }

    /**
     * 从配置重新读取并应用到UI组件
     */
    private void reloadConfigFromModule() {
        if (module == null) return;
        try {
            Class<?> configManagerClass = Class.forName("com.xingxucn.client.config.ConfigManager");
            java.lang.reflect.Method getModuleConfigMethod = configManagerClass.getMethod("getModuleConfig", String.class);
            Object cfg = getModuleConfigMethod.invoke(null, module.getName());

            // 读取settings
            java.lang.reflect.Field settingsField = cfg.getClass().getField("settings");
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> settings = (java.util.Map<String, Object>) settingsField.get(cfg);

            // 遍历所有组件，找到SliderRow/ToggleRow/Dropdown并更新它们的值
            for (Component c : components) {
                String label = null;
                Object savedValue = null;

                if (c instanceof SliderRow) {
                    SliderRow slider = (SliderRow) c;
                    label = slider.getLabel();
                } else if (c instanceof ToggleRow) {
                    ToggleRow toggle = (ToggleRow) c;
                    label = toggle.getLabel();
                } else if (c instanceof Dropdown) {
                    Dropdown dd = (Dropdown) c;
                    label = dd.getLabel();
                } else if (c instanceof ColorPicker) {
                    ColorPicker picker = (ColorPicker) c;
                    label = picker.getLabel();
                }

                if (label != null && settings.containsKey(label)) {
                    savedValue = settings.get(label);

                    // 同步到settingEntries
                    for (SettingEntry entry : settingEntries) {
                        if (entry.label.equals(label)) {
                            entry.value = savedValue;
                            break;
                        }
                    }

                    // 应用值到组件（不触发回调，避免循环保存）
                    if (c instanceof SliderRow) {
                        ((SliderRow) c).setValueSilent(((Number) savedValue).doubleValue());
                    } else if (c instanceof ToggleRow) {
                        ((ToggleRow) c).setValueSilent((Boolean) savedValue);
                    } else if (c instanceof Dropdown) {
                        ((Dropdown) c).setSelectedIndexSilent(((Number) savedValue).intValue());
                    }
                }
            }
        } catch (Exception e) {
            // 静默失败，不影响渲染
        }
    }
}
