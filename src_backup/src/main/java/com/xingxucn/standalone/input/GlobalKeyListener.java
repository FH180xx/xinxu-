package com.xingxucn.standalone.input;

import java.awt.*;
import java.awt.event.*;

public class GlobalKeyListener {
    private static GlobalKeyListener instance;
    
    private boolean rightShiftPressed = false;
    private boolean leftShiftPressed = false;
    private boolean wasRightShiftPressed = false;
    private boolean wasLeftShiftPressed = false;
    private KeyPressListener listener;

    public static GlobalKeyListener getInstance() {
        if (instance == null) {
            instance = new GlobalKeyListener();
        }
        return instance;
    }

    private GlobalKeyListener() {}

    public void start() {
        try {
            Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
                if (event instanceof KeyEvent) {
                    KeyEvent keyEvent = (KeyEvent) event;
                    int id = keyEvent.getID();
                    
                    if (id == KeyEvent.KEY_PRESSED) {
                        handleKeyPress(keyEvent);
                    } else if (id == KeyEvent.KEY_RELEASED) {
                        handleKeyRelease(keyEvent);
                    }
                }
            }, AWTEvent.KEY_EVENT_MASK);
            
            System.out.println("[GlobalKeyListener] Started");
        } catch (Exception e) {
            System.err.println("[GlobalKeyListener] Failed to start: " + e.getMessage());
        }
    }

    private void handleKeyPress(KeyEvent event) {
        int keyCode = event.getKeyCode();
        
        if (keyCode == KeyEvent.VK_SHIFT) {
            if (event.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
                rightShiftPressed = true;
                if (!wasRightShiftPressed && listener != null) {
                    listener.onRightShiftPress();
                }
                wasRightShiftPressed = true;
            } else if (event.getKeyLocation() == KeyEvent.KEY_LOCATION_LEFT) {
                leftShiftPressed = true;
                if (!wasLeftShiftPressed && listener != null) {
                    listener.onLeftShiftPress();
                }
                wasLeftShiftPressed = true;
            }
        }
    }

    private void handleKeyRelease(KeyEvent event) {
        int keyCode = event.getKeyCode();
        
        if (keyCode == KeyEvent.VK_SHIFT) {
            if (event.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
                rightShiftPressed = false;
                wasRightShiftPressed = false;
            } else if (event.getKeyLocation() == KeyEvent.KEY_LOCATION_LEFT) {
                leftShiftPressed = false;
                wasLeftShiftPressed = false;
            }
        }
    }

    public void setListener(KeyPressListener listener) {
        this.listener = listener;
    }

    public interface KeyPressListener {
        void onRightShiftPress();
        void onLeftShiftPress();
    }
}
