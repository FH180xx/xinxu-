package com.xingxucn.client.gui.theme;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * 主题管理器 - 管理GUI配色方案
 * 支持切换不同配色主题，如白绿、白蓝等
 */
public class ThemeManager {

    public enum ThemeType {
        DARK_PURPLE("暗紫 (默认)"),
        WHITE_GREEN("白绿"),
        WHITE_BLUE("白蓝"),
        WHITE_RED("白红"),
        OLED_BLACK("纯黑");

        private final String displayName;
        ThemeType(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() {
            return displayName;
        }
    }

    private static ThemeManager instance;
    private ThemeType currentTheme = ThemeType.DARK_PURPLE;
    private Theme currentColors;

    // 主题配色方案
    private static final Map<ThemeType, Theme> THEMES = new HashMap<>();

    static {
        // 暗紫主题（默认）
        THEMES.put(ThemeType.DARK_PURPLE, new Theme(
                new Color(20, 18, 24, 238),   // SURFACE
                new Color(15, 13, 19, 232),   // SURFACE_DIM
                new Color(29, 27, 32, 240),  // SURFACE_CONTAINER_LOW
                new Color(33, 31, 38, 244),  // SURFACE_CONTAINER
                new Color(43, 41, 48, 248),  // SURFACE_CONTAINER_HIGH
                new Color(54, 52, 59, 252),  // SURFACE_CONTAINER_HIGHEST
                new Color(147, 143, 153, 180), // OUTLINE
                new Color(147, 143, 153, 96),  // OUTLINE_SOFT
                new Color(208, 188, 255),      // PRIMARY
                new Color(56, 30, 114),        // ON_PRIMARY
                new Color(79, 55, 139, 236),   // PRIMARY_CONTAINER
                new Color(234, 221, 255),      // ON_PRIMARY_CONTAINER
                new Color(204, 194, 220),      // SECONDARY
                new Color(51, 45, 65),         // ON_SECONDARY
                new Color(74, 68, 88, 236),    // SECONDARY_CONTAINER
                new Color(232, 222, 248),       // ON_SECONDARY_CONTAINER
                new Color(230, 224, 233),      // TEXT_PRIMARY
                new Color(202, 196, 208),      // TEXT_SECONDARY
                new Color(147, 143, 153),      // TEXT_MUTED
                new Color(204, 194, 220),      // SUCCESS
                new Color(242, 184, 181)       // ERROR
        ));

        // 白绿主题
        THEMES.put(ThemeType.WHITE_GREEN, new Theme(
                new Color(240, 240, 235, 255),  // SURFACE - 浅米白
                new Color(235, 235, 230, 255),  // SURFACE_DIM
                new Color(245, 245, 240, 255),  // SURFACE_CONTAINER_LOW
                new Color(250, 250, 245, 255),  // SURFACE_CONTAINER
                new Color(255, 255, 250, 255),  // SURFACE_CONTAINER_HIGH
                new Color(255, 255, 255, 255),  // SURFACE_CONTAINER_HIGHEST
                new Color(100, 100, 95, 180),   // OUTLINE - 灰色
                new Color(100, 100, 95, 96),    // OUTLINE_SOFT
                new Color(76, 175, 80, 255),    // PRIMARY - 绿色
                new Color(255, 255, 255, 255),  // ON_PRIMARY
                new Color(200, 230, 201, 236),  // PRIMARY_CONTAINER
                new Color(27, 94, 32, 255),    // ON_PRIMARY_CONTAINER - 深绿
                new Color(102, 187, 106, 255), // SECONDARY - 中绿
                new Color(255, 255, 255, 255),  // ON_SECONDARY
                new Color(200, 230, 201, 236),  // SECONDARY_CONTAINER
                new Color(56, 142, 60, 255),   // ON_SECONDARY_CONTAINER
                new Color(30, 30, 30, 255),    // TEXT_PRIMARY - 深灰
                new Color(80, 80, 80, 255),     // TEXT_SECONDARY
                new Color(120, 120, 120, 255),  // TEXT_MUTED
                new Color(76, 175, 80, 255),    // SUCCESS
                new Color(244, 67, 54, 255)     // ERROR - 红色
        ));

        // 白蓝主题
        THEMES.put(ThemeType.WHITE_BLUE, new Theme(
                new Color(240, 243, 250, 255),  // SURFACE - 浅蓝白
                new Color(235, 238, 245, 255),  // SURFACE_DIM
                new Color(245, 248, 255, 255),  // SURFACE_CONTAINER_LOW
                new Color(250, 253, 255, 255),  // SURFACE_CONTAINER
                new Color(255, 255, 255, 255),  // SURFACE_CONTAINER_HIGH
                new Color(255, 255, 255, 255),  // SURFACE_CONTAINER_HIGHEST
                new Color(100, 120, 150, 180),  // OUTLINE - 蓝灰
                new Color(100, 120, 150, 96),   // OUTLINE_SOFT
                new Color(33, 150, 243, 255),   // PRIMARY - 蓝色
                new Color(255, 255, 255, 255),  // ON_PRIMARY
                new Color(187, 222, 251, 236),  // PRIMARY_CONTAINER
                new Color(13, 71, 161, 255),   // ON_PRIMARY_CONTAINER - 深蓝
                new Color(100, 181, 246, 255),  // SECONDARY - 天蓝
                new Color(255, 255, 255, 255), // ON_SECONDARY
                new Color(187, 222, 251, 236),  // SECONDARY_CONTAINER
                new Color(25, 118, 210, 255),   // ON_SECONDARY_CONTAINER
                new Color(30, 30, 30, 255),    // TEXT_PRIMARY - 深灰
                new Color(80, 80, 80, 255),    // TEXT_SECONDARY
                new Color(120, 120, 120, 255),  // TEXT_MUTED
                new Color(76, 175, 80, 255),   // SUCCESS
                new Color(244, 67, 54, 255)    // ERROR - 红色
        ));

        // 白红主题
        THEMES.put(ThemeType.WHITE_RED, new Theme(
                new Color(250, 240, 240, 255),  // SURFACE - 浅红白
                new Color(245, 235, 235, 255),  // SURFACE_DIM
                new Color(255, 245, 245, 255),  // SURFACE_CONTAINER_LOW
                new Color(255, 250, 250, 255),  // SURFACE_CONTAINER
                new Color(255, 255, 255, 255),  // SURFACE_CONTAINER_HIGH
                new Color(255, 255, 255, 255),  // SURFACE_CONTAINER_HIGHEST
                new Color(150, 100, 100, 180),  // OUTLINE - 红灰
                new Color(150, 100, 100, 96),   // OUTLINE_SOFT
                new Color(244, 67, 54, 255),   // PRIMARY - 红色
                new Color(255, 255, 255, 255), // ON_PRIMARY
                new Color(255, 205, 210, 236), // PRIMARY_CONTAINER
                new Color(183, 28, 28, 255),   // ON_PRIMARY_CONTAINER - 深红
                new Color(239, 83, 80, 255),    // SECONDARY - 浅红
                new Color(255, 255, 255, 255), // ON_SECONDARY
                new Color(255, 205, 210, 236), // SECONDARY_CONTAINER
                new Color(211, 47, 47, 255),    // ON_SECONDARY_CONTAINER
                new Color(30, 30, 30, 255),    // TEXT_PRIMARY - 深灰
                new Color(80, 80, 80, 255),    // TEXT_SECONDARY
                new Color(120, 120, 120, 255), // TEXT_MUTED
                new Color(76, 175, 80, 255),   // SUCCESS
                new Color(244, 67, 54, 255)    // ERROR - 红色
        ));

        // OLED纯黑主题
        THEMES.put(ThemeType.OLED_BLACK, new Theme(
                new Color(0, 0, 0, 255),       // SURFACE - 纯黑
                new Color(0, 0, 0, 255),       // SURFACE_DIM
                new Color(10, 10, 10, 255),    // SURFACE_CONTAINER_LOW
                new Color(15, 15, 15, 255),    // SURFACE_CONTAINER
                new Color(20, 20, 20, 255),    // SURFACE_CONTAINER_HIGH
                new Color(25, 25, 25, 255),    // SURFACE_CONTAINER_HIGHEST
                new Color(100, 100, 100, 180), // OUTLINE
                new Color(100, 100, 100, 96), // OUTLINE_SOFT
                new Color(0, 200, 100, 255),   // PRIMARY - 亮绿
                new Color(0, 0, 0, 255),       // ON_PRIMARY
                new Color(0, 80, 50, 236),     // PRIMARY_CONTAINER
                new Color(0, 255, 150, 255),   // ON_PRIMARY_CONTAINER
                new Color(0, 180, 120, 255),   // SECONDARY
                new Color(0, 0, 0, 255),       // ON_SECONDARY
                new Color(0, 60, 40, 236),     // SECONDARY_CONTAINER
                new Color(0, 220, 160, 255),   // ON_SECONDARY_CONTAINER
                new Color(255, 255, 255, 255), // TEXT_PRIMARY - 白色
                new Color(200, 200, 200, 255),// TEXT_SECONDARY
                new Color(150, 150, 150, 255), // TEXT_MUTED
                new Color(0, 200, 100, 255),  // SUCCESS
                new Color(255, 80, 80, 255)   // ERROR
        ));
    }

