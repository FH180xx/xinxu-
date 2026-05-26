package com.xingxucn.client.modules.combat;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AutoLock extends GameModule {
    
    private float lockSpeed = 0.15f;
    private int maxLockDistance = 20;
    private LivingEntity target;
    
    public AutoLock() {
        super("自动瞄准", "自动锁定最近的目标", "战斗");
    }

    @Override
    protected void initSettings() {
        registerSlider("锁定速度", 0.01, 1.0, 0.15, v -> lockSpeed = v.floatValue());
        registerSlider("最大距离", 1, 100, 20, v -> maxLockDistance = v.intValue());
    }

    @Override
    public void onEnable() {
        sendStatusMessage("自动瞄准功能已开启");
    }

    @Override
    public void onDisable() {
        target = null;
        sendStatusMessage("自动瞄准功能已关闭");
    }

    @Override
    public void onTick() {
        if (getClient() == null || getClient().player == null) return;
        
        if (target == null || !isValidTarget(target)) {
            findTarget();
        }
        
        if (target != null) {
            lockCameraToTarget();
        }
    }
    
    private boolean isValidTarget(LivingEntity entity) {
        if (entity == null || entity.isDead()) return false;
        if (entity == getClient().player) return false;
        if (entity.distanceTo(getClient().player) > maxLockDistance) return false;
        return true;
    }
    
    private void findTarget() {
        PlayerEntity player = getClient().player;
        if (player == null || getClient().world == null) return;
        
        Vec3d playerPos = player.getEyePos();
        Box searchBox = new Box(playerPos.add(-maxLockDistance, -maxLockDistance, -maxLockDistance), 
                               playerPos.add(maxLockDistance, maxLockDistance, maxLockDistance));
        
        List<LivingEntity> entities = getClient().world.getEntitiesByClass(LivingEntity.class, 
            searchBox, 
            entity -> isValidTarget(entity));
        
        if (entities.isEmpty()) {
            target = null;
            return;
        }
        
        entities.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(player)));
        target = entities.get(0);
    }
    
    private void lockCameraToTarget() {
        if (getClient().player == null || target == null) return;
        
        float yaw = calculateYaw(target);
        float pitch = calculatePitch(target);
        
        PlayerEntity player = getClient().player;
        
        player.setYaw(lerp(player.getYaw(), yaw, lockSpeed));
        player.setPitch(lerp(player.getPitch(), pitch, lockSpeed));
    }
    
    private float calculateYaw(LivingEntity target) {
        if (getClient().player == null) return 0;
        
        double x = target.getX() - getClient().player.getX();
        double z = target.getZ() - getClient().player.getZ();
        
        float yaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90;
        if (yaw < 0) yaw += 360;
        return yaw;
    }
    
    private float calculatePitch(LivingEntity target) {
        if (getClient().player == null) return 0;
        
        double x = target.getX() - getClient().player.getX();
        double y = target.getEyeY() - getClient().player.getEyeY();
        double z = target.getZ() - getClient().player.getZ();
        
        double distance = Math.sqrt(x * x + z * z);
        float pitch = (float) Math.toDegrees(Math.atan2(-y, distance));
        return pitch;
    }
    
    private float lerp(float start, float end, float factor) {
        float diff = end - start;
        while (diff < -180) diff += 360;
        while (diff > 180) diff -= 360;
        return start + diff * factor;
    }
    
    public float getLockSpeed() {
        return lockSpeed;
    }
    
    public int getMaxLockDistance() {
        return maxLockDistance;
    }
    
    public LivingEntity getTarget() {
        return target;
    }
    
    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
