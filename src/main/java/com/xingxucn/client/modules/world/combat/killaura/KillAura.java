package com.xingxucn.client.modules.world.combat.killaura;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * 杀戮光环 - 自动攻击周围实体
 * 支持多种模式，包括头部向下但视角不向下的模式
 */
public class KillAura extends GameModule {

    // 攻击模式: 0=玩家头部朝下(正常发包), 1=玩家头部朝下(只发攻击包), 2=玩家头部朝下(假旋转)
    private int modeIndex = 0;
    private String[] modes = {"正常发包", "只发攻击包", "假旋转"};

    // 攻击目标
    private LivingEntity target = null;

    // 攻击参数
    private double minRange = 0.0;
    private double maxRange = 5.0;
    private double attackSpeed = 10.0; // 每秒攻击次数 (0-500)
    private int attackDelay = 0; // 攻击间隔计数器
    private int maxDelay = 50; // 根据速度计算的最大延迟

    // 假旋转模式专用
    private float fakePitch = 0.0f; // 假俯仰角
    private float fakeYaw = 0.0f; // 假偏航角
    private float lastRealPitch = 0.0f;
    private float lastRealYaw = 0.0f;

    // 头部向下模式专用
    private boolean wasHeadDown = false;

    public KillAura() {
        super("杀戮光环", "自动攻击周围实体", "战斗");
    }

    @Override
    protected void initSettings() {
        registerSlider("最小范围", 0.0, 10.0, minRange, v -> minRange = v);
        registerSlider("最大范围", 0.1, 500.0, maxRange, v -> maxRange = v);
        registerSlider("攻击速度", 0.0, 500.0, attackSpeed, v -> {
            attackSpeed = v;
            updateAttackDelay();
        });
        registerDropdown("攻击模式", modes, idx -> modeIndex = idx);
    }

    private void updateAttackDelay() {
        if (attackSpeed <= 0) {
            maxDelay = Integer.MAX_VALUE;
        } else {
            // 速度转换为延迟 (每秒attackSpeed次，所以延迟 = 20/attackSpeed 帧)
            maxDelay = Math.max(1, (int) (20.0 / attackSpeed));
        }
    }

    @Override
    public void onEnable() {
        updateAttackDelay();
        sendStatusMessage("杀戮光环已开启");
    }

    @Override
    public void onDisable() {
        target = null;
        resetFakeRotation();
        sendStatusMessage("杀戮光环已关闭");
    }

    @Override
    public void onTick() {
        if (getClient() == null || getClient().player == null || getClient().world == null) return;

        // 查找目标
        if (target == null || !isValidTarget(target)) {
            findTarget();
        }

        if (target == null) return;

        // 更新攻击延迟
        attackDelay++;
        if (attackDelay < maxDelay) return;
        attackDelay = 0;

        // 根据模式执行攻击
        switch (modeIndex) {
            case 0 -> attackModeNormal();
            case 1 -> attackModeAttackPacketOnly();
            case 2 -> attackModeFakeRotation();
        }
    }