    public static class Theme {
        public Color SURFACE;
        public Color SURFACE_DIM;
        public Color SURFACE_CONTAINER_LOW;
        public Color SURFACE_CONTAINER;
        public Color SURFACE_CONTAINER_HIGH;
        public Color SURFACE_CONTAINER_HIGHEST;
        public Color OUTLINE;
        public Color OUTLINE_SOFT;
        public Color PRIMARY;
        public Color ON_PRIMARY;
        public Color PRIMARY_CONTAINER;
        public Color ON_PRIMARY_CONTAINER;
        public Color SECONDARY;
        public Color ON_SECONDARY;
        public Color SECONDARY_CONTAINER;
        public Color ON_SECONDARY_CONTAINER;
        public Color TEXT_PRIMARY;
        public Color TEXT_SECONDARY;
        public Color TEXT_MUTED;
        public Color SUCCESS;
        public Color ERROR;

        public Theme(Color SURFACE, Color SURFACE_DIM, Color SURFACE_CONTAINER_LOW,
                      Color SURFACE_CONTAINER, Color SURFACE_CONTAINER_HIGH,
                      Color SURFACE_CONTAINER_HIGHEST, Color OUTLINE, Color OUTLINE_SOFT,
                      Color PRIMARY, Color ON_PRIMARY, Color PRIMARY_CONTAINER,
                      Color ON_PRIMARY_CONTAINER, Color SECONDARY, Color ON_SECONDARY,
                      Color SECONDARY_CONTAINER, Color ON_SECONDARY_CONTAINER,
                      Color TEXT_PRIMARY, Color TEXT_SECONDARY, Color TEXT_MUTED,
                      Color SUCCESS, Color ERROR) {
            this.SURFACE = SURFACE;
            this.SURFACE_DIM = SURFACE_DIM;
            this.SURFACE_CONTAINER_LOW = SURFACE_CONTAINER_LOW;
            this.SURFACE_CONTAINER = SURFACE_CONTAINER;
            this.SURFACE_CONTAINER_HIGH = SURFACE_CONTAINER_HIGH;
            this.SURFACE_CONTAINER_HIGHEST = SURFACE_CONTAINER_HIGHEST;
            this.OUTLINE = OUTLINE;
            this.OUTLINE_SOFT = OUTLINE_SOFT;
            this.PRIMARY = PRIMARY;
            this.ON_PRIMARY = ON_PRIMARY;
            this.PRIMARY_CONTAINER = PRIMARY_CONTAINER;
            this.ON_PRIMARY_CONTAINER = ON_PRIMARY_CONTAINER;
            this.SECONDARY = SECONDARY;
            this.ON_SECONDARY = ON_SECONDARY;
            this.SECONDARY_CONTAINER = SECONDARY_CONTAINER;
            this.ON_SECONDARY_CONTAINER = ON_SECONDARY_CONTAINER;
            this.TEXT_PRIMARY = TEXT_PRIMARY;
            this.TEXT_SECONDARY = TEXT_SECONDARY;
            this.TEXT_MUTED = TEXT_MUTED;
            this.SUCCESS = SUCCESS;
            this.ERROR = ERROR;
        }
    }

