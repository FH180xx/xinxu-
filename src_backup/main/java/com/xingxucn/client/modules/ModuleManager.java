package com.xingxucn.client.modules;

import com.xingxucn.client.modules.misc.AntiCheatBypass;
import com.xingxucn.client.modules.misc.LongArmsModule;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {
    private static List<GameModule> modules = new ArrayList<>();
    private static boolean initialized = false;

    // 按键状态追踪 - 防止重复触发
    private static Map<Integer, Boolean> keyStates = new HashMap<>();

    // 便捷访问模块
    public static AntiCheatBypass antiCheatBypass;
    public static LongArmsModule longArmsModule;

    public static void init() {
        if (initialized) return;
        try {
            // 使用动态扫描替代硬编码加载
            List<GameModule> scannedModules = ModuleScanner.scanAllModules();
            modules.addAll(scannedModules);
            
            // 按category排序，保证UI显示一致
            modules.sort((a, b) -> a.getCategory().compareTo(b.getCategory()));

            // 便捷访问模块（如果存在）
            antiCheatBypass = (AntiCheatBypass) getModuleByName("反作弊绕过");
            longArmsModule = (LongArmsModule) getModuleByName("长臂猿");
            
            enableModuleOnStartup("自动疾跑");
            enableModuleOnStartup("飞行");
            
            initialized = true;
            System.out.println("[XingXuCN] ModuleManager loaded " + modules.size() + " modules");
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to load ModuleManager: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private static void loadModule(String className) {
        try {
            Class<?> cls = Class.forName(className);
            Object instance = cls.getDeclaredConstructor().newInstance();
            if (instance instanceof GameModule) {
                modules.add((GameModule) instance);
            }
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to load module: " + className + " - " + e.getMessage());
        }
    }

    private static void enableModuleOnStartup(String moduleName) {
        GameModule module = getModuleByName(moduleName);
        if (module != null) {
            module.setEnabled(true);
        }
    }

    public static List<GameModule> getModules() {
        return modules;
    }

    public static List<GameModule> getModulesByCategory(String category) {
        List<GameModule> result = new ArrayList<>();
        for (GameModule module : modules) {
            if (module.getCategory().equals(category)) {
                result.add(module);
            }
        }
        return result;
    }

    public static GameModule getModuleByName(String name) {
        for (GameModule module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public static void onTick() {
        if (!initialized) return;
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        for (GameModule module : modules) {
            if (module.isEnabled()) {
                module.onTick();
                // 检查模块按键绑定
                int keyCode = module.getKeyCode();
                if (keyCode != GLFW.GLFW_KEY_UNKNOWN) {
                    boolean pressed = GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;
                    boolean wasPressed = keyStates.getOrDefault(keyCode, false);
                    if (pressed && !wasPressed) {
                        // 刚按下按键，触发回调
                        module.onKeyPress();
                    }
                    keyStates.put(keyCode, pressed);
                }
            }
        }
    }
}
