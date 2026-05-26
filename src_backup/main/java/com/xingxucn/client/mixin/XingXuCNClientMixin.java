package com.xingxucn.client.mixin;

import com.xingxucn.client.modules.ModuleManager;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class XingXuCNClientMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo ci) {
        try {
            ModuleManager.onTick();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
