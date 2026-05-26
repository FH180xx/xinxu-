package com.xingxucn.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import javax.imageio.ImageIO;

public class XingXuCNClient implements ClientModInitializer {
    public static boolean guiOpen = false;

    // 右 Shift 按键绑定
    private static KeyBinding rightShiftKeyBinding;

    // 防抖
    private static final long DEBOUNCE_DELAY = 500L;
    private static long lastToggleTime = 0L;

    @Override
    public void onInitializeClient() {
        System.out.println("[XingXuCN] ========== onInitializeClient() CALLED ==========");

        // 注册右 Shift 按键 (ScanCode: 54)
        rightShiftKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.xingxucn.toggle_gui",
                InputUtil.Type.SCANCODE,
                54,
                KeyBinding.Category.create(Identifier.of("xingxucn", "category"))
        ));

        // 注册tick事件来处理按键 - 使用 while 循环检测按键
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (rightShiftKeyBinding.wasPressed()) {
                System.out.println("[XingXuCN] Right Shift pressed!");
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastToggleTime < DEBOUNCE_DELAY) {
                    continue;
                }
                lastToggleTime = currentTime;
                System.out.println("[XingXuCN] GUI toggle triggered!");

                try {
                    Class<?> guiHelperClass = Class.forName("com.xingxucn.client.GuiHelper");
                    java.lang.reflect.Method toggleGuiMethod = guiHelperClass.getMethod("toggleGui");
                    toggleGuiMethod.invoke(null);
                } catch (Exception e) {
                    System.err.println("[XingXuCN] Error toggling GUI: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

        try {
            System.out.println("[XingXuCN] Initializing...");

            Class<?> moduleManagerClass = Class.forName("com.xingxucn.client.modules.ModuleManager");
            java.lang.reflect.Method initMethod = moduleManagerClass.getMethod("init");
            initMethod.invoke(null);
            System.out.println("[XingXuCN] ModuleManager initialized successfully!");

            Class<?> commManagerClass = Class.forName("com.xingxucn.client.communication.CommunicationManager");
            java.lang.reflect.Method getInstanceMethod = commManagerClass.getMethod("getInstance");
            getInstanceMethod.invoke(null);
            System.out.println("[XingXuCN] CommunicationManager initialized successfully!");

            // 初始化配置管理
            Class<?> configManagerClass = Class.forName("com.xingxucn.client.config.ConfigManager");
            java.lang.reflect.Method configInitMethod = configManagerClass.getMethod("init");
            configInitMethod.invoke(null);
            System.out.println("[XingXuCN] ConfigManager initialized successfully!");

            // 初始化主题管理器并加载主题偏好
            try {
                Class<?> themeManagerClass = Class.forName("com.xingxucn.client.gui.theme.ThemeManager");
                java.lang.reflect.Method themeInstanceMethod = themeManagerClass.getMethod("getInstance");
                themeInstanceMethod.invoke(null);
                java.lang.reflect.Method loadPreferenceMethod = themeManagerClass.getMethod("loadThemePreference");
                loadPreferenceMethod.invoke(null);
                System.out.println("[XingXuCN] ThemeManager initialized successfully!");
            } catch (Exception e) {
                System.err.println("[XingXuCN] ThemeManager initialization failed: " + e.getMessage());
            }

            // 初始化3D世界渲染管理器
            Class<?> worldRenderManagerClass = Class.forName("com.xingxucn.client.render.WorldRenderManager");
            System.out.println("[XingXuCN] WorldRenderManager class loaded");

            // 初始化3D渲染工具
            Class<?> worldRenderUtilsClass = Class.forName("com.xingxucn.client.render.WorldRenderUtils");
            java.lang.reflect.Method renderUtilsInitMethod = worldRenderUtilsClass.getMethod("init");
            renderUtilsInitMethod.invoke(null);
            System.out.println("[XingXuCN] WorldRenderUtils initialized successfully!");

            // 应用配置到所有模块
            applyConfigToModules();

            System.out.println("[XingXuCN] Client initialized successfully!");
            System.out.println("[XingXuCN] ========== INITIALIZATION COMPLETE ==========");

            // 设置窗口图标
            setWindowIcon();

            // 不在初始化阶段发送消息，此时 player 可能为 null
        } catch (Throwable e) {
            System.err.println("[XingXuCN] ========== INITIALIZATION FAILED ==========");
            System.err.println("[XingXuCN] Failed to initialize: " + e.getMessage());
            e.printStackTrace();
            System.err.println("[XingXuCN] ===========================================");
        }
    }

    private void applyConfigToModules() {
        try {
            Class<?> moduleManagerClass = Class.forName("com.xingxucn.client.modules.ModuleManager");
            java.lang.reflect.Method getModulesMethod = moduleManagerClass.getMethod("getModules");
            @SuppressWarnings("unchecked")
            java.util.List<Object> modules = (java.util.List<Object>) getModulesMethod.invoke(null);

            Class<?> configManagerClass = Class.forName("com.xingxucn.client.config.ConfigManager");
            java.lang.reflect.Method getModuleConfigMethod = configManagerClass.getMethod("getModuleConfig", String.class);

            for (Object module : modules) {
                com.xingxucn.client.modules.GameModule mod = (com.xingxucn.client.modules.GameModule) module;
                Object cfg = getModuleConfigMethod.invoke(null, mod.getName());

                // 应用启用状态
                java.lang.reflect.Field enabledField = cfg.getClass().getField("enabled");
                boolean enabled = (boolean) enabledField.get(cfg);
                if (enabled != mod.isEnabled()) {
                    mod.setEnabled(enabled);
                }

                // 应用按键绑定
                java.lang.reflect.Field keyCodeField = cfg.getClass().getField("keyCode");
                java.lang.reflect.Field keyNameField = cfg.getClass().getField("keyName");
                int keyCode = (int) keyCodeField.get(cfg);
                String keyName = (String) keyNameField.get(cfg);
                mod.setKeyBind(keyCode, keyName);

                // 应用设置值
                java.lang.reflect.Field settingsField = cfg.getClass().getField("settings");
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> settings = (java.util.Map<String, Object>) settingsField.get(cfg);
                for (java.util.Map.Entry<String, Object> entry : settings.entrySet()) {
                    mod.setSettingValue(entry.getKey(), entry.getValue());
                }
            }
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to apply config: " + e.getMessage());
        }
    }

    public static void saveModuleConfig(String moduleName, boolean enabled, int keyCode, String keyName, java.util.Map<String, Object> settings) {
        try {
            Class<?> configManagerClass = Class.forName("com.xingxucn.client.config.ConfigManager");
            java.lang.reflect.Method getModuleConfigMethod = configManagerClass.getMethod("getModuleConfig", String.class);
            java.lang.reflect.Method saveConfigMethod = configManagerClass.getMethod("saveConfig");

            Object cfg = getModuleConfigMethod.invoke(null, moduleName);

            java.lang.reflect.Field enabledField = cfg.getClass().getField("enabled");
            enabledField.set(cfg, enabled);

            java.lang.reflect.Field keyCodeField = cfg.getClass().getField("keyCode");
            keyCodeField.set(cfg, keyCode);

            java.lang.reflect.Field keyNameField = cfg.getClass().getField("keyName");
            keyNameField.set(cfg, keyName);

            java.lang.reflect.Field settingsField = cfg.getClass().getField("settings");
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> existingSettings = (java.util.Map<String, Object>) settingsField.get(cfg);
            existingSettings.putAll(settings);

            saveConfigMethod.invoke(null);
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to save module config: " + e.getMessage());
        }
    }
    private void setWindowIcon() {
        try {
            // 从资源加载图标
            InputStream iconStream = getClass().getClassLoader()
                    .getResourceAsStream("assets/xingxucn/icon.png");
            if (iconStream == null) {
                System.out.println("[XingXuCN] Icon not found in resources");
                return;
            }

            BufferedImage image = ImageIO.read(iconStream);
            if (image == null) {
                System.out.println("[XingXuCN] Failed to decode icon image");
                return;
            }

            int width = image.getWidth();
            int height = image.getHeight();

            // 将BufferedImage转换为GLFW可用的格式
            ByteBuffer buffer = ByteBuffer.allocate(width * height * 4);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = image.getRGB(x, y);
                    buffer.put((byte) ((rgb >> 16) & 0xFF)); // R
                    buffer.put((byte) ((rgb >> 8) & 0xFF));  // G
                    buffer.put((byte) (rgb & 0xFF));         // B
                    buffer.put((byte) ((rgb >> 24) & 0xFF)); // A
                }
            }
            buffer.flip();

            // 使用GLFW设置图标
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null || mc.getWindow() == null) {
                System.out.println("[XingXuCN] Window not ready for icon");
                return;
            }

            org.lwjgl.glfw.GLFWImage.Buffer iconBuffer = org.lwjgl.glfw.GLFWImage.malloc(1);
            org.lwjgl.glfw.GLFWImage iconImage = iconBuffer.get(0);
            iconImage.width(width);
            iconImage.height(height);
            iconImage.pixels(buffer);

            org.lwjgl.glfw.GLFW.glfwSetWindowIcon(
                    mc.getWindow().getHandle(),
                    iconBuffer
            );
            System.out.println("[XingXuCN] Window icon set successfully (" + width + "x" + height + ")");

            iconImage.free();
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to set window icon: " + e.getMessage());
        }
    }

    public static void toggleGuiOpen() {
        System.out.println("[XingXuCN] toggleGuiOpen called, guiOpen=" + guiOpen);
        try {
            Class<?> guiHelperClass = Class.forName("com.xingxucn.client.GuiHelper");
            java.lang.reflect.Method toggleGuiMethod = guiHelperClass.getMethod("toggleGui");
            toggleGuiMethod.invoke(null);
        } catch (Exception e) {
            System.err.println("[XingXuCN] Error toggling GUI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void renderUI(Object context, Object client) {
        if (!guiOpen && context instanceof net.minecraft.client.gui.DrawContext ctx) {
            net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
            // 渲染功能列表 HUD（右侧，每个功能单独卡片）
            com.xingxucn.client.hud.ModuleHUD.render(ctx, mc.textRenderer);
            // 渲染目标 HUD（右下角，显示攻击目标）
            com.xingxucn.client.hud.TargetHUD.render(ctx, mc.textRenderer);
        }
    }
    public static void handleMousePress(int mouseX, int mouseY, int button) {}
    public static boolean handleMouseRelease(int mouseX, int mouseY, int button) { return false; }
    public static void handleMouseMove(int mouseX, int mouseY) {}
    public static void handleScroll(double amount) {}
    public static void handleKey(char typedChar, int keyCode) {}
    public static void notifyGuiUpdate(String type, Object data) {}
}