    private ThemeManager() {
        currentColors = THEMES.get(currentTheme);
        applyThemeToEpsilonTheme();
    }

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public ThemeType getCurrentThemeType() {
        return currentTheme;
    }

    public Theme getCurrentTheme() {
        return currentColors;
    }

    /**
     * 切换到指定主题
     */
    public void setTheme(ThemeType themeType) {
        if (THEMES.containsKey(themeType)) {
            this.currentTheme = themeType;
            this.currentColors = THEMES.get(themeType);
            applyThemeToEpsilonTheme();
            saveThemePreference();
        }
    }

    /**
     * 将当前主题应用到 EpsilonTheme
     */
    private void applyThemeToEpsilonTheme() {
        EpsilonTheme.setCurrentTheme(currentColors);
    }

    /**
     * 获取所有可用的主题
     */
    public ThemeType[] getAvailableThemes() {
        return ThemeType.values();
    }

    /**
     * 保存主题偏好到配置文件
     */
    private void saveThemePreference() {
        try {
            Class<?> configManagerClass = Class.forName("com.xingxucn.client.config.ConfigManager");
            java.lang.reflect.Method getModuleConfigMethod = configManagerClass.getMethod("getModuleConfig", String.class);
            Object cfg = getModuleConfigMethod.invoke(null, "_ui_settings");

            java.lang.reflect.Field settingsField = cfg.getClass().getField("settings");
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> settings = (java.util.Map<String, Object>) settingsField.get(cfg);
            settings.put("theme", currentTheme.name());

            java.lang.reflect.Method saveConfigMethod = configManagerClass.getMethod("saveConfig");
            saveConfigMethod.invoke(null);
        } catch (Exception e) {
            System.err.println("[ThemeManager] Failed to save theme preference: " + e.getMessage());
        }
    }

    /**
     * 加载主题偏好从配置文件
     */
    public void loadThemePreference() {
        try {
            Class<?> configManagerClass = Class.forName("com.xingxucn.client.config.ConfigManager");
            java.lang.reflect.Method getModuleConfigMethod = configManagerClass.getMethod("getModuleConfig", String.class);
            Object cfg = getModuleConfigMethod.invoke(null, "_ui_settings");

            java.lang.reflect.Field settingsField = cfg.getClass().getField("settings");
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> settings = (java.util.Map<String, Object>) settingsField.get(cfg);

            if (settings.containsKey("theme")) {
                String themeName = (String) settings.get("theme");
                try {
                    ThemeType themeType = ThemeType.valueOf(themeName);
                    setTheme(themeType);
                } catch (IllegalArgumentException e) {
                    System.out.println("[ThemeManager] Unknown theme: " + themeName + ", using default");
                }
            }
        } catch (Exception e) {
            System.err.println("[ThemeManager] Failed to load theme preference: " + e.getMessage());
        }
    }
}