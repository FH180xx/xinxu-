package com.xingxucn.client.mixin;

import com.xingxucn.client.XingXuCNClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mouse mixin - 仅用于事件追踪，不拦截或取消事件。
 * 当使用 Screen 面板时，Minecraft 会自动将事件路由到 Screen。
 */
@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    private int getScaledX() {
        double mouseX = this.client.mouse.getX();
        int scaledWidth = this.client.getWindow().getScaledWidth();
        int width = this.client.getWindow().getWidth();
        return (int)(mouseX * (double)scaledWidth / (double)width);
    }
    
    private int getScaledY() {
        double mouseY = this.client.mouse.getY();
        int scaledHeight = this.client.getWindow().getScaledHeight();
        int height = this.client.getWindow().getHeight();
        return (int)(mouseY * (double)scaledHeight / (double)height);
    }
}
