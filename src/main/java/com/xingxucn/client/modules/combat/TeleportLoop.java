package com.xingxucn.client.modules.combat;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;

/**
 * 循环传送模块
 * 功能：
 * 1. 指定目标传送 - 传送到指定玩家身边
 * 2. 环绕目标 - 在目标周围绕圈传送
 * 3. 重复传送 - 持续传送到目标位置
 * 4. 传送到目标后方 - 传送到目标头部后方
 */
public class TeleportLoop extends GameModule {

    // 传送模式
    private int modeIndex = 0; // 0=指定目标, 1=环绕, 2=重复, 3=目标后方
    private int targetFilterIndex = 0; // 0=玩家, 1=生物

    // 目标相关
    private PlayerEntity currentTarget = null;

    // 传送参数
    private float range = 3.0f;
    private float heightOffset = 0.0f; // 高度偏移
    private float behindDistance = 2.0f; // 后方距离
    private float orbitRadius = 2.5f; // 环绕半径
    private float orbitSpeed = 0.5f; // 环绕速度（弧度/秒）
    private int teleportInterval = 3; // 传送间隔(tick)
    private int tickCounter = 0;

    // 环绕角度
    private double orbitAngle = 0;

    public TeleportLoop() {
        super("循环传送", "多种传送模式攻击目标", "战斗");
    }

    @Override
    protected void initSettings() {
        registerDropdown("传送模式", new String[]{"指定目标", "环绕目标", "重复传送", "目标后方"}, v -> modeIndex = v);
        registerSlider("传送范围", 1, 10, 3, v -> range = v.floatValue());
        registerSlider("高度偏移", -5, 5, 0, v -> heightOffset = v.floatValue());
        registerSlider("后方距离", 0.5, 5, 2, v -> behindDistance = v.floatValue());
        registerSlider("环绕半径", 1, 5, 2.5, v -> orbitRadius = v.floatValue());
        registerSlider("环绕速度", 0.1, 2, 0.5, v -> orbitSpeed = v.floatValue());
        registerSlider("传送间隔", 1, 20, 3, v -> teleportInterval = v.intValue());
    }

    @Override
    public void onEnable() {
        currentTarget = null;
        orbitAngle = 0;
        tickCounter = 0;
    }

    @Override
    public void onDisable() {
        currentTarget = null;
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;

        tickCounter++;
        if (tickCounter < teleportInterval) return;
        tickCounter = 0;

        // 查找目标
        PlayerEntity target = findTarget();
        if (target == null) {
            currentTarget = null;
            return;
        }
        currentTarget = target;

        // 根据模式传送
        switch (modeIndex) {
            case 0 -> teleportToTarget(target); // 指定目标
            case 1 -> teleportAroundTarget(target); // 环绕目标
            case 2 -> teleportRepeatToTarget(target); // 重复传送
            case 3 -> teleportBehindTarget(target); // 目标后方
        }
    }

    /**
     * 查找最近的目标
     */
    private PlayerEntity findTarget() {
        PlayerEntity player = getClient().player;
        if (player == null) return null;

        Vec3d playerPos = player.getEyePos();
        Box searchBox = new Box(playerPos.add(-range, -range, -range),
                playerPos.add(range, range, range));

        List<PlayerEntity> players = getClient().world.getEntitiesByClass(PlayerEntity.class,
                searchBox, entity -> entity != player && !entity.isDead());

        if (players.isEmpty()) return null;

        players.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(player)));
        return players.get(0);
    }

    /**
     * 传送到目标旁边
     */
    private void teleportToTarget(PlayerEntity target) {
        PlayerEntity player = getClient().player;
        if (player == null) return;

        Vec3d targetPos = target.getEyePos();
        Vec3d playerPos = player.getEyePos();
        Vec3d direction = targetPos.subtract(playerPos).normalize();

        // 计算目标位置（在目标旁边）
        double offsetX = direction.x * 1.5;
        double offsetZ = direction.z * 1.5;
        double offsetY = heightOffset;

        Vec3d dest = new Vec3d(
                targetPos.x - offsetX,
                targetPos.y + offsetY - 1.0,
                targetPos.z - offsetZ
        );

        teleportTo(dest);
    }

    /**
     * 环绕目标传送
     */
    private void teleportAroundTarget(PlayerEntity target) {
        PlayerEntity player = getClient().player;
        if (player == null) return;

        // 更新环绕角度
        orbitAngle += orbitSpeed * 0.05; // 假设每tick约0.05秒

        Vec3d targetPos = target.getEyePos();

        // 计算环绕位置
        double destX = targetPos.x + Math.cos(orbitAngle) * orbitRadius;
        double destZ = targetPos.z + Math.sin(orbitAngle) * orbitRadius;
        double destY = targetPos.y - 1.0 + heightOffset;

        teleportTo(new Vec3d(destX, destY, destZ));
    }

    /**
     * 重复传送到目标
     */
    private void teleportRepeatToTarget(PlayerEntity target) {
        PlayerEntity player = getClient().player;
        if (player == null) return;

        Vec3d targetPos = target.getEyePos();
        Vec3d playerPos = player.getEyePos();

        // 计算方向
        Vec3d direction = targetPos.subtract(playerPos).normalize();

        // 传送到目标方向，但保持一定距离
        double distance = Math.min(range, player.distanceTo(target) - 1.0);
        Vec3d dest = playerPos.add(direction.multiply(distance));
        dest = new Vec3d(dest.x, targetPos.y - 1.0 + heightOffset, dest.z);

        teleportTo(dest);
    }

    /**
     * 传送到目标后方
     */
    private void teleportBehindTarget(PlayerEntity target) {
        PlayerEntity player = getClient().player;
        if (player == null) return;

        // 获取目标朝向
        float yaw = target.getYaw();
        float yawRad = (float) Math.toRadians(yaw);

        // 计算后方位置（在目标朝向的相反方向）
        double behindX = target.getX() - (double) ((float) Math.sin(yawRad)) * behindDistance;
        double behindZ = target.getZ() + (double) ((float) Math.cos(yawRad)) * behindDistance;
        double behindY = target.getY() + heightOffset;

        // 确保落点安全
        behindY = findSafeHeight((float) behindX, (float) behindY, (float) behindZ);

        teleportTo(new Vec3d(behindX, behindY, behindZ));
    }

    /**
     * 执行传送
     */
    private void teleportTo(Vec3d dest) {
        PlayerEntity player = getClient().player;
        if (player == null) return;

        try {
            // 使用PlayerMoveC2SPacket传送
            getClient().player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    dest.x, dest.y, dest.z,
                    player.isOnGround(),
                    true // 第5个参数
            ));

            // 同步本地位置（防止客户端抖动）
            player.setPosition(dest.x, dest.y, dest.z);

        } catch (Exception e) {
            System.err.println("[TeleportLoop] Teleport failed: " + e.getMessage());
        }
    }

    /**
     * 查找安全高度（防止传送到半空中）
     */
    private double findSafeHeight(float x, float y, float z) {
        if (getClient().world == null) return y;

        BlockPos pos = new BlockPos((int) x, (int) y, (int) z);
        BlockPos below = pos.down();

        // 检查脚下方块是否固体
        if (getClient().world.getBlockState(below).isSolid()) {
            return y;
        }

        // 向下搜索安全位置
        for (int i = 0; i < 10; i++) {
            BlockPos check = below.down(i);
            if (getClient().world.getBlockState(check).isSolid()) {
                return check.getY() + 1.0;
            }
        }

        return y;
    }

    /**
     * 获取当前目标
     */
    public PlayerEntity getCurrentTarget() {
        return currentTarget;
    }
}