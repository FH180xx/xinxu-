package com.xingxucn.standalone;

import com.xingxucn.standalone.core.FeatureManager;
import com.xingxucn.standalone.gui.StandaloneGUI;
import com.xingxucn.standalone.input.GlobalKeyListener;
import com.xingxucn.standalone.ipc.IPCServer;
import com.xingxucn.standalone.ipc.Message;

public class StandaloneMain {
    private static StandaloneMain instance;
    
    private StandaloneGUI gui;
    private IPCServer ipcServer;
    private GlobalKeyListener keyListener;
    private boolean running;

    public static StandaloneMain getInstance() {
        if (instance == null) {
            instance = new StandaloneMain();
        }
        return instance;
    }

    private StandaloneMain() {
        running = false;
    }

    public void start() {
        if (running) return;
        running = true;

        System.out.println("==================================");
        System.out.println("      星序 - 完全独立版");
        System.out.println("  (零依赖原版API)");
        System.out.println("==================================");

        // 初始化 GUI
        System.out.println("[Main] Initializing GUI...");
        gui = StandaloneGUI.getInstance();

        // 初始化 IPC 服务器
        System.out.println("[Main] Starting IPC Server...");
        ipcServer = IPCServer.getInstance();
        ipcServer.setListener(this::handleIPCMessage);
        ipcServer.start();

        // 初始化全局键盘监听
        System.out.println("[Main] Starting Global Key Listener...");
        keyListener = GlobalKeyListener.getInstance();
        keyListener.setListener(new GlobalKeyListener.KeyPressListener() {
            @Override
            public void onRightShiftPress() {
                toggleGUI();
            }

            @Override
            public void onLeftShiftPress() {
                toggleGUI();
            }
        });
        keyListener.start();

        // 启动 GUI（默认隐藏）
        System.out.println("[Main] System ready! Press Shift to open GUI.");
        gui.start();
        gui.setVisible(false);
    }

    public void stop() {
        if (!running) return;
        running = false;

        System.out.println("[Main] Shutting down...");
        
        if (ipcServer != null) {
            ipcServer.stop();
        }
        
        if (gui != null) {
            gui.stop();
        }

        System.out.println("[Main] Shutdown complete.");
    }

    private void toggleGUI() {
        if (gui.isVisible()) {
            gui.setVisible(false);
            System.out.println("[Main] GUI hidden");
        } else {
            gui.setVisible(true);
            gui.toFront();
            gui.requestFocus();
            System.out.println("[Main] GUI shown");
        }
    }

    private void handleIPCMessage(Message message) {
        System.out.println("[Main] Received message: " + message);
        
        switch (message.getType()) {
            case Message.TYPE_PING:
                ipcServer.broadcast(new Message(Message.TYPE_PING, "Pong"));
                break;
                
            case Message.TYPE_GET_FEATURES:
                ipcServer.broadcast(new Message(
                    Message.TYPE_FEATURES_UPDATE,
                    FeatureManager.getInstance().getFeatures()
                ));
                break;
                
            case Message.TYPE_TOGGLE_FEATURE:
                String featureId = (String) message.getData();
                FeatureManager.getInstance().toggleFeature(featureId);
                break;
                
            case Message.TYPE_SHOW_GUI:
                if (gui != null) {
                    gui.setVisible(true);
                    gui.toFront();
                }
                break;
                
            case Message.TYPE_HIDE_GUI:
                if (gui != null) {
                    gui.setVisible(false);
                }
                break;
        }
    }

    public boolean isRunning() {
        return running;
    }

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("      星序 - 完全独立版启动");
        System.out.println("==================================");
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (instance != null && instance.isRunning()) {
                instance.stop();
            }
        }));

        StandaloneMain main = StandaloneMain.getInstance();
        main.start();
    }
}
