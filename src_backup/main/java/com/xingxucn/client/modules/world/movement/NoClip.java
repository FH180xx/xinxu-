package com.xingxucn.client.modules.world.movement;

import com.xingxucn.client.modules.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoClip extends GameModule {
    private int packetsPerTick = 10;

    public NoClip() {
        super("穿墙", "通过发送多个小位移数据包伪装成网络延迟穿过方块", "运动");
    }

    @Override
    protected void initSettings() {
        registerSlider("发包数量", 1, 50, 10, v -> packetsPerTick = v.intValue());
    }

    @Override
    public void onEnable() {}

    @Override
    public void onDisable() {}

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int count = packetsPerTick;

        double prevX = client.player.getX();
        double prevY = client.player.getY();
        double prevZ = client.player.getZ();

        double velX = client.player.getVelocity().x;
        double velY = client.player.getVelocity().y;
        double velZ = client.player.getVelocity().z;

        double stepX = velX / count;
        double stepY = velY / count;
        double stepZ = velZ / count;

        for (int i = 0; i < count; i++) {
            prevX += stepX;
            prevY += stepY;
            prevZ += stepZ;

            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    prevX, prevY, prevZ,
                    client.player.isOnGround(),
                    true
            ));
        }
    }
}
