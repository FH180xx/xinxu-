package com.xingxucn.client.modules.misc;

import com.xingxucn.client.modules.GameModule;

public class LongArmsModule extends GameModule {

    private static LongArmsModule instance;
    private int reachRange = 5;

    public static LongArmsModule getInstance() {
        if (instance == null) {
            instance = new LongArmsModule();
        }
        return instance;
    }

    public LongArmsModule() {
        super("长臂猿(接触范围/攻击范围加强)", "调整角色的接触范围与攻击范围", "其他");
    }

    @Override
    protected void initSettings() {
        registerSlider("攻击范围", 0, 10, 5, v -> reachRange = v.intValue());
    }

    @Override
    public void onEnable() {
    }

    @Override
    public void onDisable() {
    }

    @Override
    public void onTick() {
    }

    public int getReachDistance() {
        return reachRange;
    }

    public void setReachDistance(int reachDistance) {
        reachRange = Math.max(0, Math.min(10, reachDistance));
    }
}
