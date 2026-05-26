package com.xingxucn.client.modules.render;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ESP extends GameModule {
    private boolean showPlayers = true;
    private boolean showMobs = false;
    private boolean showChests = true;
    private boolean showItems = false;
    private float range = 100f;

    private List<Entity> trackedEntities = new ArrayList<>();
    private List<Box> trackedChests = new ArrayList<>();

    public ESP() {
        super("实体透视", "显示实体和箱子的轮廓", "渲染");
    }

    @Override
    protected void initSettings() {
        registerSlider("检测范围", 10, 200, 100, v -> range = v.floatValue());
        registerToggle("显示玩家", true, v -> showPlayers = v);
        registerToggle("显示生物", false, v -> showMobs = v);
        registerToggle("显示箱子", true, v -> showChests = v);
        registerToggle("显示物品", false, v -> showItems = v);
    }

    @Override
    public void onEnable() {
        sendStatusMessage("实体透视功能已开启");
    }

    @Override
    public void onDisable() {
        trackedEntities.clear();
        trackedChests.clear();
        sendStatusMessage("实体透视功能已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;

        trackedEntities.clear();
        trackedChests.clear();

        updateEntities();
        updateChests();
    }

    private void updateEntities() {
        double playerX = getClient().player.getX();
        double playerY = getClient().player.getY();
        double playerZ = getClient().player.getZ();
        
        for (Entity entity : getClient().world.getEntities()) {
            if (entity == null || entity.isRemoved()) continue;
            
            double entityX = entity.getX();
            double entityY = entity.getY();
            double entityZ = entity.getZ();
            double distX = entityX - playerX;
            double distY = entityY - playerY;
            double distZ = entityZ - playerZ;
            double dist = Math.sqrt(distX * distX + distY * distY + distZ * distZ);
            if (dist > range) continue;

            if (showPlayers && entity instanceof PlayerEntity && entity != getClient().player) {
                trackedEntities.add(entity);
            } else if (showMobs && entity instanceof MobEntity) {
                trackedEntities.add(entity);
            }
        }
    }

    private void updateChests() {
        double playerX = getClient().player.getX();
        double playerY = getClient().player.getY();
        double playerZ = getClient().player.getZ();
        
        Iterable<BlockEntity> blockEntities = getClient().world.getBlockEntities();
        for (BlockEntity blockEntity : blockEntities) {
            if (blockEntity == null || blockEntity.isRemoved()) continue;

            BlockPos pos = blockEntity.getPos();
            double blockCenterX = pos.getX() + 0.5;
            double blockCenterY = pos.getY() + 0.5;
            double blockCenterZ = pos.getZ() + 0.5;
            double distX = blockCenterX - playerX;
            double distY = blockCenterY - playerY;
            double distZ = blockCenterZ - playerZ;
            double dist = Math.sqrt(distX * distX + distY * distY + distZ * distZ);
            if (dist > range) continue;

            if (showChests && blockEntity instanceof ChestBlockEntity) {
                Box box = blockEntity.getCachedState().getOutlineShape(getClient().world, pos).getBoundingBox();
                trackedChests.add(box.offset(pos));
            }
        }
    }

    public void renderESP() {
        if (getClient().player == null || getClient().world == null) return;
        
        for (Entity entity : trackedEntities) {
            Box box = entity.getBoundingBox();
            com.xingxucn.client.render.ESPRenderer.renderEntityBox(box, 0xFFFFFFFF);
        }

        for (Box chestBox : trackedChests) {
            com.xingxucn.client.render.ESPRenderer.renderEntityBox(chestBox, 0xFFCCCCCC);
        }
    }

    public List<Entity> getTrackedEntities() {
        return trackedEntities;
    }

    public List<Box> getTrackedChests() {
        return trackedChests;
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
