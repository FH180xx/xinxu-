package com.xingxucn.client.mixin;

import com.xingxucn.client.modules.ModuleManager;
import com.xingxucn.client.modules.combat.IgnoreDeath;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class PacketInterceptorMixin {
    
    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true)
    private static <T extends PacketListener> void onHandlePacket(Packet<T> packet, T listener, CallbackInfo ci) {
        IgnoreDeath ignoreDeath = (IgnoreDeath) ModuleManager.getModuleByName("忽略死亡");
        
        if (ignoreDeath != null && ignoreDeath.isEnabled()) {
            // 拦截健康更新数据包（防止生命值设为0）
            if (packet instanceof HealthUpdateS2CPacket healthPacket) {
                // 如果生命值小于1，阻止此数据包
                if (healthPacket.getHealth() < 1.0f) {
                    ci.cancel();
                    return;
                }
            }
            
            // 拦截实体状态数据包（防止死亡状态）
            if (packet instanceof EntityStatusS2CPacket statusPacket) {
                // 状态3和4是与死亡相关的
                if (statusPacket.getStatus() == 3 || statusPacket.getStatus() == 4) {
                    ci.cancel();
                    return;
                }
            }
        }
    }
}
