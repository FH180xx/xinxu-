package com.xingxucn.client.communication;

import com.xingxucn.client.XingXuCNClient;
import com.xingxucn.client.modules.GameModule;
import com.xingxucn.client.modules.ModuleManager;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class CommunicationManager {

    private static CommunicationManager instance;
    private final Map<String, Consumer<Object>> messageHandlers = new HashMap<>();

    private CommunicationManager() {
        registerDefaultHandlers();
    }

    public static CommunicationManager getInstance() {
        if (instance == null) {
            instance = new CommunicationManager();
        }
        return instance;
    }

    private void registerDefaultHandlers() {
        messageHandlers.put("TOGGLE_MODULE", data -> {
            String moduleName = (String) data;
            GameModule module = ModuleManager.getModuleByName(moduleName);
            if (module != null) {
                module.toggle();
            }
        });

        messageHandlers.put("ENABLE_MODULE", data -> {
            String moduleName = (String) data;
            GameModule module = ModuleManager.getModuleByName(moduleName);
            if (module != null && !module.isEnabled()) {
                module.toggle();
            }
        });

        messageHandlers.put("DISABLE_MODULE", data -> {
            String moduleName = (String) data;
            GameModule module = ModuleManager.getModuleByName(moduleName);
            if (module != null && module.isEnabled()) {
                module.toggle();
            }
        });

        messageHandlers.put("SET_VALUE", data -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) data;
            String moduleName = (String) map.get("module");
            GameModule module = ModuleManager.getModuleByName(moduleName);
            if (module != null) {
                // 可以在具体模块中实现属性设置
            }
        });
    }

    public void registerHandler(String messageType, Consumer<Object> handler) {
        messageHandlers.put(messageType, handler);
    }

    public void sendMessageToGui(String type, Object data) {
        if (XingXuCNClient.guiOpen) {
            XingXuCNClient.notifyGuiUpdate(type, data);
        }
    }

    public void sendMessageToGame(String type, Object data) {
        Consumer<Object> handler = messageHandlers.get(type);
        if (handler != null) {
            handler.accept(data);
        }
    }

    public void toggleModule(String moduleName) {
        sendMessageToGame("TOGGLE_MODULE", moduleName);
        sendMessageToGui("UPDATE_MODULES", null);
    }

    public void enableModule(String moduleName) {
        sendMessageToGame("ENABLE_MODULE", moduleName);
        sendMessageToGui("UPDATE_MODULES", null);
    }

    public void disableModule(String moduleName) {
        sendMessageToGame("DISABLE_MODULE", moduleName);
        sendMessageToGui("UPDATE_MODULES", null);
    }

    public void setModuleValue(String moduleName, String key, Object value) {
        Map<String, Object> data = new HashMap<>();
        data.put("module", moduleName);
        data.put("key", key);
        data.put("value", value);
        sendMessageToGame("SET_VALUE", data);
        sendMessageToGui("UPDATE_MODULES", null);
    }

    public void notifyGuiUpdate() {
        sendMessageToGui("UPDATE_MODULES", null);
    }
}