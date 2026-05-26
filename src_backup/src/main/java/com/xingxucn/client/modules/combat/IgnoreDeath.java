package com.xingxucn.client.modules.combat;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

public class IgnoreDeath extends GameModule {

    public IgnoreDeath() {
        super("忽略死亡", "拒绝执行死亡屏幕，保持用户输入正常", "战斗");
    }

    @Override
    public void onEnable() {
        sendStatusMessage("忽略死亡功能已开启 - 拒绝执行死亡逻辑");
    }

    @Override
    public void onDisable() {
        sendStatusMessage("忽略死亡功能已关闭");
    }

    @Override
    public void onTick() {
        if (getClient() == null || getClient().player == null) return;

        PlayerEntity player = getClient().player;
        
        // 保持生命值满值
        if (player.getHealth() < 20.0f) {
            player.setHealth(20.0f);
        }
        
        // 保持饥饿值满值
        if (player.getHungerManager().getFoodLevel() < 20) {
            player.getHungerManager().setFoodLevel(20);
        }
        
        // 清除伤害
        if (player.hurtTime > 0) {
            player.hurtTime = 0;
        }
        
        // 清除死亡时间
        if (player.deathTime > 0) {
            player.deathTime = 0;
        }
        
        // 复活时间归零
        player.timeUntilRegen = 0;
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
