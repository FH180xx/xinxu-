package com.xingxucn.standalone.ipc;

import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int TYPE_PING = 0;
    public static final int TYPE_GET_FEATURES = 1;
    public static final int TYPE_TOGGLE_FEATURE = 2;
    public static final int TYPE_SET_FEATURE = 3;
    public static final int TYPE_FEATURES_UPDATE = 4;
    public static final int TYPE_KEY_PRESS = 5;
    public static final int TYPE_SHOW_GUI = 6;
    public static final int TYPE_HIDE_GUI = 7;

    private int type;
    private Object data;
    private long timestamp;

    public Message(int type, Object data) {
        this.type = type;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public int getType() { return type; }
    public Object getData() { return data; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "Message[type=" + type + ", data=" + data + "]";
    }
}
