package com.xingxucn.client.modules.misc;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.text.Text;

public class AntiCheatBypass extends GameModule {

    private static AntiCheatBypass instance;

    public static AntiCheatBypass getInstance() {
        if (instance == null) {
            instance = new AntiCheatBypass();
        }
        return instance;
    }

    public AntiCheatBypass() {
        super("反作弊绕过", "绕过服务器的反作弊检测", "其他");
    }

    @Override
    public void onEnable() {
        // 不发送消息
    }

    @Override
    public void onDisable() {
        // 不发送消息
    }

    @Override
    public void onTick() {
    }

    private void sendMessage(String msg) {
        if (getClient() != null && getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[反作弊绕过] " + msg), false);
        }
    }
}
