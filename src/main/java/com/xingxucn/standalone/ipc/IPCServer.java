package com.xingxucn.standalone.ipc;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class IPCServer {
    private static final int PORT = 42069;
    private static IPCServer instance;
    
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private boolean running;
    private ServerListener listener;

    public static IPCServer getInstance() {
        if (instance == null) {
            instance = new IPCServer();
        }
        return instance;
    }

    private IPCServer() {
        clients = new ArrayList<>();
        running = false;
    }

    public void start() {
        if (running) return;
        
        running = true;
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                System.out.println("[IPC] Server started on port " + PORT);
                
                while (running) {
                    try {
                        Socket socket = serverSocket.accept();
                        ClientHandler handler = new ClientHandler(socket);
                        clients.add(handler);
                        new Thread(handler).start();
                        System.out.println("[IPC] New client connected");
                    } catch (IOException e) {
                        if (running) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }, "IPC-Server").start();
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        for (ClientHandler client : clients) {
            client.close();
        }
        clients.clear();
    }

    public void broadcast(Message message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public void setListener(ServerListener listener) {
        this.listener = listener;
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private ObjectOutputStream out;
        private ObjectInputStream in;
        private boolean active;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            this.active = true;
        }

        @Override
        public void run() {
            try {
                out = new ObjectOutputStream(socket.getOutputStream());
                in = new ObjectInputStream(socket.getInputStream());

                while (active) {
                    try {
                        Message message = (Message) in.readObject();
                        if (listener != null) {
                            listener.onMessageReceived(message);
                        }
                    } catch (ClassNotFoundException e) {
                        e.printStackTrace();
                    }
                }
            } catch (IOException e) {
                if (active) {
                    System.out.println("[IPC] Client disconnected");
                }
            } finally {
                close();
            }
        }

        public void sendMessage(Message message) {
            try {
                if (out != null) {
                    out.writeObject(message);
                    out.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public void close() {
            active = false;
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            clients.remove(this);
        }
    }

    public interface ServerListener {
        void onMessageReceived(Message message);
    }
}
