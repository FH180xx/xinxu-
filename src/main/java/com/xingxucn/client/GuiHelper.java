package com.xingxucn.client;

import com.xingxucn.client.gui.framework.PanelScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class GuiHelper {

    // 保存打开面板前的屏幕
    private static Screen backgroundScreen = null;

    public static void toggleGui() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        if (client.currentScreen instanceof PanelScreen) {
            // 关闭面板，恢复之前的屏幕
            client.setScreen(backgroundScreen);
            backgroundScreen = null;
            XingXuCNClient.guiOpen = false;
        } else {
            // 保存当前屏幕作为背景
            backgroundScreen = client.currentScreen;
            XingXuCNClient.guiOpen = true;

            PanelScreen panelScreen = PanelScreen.INSTANCE;
            panelScreen.setBackgroundScreen(backgroundScreen);
            client.setScreen(panelScreen);

            if (client.player != null) {
                client.player.sendMessage(Text.literal("[XingXuCN] §aGUI 已打开！"), false);
            }
        }
    }

    public static void closeGui() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        client.setScreen(backgroundScreen);
        backgroundScreen = null;
        XingXuCNClient.guiOpen = false;
    }
}
