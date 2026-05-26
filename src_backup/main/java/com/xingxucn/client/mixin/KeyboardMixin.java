package com.xingxucn.client.mixin;

import com.xingxucn.client.XingXuCNClient;
import com.xingxucn.client.gui.framework.PanelScreen;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    private static final long DEBOUNCE_DELAY = 500;
    private long lastToggleTime = 0;
    private boolean isGuiToggleInProgress = false;

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        int key = input.key();
        int scanCode = input.scancode();

        // 如果面板打开，优先路由按键到面板
        Screen current = MinecraftClient.getInstance().currentScreen;
        if (current instanceof PanelScreen) {
            PanelScreen panel = (PanelScreen) current;
            // 面板设置中的按键绑定捕获
            if (action == GLFW.GLFW_PRESS) {
                if (panel.handleKeyPress(key, scanCode, 0)) {
                    ci.cancel();
                    return;
                }
            }
            // ESC关闭面板
            if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_PRESS) {
                ci.cancel();
                panel.close();
                return;
            }
        }

        // 只在按下时检测
        if (action != GLFW.GLFW_PRESS) {
            isGuiToggleInProgress = false;
            return;
        }
        
        // 如果正在处理切换，忽略本次按键
        if (isGuiToggleInProgress) return;
        
        // 只检测右Shift键
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastToggleTime < DEBOUNCE_DELAY) return;
            
            lastToggleTime = currentTime;
            isGuiToggleInProgress = true;
            
            try {
                XingXuCNClient.toggleGuiOpen();
                ci.cancel();
            } catch (Exception e) {
                System.err.println("[KeyboardMixin] Error toggling GUI: " + e.getMessage());
                e.printStackTrace();
                isGuiToggleInProgress = false;
            }
        }
    }
}
