package com.xingxucn.client.modules.world.movement.flight;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

public class Flight extends GameModule {
    private boolean wasFlyingBefore;
    private boolean wasCreativeOrSpectator;
    private double flightSpeed = 0.1;

    public Flight() {
        super("飞行", "在任意游戏模式中启用飞行", "玩家");
    }

    @Override
    protected void initSettings() {
        registerSlider("飞行速度", 0.02, 0.5, 0.1, v -> flightSpeed = v);
    }

    @Override
    public void onEnable() {
        if (getClient().player == null) return;

        GameMode gameMode = getClient().interactionManager.getCurrentGameMode();
        wasCreativeOrSpectator = gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR;
        wasFlyingBefore = getClient().player.getAbilities().flying;

        if (!wasCreativeOrSpectator) {
            PlayerAbilities abilities = getClient().player.getAbilities();
            abilities.allowFlying = true;
            abilities.flying = true;
            getClient().player.sendAbilitiesUpdate();
        }

        sendStatusMessage("飞行功能已开启");
    }

    @Override
    public void onDisable() {
        if (getClient().player == null) return;

        GameMode gameMode = getClient().interactionManager.getCurrentGameMode();
        boolean isCreativeOrSpectator = gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR;

        if (!isCreativeOrSpectator) {
            PlayerAbilities abilities = getClient().player.getAbilities();
            abilities.allowFlying = false;
            abilities.flying = false;
            getClient().player.sendAbilitiesUpdate();
        }

        sendStatusMessage("飞行功能已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;

        GameMode gameMode = getClient().interactionManager.getCurrentGameMode();
        boolean isCreativeOrSpectator = gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR;

        if (!isCreativeOrSpectator) {
            PlayerAbilities abilities = getClient().player.getAbilities();
            abilities.allowFlying = true;
            abilities.flying = true;
        }

        handleMovement();
    }

    private void handleMovement() {
        if (getClient().player == null) return;

        if (getClient().options.jumpKey.isPressed()) {
            getClient().player.setVelocity(getClient().player.getVelocity().add(0, flightSpeed, 0));
        }

        if (getClient().options.sneakKey.isPressed()) {
            getClient().player.setVelocity(getClient().player.getVelocity().add(0, -flightSpeed, 0));
        }
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