    /**
     * 模式0: 正常发包 - 玩家头部实际朝下
     */
    private void attackModeNormal() {
        MinecraftClient mc = getClient();
        ClientPlayerEntity player = mc.player;

        // 存储原始旋转
        float originalPitch = player.getPitch();
        float originalYaw = player.getYaw();

        try {
            // 看向目标
            lookAtEntity(target);

            // 发送攻击包
            sendAttackPacket(target);

        } finally {
            // 恢复原始旋转
            player.setPitch(originalPitch);
            player.setYaw(originalYaw);
            player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    player.getX(), player.getY(), player.getZ(),
                    player.isOnGround(), true));
        }
    }

    /**
     * 模式1: 只发攻击包 - 不改变玩家头部朝向，但发送攻击交互包
     */
    private void attackModeAttackPacketOnly() {
        MinecraftClient mc = getClient();

        // 直接发送攻击交互包（不改变头部朝向）
        sendAttackPacket(target);

        // 如果目标在范围内，尝试瞬发攻击
        if (target != null && isInRange(target)) {
            mc.player.networkHandler.sendPacket(
                PlayerInteractEntityC2SPacket.attack(target, mc.player.isSprinting()));
        }
    }

    /**
     * 模式2: 假旋转 - 发送假的旋转包让服务器认为玩家在看目标
     * 但客户端实际视角不变
     */
    private void attackModeFakeRotation() {
        MinecraftClient mc = getClient();
        ClientPlayerEntity player = mc.player;

        // 记录真实旋转
        lastRealPitch = player.getPitch();
        lastRealYaw = player.getYaw();

        // 计算目标旋转
        float[] targetRotation = getRotationToEntity(target);
        fakePitch = targetRotation[0];
        fakeYaw = targetRotation[1];

        try {
            // 应用假旋转（只对服务器）
            player.setPitch(fakePitch);
            player.setYaw(fakeYaw);
            player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    player.getX(), player.getY(), player.getZ(),
                    player.isOnGround(), true));

            // 发送攻击包
            sendAttackPacket(target);

            // 立即恢复真实旋转
            player.setPitch(lastRealPitch);
            player.setYaw(lastRealYaw);
            player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    player.getX(), player.getY(), player.getZ(),
                    player.isOnGround(), true));

        } catch (Exception e) {
            // 确保恢复旋转
            player.setPitch(lastRealPitch);
            player.setYaw(lastRealYaw);
        }
    }

    /**
     * 发送攻击包
     */
    private void sendAttackPacket(Entity target) {
        MinecraftClient mc = getClient();
        if (mc.player == null || target == null) return;

        // 发送 Interaction Packet (攻击)
        mc.player.networkHandler.sendPacket(
            PlayerInteractEntityC2SPacket.attack(target, mc.player.isSprinting()));
    }

    /**
     * 看向目标实体
     */
    private void lookAtEntity(Entity entity) {
        MinecraftClient mc = getClient();
        if (entity == null || mc.player == null) return;

        Vec3d eyePos = new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getStandingEyeHeight(), mc.player.getZ());
        Vec3d targetPos = new Vec3d(entity.getX(), entity.getY() + entity.getStandingEyeHeight() * 0.5, entity.getZ());

        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;

        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) MathHelper.wrapDegrees(MathHelper.atan2(-dx, dz) * (180.0 / Math.PI));
        float pitch = (float) MathHelper.wrapDegrees(MathHelper.atan2(-dy, horizontalDist) * (180.0 / Math.PI));

        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                mc.player.isOnGround(), true));
    }

    /**
     * 计算到实体的旋转
     */
    private float[] getRotationToEntity(Entity entity) {
        MinecraftClient mc = getClient();
        if (entity == null || mc.player == null) return new float[]{0f, 0f};

        Vec3d eyePos = new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getStandingEyeHeight(), mc.player.getZ());
        Vec3d targetPos = new Vec3d(entity.getX(), entity.getY() + entity.getStandingEyeHeight() * 0.5, entity.getZ());

        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;

        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) MathHelper.wrapDegrees(MathHelper.atan2(-dx, dz) * (180.0 / Math.PI));
        float pitch = (float) MathHelper.wrapDegrees(MathHelper.atan2(-dy, horizontalDist) * (180.0 / Math.PI));

        return new float[]{pitch, yaw};
    }

    /**
     * 查找最近的有效目标
     */
    private void findTarget() {
        MinecraftClient mc = getClient();
        if (mc.world == null || mc.player == null) return;

        double closestDist = Double.MAX_VALUE;
        LivingEntity closest = null;

        Iterable<Entity> entities = mc.world.getEntities();
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity)) continue;
            if (entity == mc.player) continue;
            if (!isValidTarget((LivingEntity) entity)) continue;

            double dist = mc.player.distanceTo(entity);
            if (dist < closestDist && dist <= maxRange) {
                closestDist = dist;
                closest = (LivingEntity) entity;
            }
        }

        target = closest;
    }

    /**
     * 检查目标是否有效
     */
    private boolean isValidTarget(LivingEntity entity) {
        if (entity == null || entity.isDead()) return false;
        if (entity == getClient().player) return false;
        if (entity instanceof PlayerEntity) return false; // 默认不攻击玩家
        return isInRange(entity);
    }

    /**
     * 检查目标是否在攻击范围内
     */
    private boolean isInRange(LivingEntity entity) {
        MinecraftClient mc = getClient();
        if (mc.player == null || entity == null) return false;

        double dist = mc.player.distanceTo(entity);
        return dist >= minRange && dist <= maxRange;
    }

    /**
     * 重置假旋转
     */
    private void resetFakeRotation() {
        MinecraftClient mc = getClient();
        if (mc.player != null) {
            mc.player.setPitch(lastRealPitch);
            mc.player.setYaw(lastRealYaw);
        }
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(net.minecraft.text.Text.literal("[杀戮光环] " + message), false);
        }
    }
}
