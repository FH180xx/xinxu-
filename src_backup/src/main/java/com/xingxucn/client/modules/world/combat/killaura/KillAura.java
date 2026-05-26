package com.xingxucn.client.modules.world.combat.killaura;

import com.xingxucn.client.modules.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class KillAura extends GameModule {
    private int attackCooldown = 0;
    private boolean wasRightClickPressed = false;
    private float clientYaw = 0;
    private float clientPitch = 0;
    private Entity currentTarget = null;

    // Settings values
    private float attackFrequency = 10;
    private float attackRange = 4.5f;
    private int attackModeIndex = 0;
    private int targetFilterIndex = 0;

    public KillAura() {
        super("自动攻击", "自动攻击附近的实体", "战斗");
    }

    @Override
    protected void initSettings() {
        registerSlider("攻击频率", 0, 100, 10, v -> attackFrequency = v.floatValue());
        registerSlider("攻击范围", 1, 10, 4.5, v -> attackRange = v.floatValue());
        registerDropdown("攻击模式", new String[]{"普通发包", "转向视角"}, v -> attackModeIndex = v);
        registerDropdown("攻击对象", new String[]{"玩家", "生物", "盔甲架", "隐身玩家"}, v -> targetFilterIndex = v);
    }

    @Override
    public void onEnable() {
        sendStatusMessage("自动攻击功能已开启");
    }

    @Override
    public void onDisable() {
        attackCooldown = 0;
        currentTarget = null;
        sendStatusMessage("自动攻击功能已关闭");
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        boolean isRightClickPressed = client.options.useKey.isPressed();
        if (isRightClickPressed && !wasRightClickPressed) {
            // 不再打开旧设置界面，使用统一设置界面
        }
        wasRightClickPressed = isRightClickPressed;

        if (attackCooldown > 0) {
            attackCooldown--;
            return;
        }

        Entity target = findNearestTarget(attackRange);
        currentTarget = target;
        
        if (target != null) {
            attackEntity(target);
            attackCooldown = (int) attackFrequency;
        }
    }

    private Entity findNearestTarget(double range) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return null;

        double rangeSq = range * range;

        List<Entity> entities = new ArrayList<>();
        for (Entity entity : client.world.getEntities()) {
            if (entity.squaredDistanceTo(client.player) > rangeSq) continue;
            if (isValidTarget(entity)) {
                entities.add(entity);
            }
        }

        if (entities.isEmpty()) return null;

        entities.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(client.player)));
        return entities.get(0);
    }

    private boolean isValidTarget(Entity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (entity == client.player) return false;
        if (entity.isRemoved()) return false;

        String target = switch (targetFilterIndex) {
            case 0 -> "玩家";
            case 1 -> "生物";
            case 2 -> "盔甲架";
            case 3 -> "隐身玩家";
            default -> "玩家";
        };

        if (target.equals("玩家")) {
            return entity instanceof PlayerEntity;
        } else if (target.equals("生物")) {
            return entity instanceof LivingEntity && entity instanceof net.minecraft.entity.mob.MobEntity;
        } else if (target.equals("盔甲架")) {
            return entity instanceof ArmorStandEntity;
        } else if (target.equals("隐身玩家")) {
            if (!(entity instanceof PlayerEntity)) return false;
            PlayerEntity player = (PlayerEntity) entity;
            return player.isInvisible();
        }

        return false;
    }

    private void attackEntity(Entity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null) return;

        String mode = switch (attackModeIndex) {
            case 0 -> "普通发包";
            case 1 -> "转向视角";
            default -> "普通发包";
        };
        if (mode.equals("普通发包")) {
            // 普通发包攻击（不转视角）
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        } else {
            // 转向视角攻击
            lookAtEntity(target);
            calculateClientLook(target);
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void lookAtEntity(Entity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Vec3d eyePos = client.player.getEyePos();
        Vec3d targetPos = target.getEyePos();
        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;

        double distance = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180 / Math.PI) - 90;
        float pitch = (float) -(MathHelper.atan2(dy, distance) * 180 / Math.PI);

        client.player.setYaw(yaw);
        client.player.setPitch(pitch);
    }

    private void calculateClientLook(Entity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Vec3d eyePos = client.player.getEyePos();
        Vec3d targetPos = target.getEyePos();
        double dx = targetPos.x - eyePos.x;
        double dy = targetPos.y - eyePos.y;
        double dz = targetPos.z - eyePos.z;

        clientYaw = (float) (MathHelper.atan2(dz, dx) * 180 / Math.PI) - 90;
        clientPitch = (float) -(MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI);
    }

    public float getClientYaw() { return clientYaw; }
    public float getClientPitch() { return clientPitch; }
    public Entity getCurrentTarget() { return currentTarget; }

    private void sendStatusMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
