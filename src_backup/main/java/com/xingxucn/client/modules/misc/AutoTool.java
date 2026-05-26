package com.xingxucn.client.modules.misc;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class AutoTool extends GameModule {
    private boolean isBreaking = false;
    private int lastSlot = -1;

    public AutoTool() {
        super("自动工具", "根据目标方块自动切换最优工具", "其他");
    }

    @Override
    protected void initSettings() {
    }

    @Override
    public void onEnable() {
        sendStatusMessage("自动工具已开启");
    }

    @Override
    public void onDisable() {
        if (lastSlot >= 0 && getClient().player != null) {
            setSelectedSlot(lastSlot);
            lastSlot = -1;
        }
        sendStatusMessage("自动工具已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;

        HitResult hitResult = getClient().crosshairTarget;
        boolean isLookingAtBlock = hitResult != null && hitResult.getType() == HitResult.Type.BLOCK;
        boolean isLeftClickHeld = getClient().options.attackKey.isPressed();

        if (isLookingAtBlock && isLeftClickHeld) {
            isBreaking = true;
            BlockPos pos = ((BlockHitResult) hitResult).getBlockPos();
            BlockState state = getClient().world.getBlockState(pos);
            switchToBestTool(state);
        } else if (isBreaking && !isLeftClickHeld) {
            if (lastSlot >= 0) {
                setSelectedSlot(lastSlot);
                lastSlot = -1;
            }
            isBreaking = false;
        }
    }

    private void switchToBestTool(BlockState state) {
        if (getClient().player == null) return;
        PlayerEntity player = getClient().player;

        int currentSlot = getSelectedSlot();
        int bestSlot = -1;
        float bestSpeed = 1.0f;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }

        if (bestSlot >= 0 && bestSlot != currentSlot) {
            lastSlot = currentSlot;
            setSelectedSlot(bestSlot);
            player.getInventory().updateItems();
        }
    }

    private int getSelectedSlot() {
        try {
            var field = getClient().player.getInventory().getClass().getDeclaredField("selectedSlot");
            field.setAccessible(true);
            return field.getInt(getClient().player.getInventory());
        } catch (Exception e) {
            return 0;
        }
    }

    private void setSelectedSlot(int slot) {
        try {
            var field = getClient().player.getInventory().getClass().getDeclaredField("selectedSlot");
            field.setAccessible(true);
            field.setInt(getClient().player.getInventory(), slot);
        } catch (Exception e) {
            // ignore
        }
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}

