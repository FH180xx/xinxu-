package com.xingxucn.client.modules.world.movement.speed;

import com.xingxucn.client.modules.GameModule;
import com.xingxucn.client.modules.ModuleManager;
import com.xingxucn.client.modules.world.movement.flight.Flight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class Speed extends GameModule {
    private boolean wasWPressed = false;
    private boolean isSpeeding = false;
    private double speedMultiplier = 1.5;

    public Speed() {
        super("速度提升", "按住W键时提升移动速度", "玩家");
    }

    @Override
    protected void initSettings() {
        registerSlider("速度倍率", 1.0, 3.0, 1.5, v -> speedMultiplier = v);
    }

    @Override
    public void onEnable() {
        sendStatusMessage("速度提升功能已开启");
    }

    @Override
    public void onDisable() {
        isSpeeding = false;
        sendStatusMessage("速度提升功能已关闭");
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        boolean isWPressed = client.options.forwardKey.isPressed();

        if (isWPressed && !wasWPressed) {
            isSpeeding = true;
        } else if (!isWPressed && wasWPressed) {
            isSpeeding = false;
        }

        wasWPressed = isWPressed;

        if (isSpeeding && isWPressed) {
            applySpeedBoost();
        }
    }

    private void applySpeedBoost() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Flight flight = (Flight) ModuleManager.getModuleByName("Flight");
        boolean isFlying = flight != null && flight.isEnabled();

        double baseSpeed = isFlying ? 0.15 : 0.2873;
        double speed = baseSpeed * speedMultiplier;

        Vec3d velocity = client.player.getVelocity();
        Vec3d movement = new Vec3d(
            client.player.getRotationVec(1.0f).x * speed,
            0,
            client.player.getRotationVec(1.0f).z * speed
        );

        client.player.setVelocity(
            movement.x,
            velocity.y,
            movement.z
        );
    }

    private void sendStatusMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
