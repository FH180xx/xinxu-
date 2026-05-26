package com.xingxucn.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在游戏HUD渲染后注入自定义UI渲染
 */
@Mixin(InGameHud.class)
public class InGameHudMixin {

    static {
        System.out.println("[InGameHudMixin] ========== MIXIN CLASS LOADED ==========");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        System.out.println("[InGameHudMixin] onRender CALLED! guiOpen=" + com.xingxucn.client.XingXuCNClient.guiOpen);
        
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        
        try {
            com.xingxucn.client.XingXuCNClient.renderUI(context, client);
        } catch (Throwable e) {
            System.err.println("[InGameHudMixin] Render error:");
            e.printStackTrace();
        }
    }
}
