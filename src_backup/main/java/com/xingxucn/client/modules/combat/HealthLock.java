package com.xingxucn.client.modules.combat;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class HealthLock extends GameModule {
    private float targetHealth = 20f;

    public HealthLock() {
        super("锁血", "保持生命值不降低", "战斗");
    }

    @Override
    protected void initSettings() {
        registerSlider("目标血量", 1, 20, 20, v -> targetHealth = v.floatValue());
    }

    @Override
    public void onEnable() {
        sendStatusMessage("锁血功能已开启");
    }

    @Override
    public void onDisable() {
        sendStatusMessage("锁血功能已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null) return;

        PlayerEntity player = getClient().player;
        if (player.getHealth() < targetHealth) {
            player.setHealth(targetHealth);
        }
    }

    public float getTargetHealth() {
        return targetHealth;
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
