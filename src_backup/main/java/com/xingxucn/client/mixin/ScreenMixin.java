package com.xingxucn.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在所有Screen渲染后注入自定义UI渲染
 * 确保主菜单等界面也能显示自定义GUI
 */
@Mixin(Screen.class)
public class ScreenMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void onScreenRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getWindow() == null) return;
        
        try {
            com.xingxucn.client.XingXuCNClient.renderUI(context, client);
        } catch (Throwable e) {
            // 静默忽略渲染错误，防止游戏崩溃
        }
    }
}
