package com.xingxucn.client.mixin;

import com.xingxucn.client.gui.framework.PanelScreen;
import com.xingxucn.client.GuiHelper;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    static {
        System.out.println("[KeyboardMixin] Class loaded! Mixin is active!");
    }

    private static final long DEBOUNCE_DELAY = 500L;
    private long lastToggleTime = 0L;
    private boolean isGuiToggleInProgress = false;

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void onKey(long window, int key, KeyInput input, CallbackInfo ci) {
        int scancode = input.scancode();
        int modifiers = input.modifiers();

        System.out.println("[KeyboardMixin] onKey called! key=" + key + ", scancode=" + scancode + ", modifiers=" + modifiers);

        // 面板打开时的按键处理
        Screen current = MinecraftClient.getInstance().currentScreen;
        if (current instanceof PanelScreen) {
            PanelScreen panel = (PanelScreen) current;
            if (panel.handleKeyPress(key, scancode, modifiers)) {
                ci.cancel();
                return;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                ci.cancel();
                panel.close();
                return;
            }
        }

        // 只处理右Shift键 (按下的action值是1)
        if (key != GLFW.GLFW_KEY_RIGHT_SHIFT) return;

        if (isGuiToggleInProgress) {
            ci.cancel();
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastToggleTime < DEBOUNCE_DELAY) {
            ci.cancel();
            return;
        }

        System.out.println("[KeyboardMixin] Right Shift detected!");
        lastToggleTime = currentTime;
        isGuiToggleInProgress = true;

        try {
            GuiHelper.toggleGui();
            ci.cancel();
        } catch (Exception e) {
            System.err.println("[KeyboardMixin] Error: " + e.getMessage());
            e.printStackTrace();
            isGuiToggleInProgress = false;
        }
    }
}