package com.xingxucn.client.mixin;

import com.xingxucn.client.modules.ModuleManager;
import com.xingxucn.client.modules.combat.IgnoreDeath;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    
    @Inject(method = "onGameStateChange", at = @At("HEAD"), cancellable = true)
    private void onGameStateChange(GameStateChangeS2CPacket packet, CallbackInfo ci) {
        IgnoreDeath ignoreDeath = (IgnoreDeath) ModuleManager.getModuleByName("忽略死亡");
        
        if (ignoreDeath != null && ignoreDeath.isEnabled()) {
            // 直接拦截所有游戏状态变化
            ci.cancel();
        }
    }
}
