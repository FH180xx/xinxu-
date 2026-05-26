package com.xingxucn.standalone.ipc;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class IPCClient {
    private static final int PORT = 42069;
    private static IPCClient instance;
    
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private boolean connected;
    private ClientListener listener;
    private Thread receiveThread;

    public static IPCClient getInstance() {
        if (instance == null) {
            instance = new IPCClient();
        }
        return instance;
    }

    private IPCClient() {
        connected = false;
    }

    public void connect() {
        if (connected) return;
        
        try {
            socket = new Socket("localhost", PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            connected = true;
            
            System.out.println("[IPC] Client connected");
            
            receiveThread = new Thread(() -> {
                try {
                    while (connected) {
                        Message message = (Message) in.readObject();
                        if (listener != null) {
                            listener.onMessageReceived(message);
                        }
                    }
                } catch (IOException | ClassNotFoundException e) {
                    if (connected) {
                        System.out.println("[IPC] Connection lost");
                    }
                }
            }, "IPC-Client-Receive");
            receiveThread.start();
            
        } catch (IOException e) {
            System.out.println("[IPC] Failed to connect: " + e.getMessage());
        }
    }

    public void disconnect() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            if (receiveThread != null) receiveThread.interrupt();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(Message message) {
        try {
            if (out != null && connected) {
                out.writeObject(message);
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void setListener(ClientListener listener) {
        this.listener = listener;
    }

    public interface ClientListener {
        void onMessageReceived(Message message);
    }
}
