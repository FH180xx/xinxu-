package com.xingxucn.client.adapter;

import com.xingxucn.standalone.core.Feature;
import com.xingxucn.standalone.core.FeatureManager;
import com.xingxucn.standalone.gui.StandaloneGUI;
import com.xingxucn.standalone.input.GlobalKeyListener;
import com.xingxucn.standalone.StandaloneMain;

public class StandaloneAdapter {
    private static StandaloneAdapter instance;
    private StandaloneGUI gui;
    private boolean initialized;

    public static StandaloneAdapter getInstance() {
        if (instance == null) {
            instance = new StandaloneAdapter();
        }
        return instance;
    }

    private StandaloneAdapter() {
        initialized = false;
    }

    public void initialize() {
        if (initialized) return;
        
        System.out.println("[Adapter] Initializing Standalone Adapter...");
        
        // 确保单例初始化
        gui = StandaloneGUI.getInstance();
        FeatureManager.getInstance();
        
        // 设置键盘监听
        GlobalKeyListener.getInstance().setListener(new GlobalKeyListener.KeyPressListener() {
            @Override
            public void onRightShiftPress() {
                toggleGUI();
            }

            @Override
            public void onLeftShiftPress() {
                toggleGUI();
            }
        });
        GlobalKeyListener.getInstance().start();
        
        // 启动 GUI（默认隐藏）
        gui.start();
        gui.setVisible(false);
        
        initialized = true;
        System.out.println("[Adapter] Standalone Adapter initialized!");
    }

    public void toggleGUI() {
        if (gui == null) return;
        
        if (gui.isVisible()) {
            gui.setVisible(false);
            System.out.println("[Adapter] GUI hidden");
        } else {
            gui.setVisible(true);
            gui.toFront();
            gui.requestFocus();
            gui.refreshFeatures();
            System.out.println("[Adapter] GUI shown");
        }
    }

    public void showGUI() {
        if (gui != null) {
            gui.setVisible(true);
            gui.toFront();
            gui.refreshFeatures();
        }
    }

    public void hideGUI() {
        if (gui != null) {
            gui.setVisible(false);
        }
    }

    public StandaloneGUI getGui() {
        return gui;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void shutdown() {
        if (!initialized) return;
        
        System.out.println("[Adapter] Shutting down Standalone Adapter...");
        
        if (gui != null) {
            gui.stop();
        }
        
        initialized = false;
    }
}
