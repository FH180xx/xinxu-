package com.xingxucn.client.mixin;

import com.xingxucn.client.modules.ModuleManager;
import com.xingxucn.client.modules.combat.IgnoreDeath;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerDeathMixin {
    
    @Inject(method = "onDeath", at = @At("HEAD"), cancellable = true)
    private void onPlayerDeath(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player != MinecraftClient.getInstance().player) return;
        
        IgnoreDeath ignoreDeath = (IgnoreDeath) ModuleManager.getModuleByName("忽略死亡");
        
        if (ignoreDeath != null && ignoreDeath.isEnabled()) {
            // 取消死亡逻辑
            ci.cancel();
            
            // 立即恢复生命值
            player.setHealth(20.0f);
            
            // 清除伤害
            player.hurtTime = 0;
            player.deathTime = 0;
        }
    }
    
    @Inject(method = "tick", at = @At("HEAD"))
    private void onPlayerTick(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player != MinecraftClient.getInstance().player) return;
        
        IgnoreDeath ignoreDeath = (IgnoreDeath) ModuleManager.getModuleByName("忽略死亡");
        
        if (ignoreDeath != null && ignoreDeath.isEnabled()) {
            // 防止进入死亡状态
            if (player.deathTime > 0) {
                player.deathTime = 0;
            }
        }
    }
}
