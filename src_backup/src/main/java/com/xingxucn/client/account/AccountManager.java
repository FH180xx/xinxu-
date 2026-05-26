package com.xingxucn.client.account;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.MinecraftClient;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AccountManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static AccountManager instance;
    private List<Account> accounts = new ArrayList<>();
    private int selectedIndex = -1;
    private File configFile;
    private String originalUsername;
    private boolean originalUsernameSaved = false;

    public static AccountManager getInstance() {
        if (instance == null) {
            instance = new AccountManager();
        }
        return instance;
    }

    private AccountManager() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.runDirectory != null) {
            configFile = new File(client.runDirectory, "xingxucn_accounts.json");
        }
        load();
    }

    /**
     * 保存原始用户名
     */
    private void saveOriginalUsername() {
        if (!originalUsernameSaved) {
            try {
                MinecraftClient client = MinecraftClient.getInstance();
                originalUsername = (String) invokeMethod(client, "getSession", "getUsername");
                originalUsernameSaved = true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void load() {
        if (configFile == null || !configFile.exists()) return;
        try (FileReader reader = new FileReader(configFile)) {
            Type type = new TypeToken<List<JsonAccount>>() {}.getType();
            List<JsonAccount> jsonAccounts = GSON.fromJson(reader, type);
            accounts.clear();
            for (JsonAccount ja : jsonAccounts) {
                accounts.add(new Account(ja.name, ja.uuid, ja.token));
            }
        } catch (Exception e) {
            accounts.clear();
        }
        selectedIndex = Math.min(selectedIndex, accounts.size() - 1);
    }

    public void save() {
        if (configFile == null) return;
        try {
            List<JsonAccount> jsonAccounts = new ArrayList<>();
            for (Account acc : accounts) {
                jsonAccounts.add(new JsonAccount(acc.getName(), acc.getUuid(), acc.getToken()));
            }
            try (FileWriter writer = new FileWriter(configFile)) {
                GSON.toJson(jsonAccounts, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addAccount(String name) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getName().equals(name)) {
                selectAccount(i);
                return;
            }
        }
        accounts.add(new Account(name, "", ""));
        if (selectedIndex == -1) selectedIndex = accounts.size() - 1;
        save();
    }

    public void removeAccount(int index) {
        if (index >= 0 && index < accounts.size()) {
            accounts.remove(index);
            if (selectedIndex == index) {
                selectedIndex = -1;
                restoreUsername();
            } else if (selectedIndex > index) {
                selectedIndex--;
            } else if (selectedIndex >= accounts.size()) {
                selectedIndex = Math.max(-1, accounts.size() - 1);
            }
            save();
        }
    }

    public void renameAccount(int index, String newName) {
        if (index >= 0 && index < accounts.size() && !newName.isEmpty()) {
            accounts.get(index).setName(newName);
            if (selectedIndex == index) {
                applyUsername(newName);
            }
            save();
        }
    }

    public void selectAccount(int index) {
        if (index >= 0 && index < accounts.size()) {
            selectedIndex = index;
            saveOriginalUsername();
            applyUsername(accounts.get(index).getName());
            save();
        }
    }

    /**
     * 应用用户名到Minecraft（完全反射）
     */
    private void applyUsername(String name) {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            // 获取当前session对象
            Object session = getField(client, "session");
            if (session == null) return;

            // 获取原session的uuid和accessToken
            String uuid = (String) invokeMethod(session, "getUuid");
            String accessToken = (String) invokeMethod(session, "getAccessToken");
            String accountType = (String) invokeMethod(session, "getAccountType");

            // 创建新session - 反射调用构造函数
            java.lang.reflect.Constructor<?>[] ctors = session.getClass().getDeclaredConstructors();
            for (java.lang.reflect.Constructor<?> ctor : ctors) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length >= 5) {
                    ctor.setAccessible(true);
                    Object newSession = ctor.newInstance(
                        name,          // username
                        uuid,          // uuidOrXuid
                        accessToken,   // accessToken
                        accountType,   // accountType
                        "Microsoft"    // secureAuth
                    );
                    setField(client, "session", newSession);
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 恢复原始用户名
     */
    private void restoreUsername() {
        if (originalUsername != null && !originalUsername.isEmpty()) {
            applyUsername(originalUsername);
        }
    }

    private static Object getField(Object obj, String fieldName) throws Exception {
        java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    private static Object invokeMethod(Object obj, String... methodNames) throws Exception {
        for (String name : methodNames) {
            try {
                java.lang.reflect.Method method = obj.getClass().getDeclaredMethod(name);
                method.setAccessible(true);
                return method.invoke(obj);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    public List<Account> getAccounts() { return accounts; }
    public int getSelectedIndex() { return selectedIndex; }
    public Account getSelectedAccount() {
        if (selectedIndex >= 0 && selectedIndex < accounts.size()) {
            return accounts.get(selectedIndex);
        }
        return null;
    }

    private static class JsonAccount {
        String name;
        String uuid;
        String token;
        JsonAccount(String n, String u, String t) {
            name = n; uuid = u; token = t;
        }
    }
}
