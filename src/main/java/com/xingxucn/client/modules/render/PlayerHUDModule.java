package com.xingxucn.client.modules.render;

import com.xingxucn.client.modules.GameModule;

public class PlayerHUDModule extends GameModule {
    
    private static boolean enabled = false;

    public PlayerHUDModule() {
        super("玩家HUD", "在左上角显示玩家头像、名称和血条", "渲染");
    }

    @Override
    protected void initSettings() {
    }

    @Override
    public void onEnable() {
        enabled = true;
    }

    @Override
    public void onDisable() {
        enabled = false;
    }

    @Override
    public void onTick() {
    }

    public static boolean isHUDEnabled() {
        return enabled;
    }
}
