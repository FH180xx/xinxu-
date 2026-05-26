package com.xingxucn.client.modules.render;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class ChestESP extends GameModule {
    private double range = 64.0;
    private Color chestColor = new Color(0, 255, 0, 100);
    private int renderMode = 0; // 0=Filled, 1=Outline, 2=Both

    private List<Box> trackedChests = new ArrayList<>();

    public ChestESP() {
        super("箱子透视", "高亮显示所有容器方块位置", "渲染");
    }

    @Override
    protected void initSettings() {
        registerSlider("检测范围", 1.0, 128.0, 64.0, v -> range = v);
        registerSlider("红色", 0.0, 255.0, 0.0, v -> {
            chestColor = new Color(v.intValue(), chestColor.getGreen(), chestColor.getBlue(), chestColor.getAlpha());
        });
        registerSlider("绿色", 0.0, 255.0, 255.0, v -> {
            chestColor = new Color(chestColor.getRed(), v.intValue(), chestColor.getBlue(), chestColor.getAlpha());
        });
        registerSlider("蓝色", 0.0, 255.0, 0.0, v -> {
            chestColor = new Color(chestColor.getRed(), chestColor.getGreen(), v.intValue(), chestColor.getAlpha());
        });
        registerSlider("透明度", 0.0, 255.0, 100.0, v -> {
            chestColor = new Color(chestColor.getRed(), chestColor.getGreen(), chestColor.getBlue(), v.intValue());
        });
        registerDropdown("渲染模式", new String[]{"填充", "边框", "两者"}, v -> renderMode = v);
    }

    @Override
    public void onEnable() {
        sendStatusMessage("箱子透视已开启");
    }

    @Override
    public void onDisable() {
        trackedChests.clear();
        sendStatusMessage("箱子透视已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;

        trackedChests.clear();
        updateChests();
    }

    private void updateChests() {
        if (getClient().world == null) return;
        BlockPos playerPos = getClient().player.getBlockPos();
        int renderDistance = getClient().options.getViewDistance().getValue();
        var playerChunk = getClient().player.getChunkPos();
        double maxRangeSq = range * range;

        for (int x = -renderDistance; x <= renderDistance; x++) {
            for (int z = -renderDistance; z <= renderDistance; z++) {
                try {
                    var chunk = getClient().world.getChunk(playerChunk.x + x, playerChunk.z + z);
                    for (BlockEntity entity : chunk.getBlockEntities().values()) {
                        // 检测所有容器类型：箱子、潜影盒、桶等
                        if (!(entity instanceof ChestBlockEntity) &&
                            !(entity instanceof ShulkerBoxBlockEntity)) continue;

                        BlockPos blockPos = entity.getPos();
                        if (blockPos.getSquaredDistance(playerPos) > maxRangeSq) continue;

                        Box box = entity.getCachedState().getOutlineShape(getClient().world, blockPos).getBoundingBox().offset(blockPos);
                        trackedChests.add(box);
                    }
                } catch (Exception e) {
                    // 区块可能未加载，跳过
                }
            }
        }
    }

    public void renderChestESP() {
        if (getClient().player == null || getClient().world == null || trackedChests.isEmpty()) return;

        for (Box chestBox : trackedChests) {
            int color = chestColor.getRGB();

            if (renderMode == 0 || renderMode == 2) {
                com.xingxucn.client.render.ESPRenderer.renderEntityBox(chestBox, color);
            }
            if (renderMode == 1) {
                com.xingxucn.client.render.ESPRenderer.renderEntityBox(chestBox, color);
            }
        }
    }

    public List<Box> getTrackedChests() {
        return trackedChests;
    }

    public double getRange() {
        return range;
    }

    public Color getChestColor() {
        return chestColor;
    }

    public int getRenderMode() {
        return renderMode;
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[XingXuCN] " + message), false);
        }
    }
}
