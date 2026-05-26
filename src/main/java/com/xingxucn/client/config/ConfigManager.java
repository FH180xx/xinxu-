package com.xingxucn.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

/**
 * 配置管理器 - 使用 JSON 保存和加载模块配置
 */
public class ConfigManager {
    private static final String CONFIG_DIR = "xingxucn";
    private static final String CONFIG_FILE = "config.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Map<String, ModuleConfig> moduleConfigs = new HashMap<>();

    public static class ModuleConfig {
        public boolean enabled = false;
        public int keyCode = -1;
        public String keyName = "None";
        public Map<String, Object> settings = new HashMap<>();
    }

    public static void init() {
        File dir = getConfigDir();
        System.out.println("[ConfigManager] Config dir: " + dir.getAbsolutePath());
        System.out.println("[ConfigManager] Config dir exists: " + dir.exists());
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            System.out.println("[ConfigManager] mkdirs result: " + created);
            if (!created) {
                System.err.println("[ConfigManager] Failed to create config directory!");
                // 尝试另一种方式
                try {
                    boolean created2 = dir.getParentFile().mkdirs();
                    System.out.println("[ConfigManager] Parent mkdirs result: " + created2);
                    created = dir.mkdirs();
                    System.out.println("[ConfigManager] Second mkdirs result: " + created);
                } catch (Exception e) {
                    System.err.println("[ConfigManager] Extra mkdirs attempt failed: " + e.getMessage());
                }
            }
        }
        System.out.println("[ConfigManager] Config dir ready: " + dir.isDirectory() + ", canWrite: " + (dir.exists() && dir.canWrite()));
        loadConfig();
    }

    private static File getConfigDir() {
        return new File(MinecraftClient.getInstance().runDirectory, CONFIG_DIR);
    }

    private static File getConfigFile() {
        return new File(getConfigDir(), CONFIG_FILE);
    }

    public static void saveConfig() {
        try {
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();

            for (Map.Entry<String, ModuleConfig> entry : moduleConfigs.entrySet()) {
                JsonObject modObj = new JsonObject();
                ModuleConfig cfg = entry.getValue();

                modObj.addProperty("enabled", cfg.enabled);
                modObj.addProperty("keyCode", cfg.keyCode);
                modObj.addProperty("keyName", cfg.keyName);

                JsonObject settings = new JsonObject();
                for (Map.Entry<String, Object> setting : cfg.settings.entrySet()) {
                    Object value = setting.getValue();
                    if (value instanceof Double) {
                        settings.addProperty(setting.getKey(), (Double) value);
                    } else if (value instanceof Integer) {
                        settings.addProperty(setting.getKey(), (Integer) value);
                    } else if (value instanceof Boolean) {
                        settings.addProperty(setting.getKey(), (Boolean) value);
                    } else if (value instanceof String) {
                        settings.addProperty(setting.getKey(), (String) value);
                    }
                }
                modObj.add("settings", settings);
                modules.add(entry.getKey(), modObj);
            }

            root.add("modules", modules);

            String json = GSON.toJson(root);
            try (FileWriter writer = new FileWriter(getConfigFile(), StandardCharsets.UTF_8)) {
                writer.write(json);
            }

            System.out.println("[XingXuCN] Config saved to " + getConfigFile().getAbsolutePath());
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to save config: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void loadConfig() {
        File file = getConfigFile();
        if (!file.exists()) return;

        try {
            String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject modules = root.getAsJsonObject("modules");

            moduleConfigs.clear();
            for (Map.Entry<String, JsonElement> entry : modules.entrySet()) {
                String moduleName = entry.getKey();
                JsonObject modObj = entry.getValue().getAsJsonObject();

                ModuleConfig cfg = new ModuleConfig();
                if (modObj.has("enabled")) cfg.enabled = modObj.get("enabled").getAsBoolean();
                if (modObj.has("keyCode")) cfg.keyCode = modObj.get("keyCode").getAsInt();
                if (modObj.has("keyName")) cfg.keyName = modObj.get("keyName").getAsString();

                if (modObj.has("settings")) {
                    JsonObject settingsObj = modObj.getAsJsonObject("settings");
                    for (Map.Entry<String, JsonElement> sEntry : settingsObj.entrySet()) {
                        JsonElement value = sEntry.getValue();
                        if (value.isJsonPrimitive()) {
                            if (value.getAsJsonPrimitive().isNumber()) {
                                cfg.settings.put(sEntry.getKey(), value.getAsDouble());
                            } else if (value.getAsJsonPrimitive().isBoolean()) {
                                cfg.settings.put(sEntry.getKey(), value.getAsBoolean());
                            } else {
                                cfg.settings.put(sEntry.getKey(), value.getAsString());
                            }
                        }
                    }
                }

                moduleConfigs.put(moduleName, cfg);
            }

            System.out.println("[XingXuCN] Config loaded from " + file.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to load config: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static ModuleConfig getModuleConfig(String moduleName) {
        return moduleConfigs.computeIfAbsent(moduleName, k -> new ModuleConfig());
    }

    public static void exportConfig(File targetFile) {
        try {
            File src = getConfigFile();
            if (!src.exists()) {
                saveConfig();
            }
            Files.copy(src.toPath(), targetFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to export config: " + e.getMessage());
        }
    }

    public static void importConfig(File sourceFile) {
        try {
            File dest = getConfigFile();
            Files.copy(sourceFile.toPath(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            loadConfig();
        } catch (Exception e) {
            System.err.println("[XingXuCN] Failed to import config: " + e.getMessage());
        }
    }
}
