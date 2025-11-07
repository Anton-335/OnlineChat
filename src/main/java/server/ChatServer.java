package server;

import common.Logger;
import common.Settings;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ChatServer {
    private final int port;
    private final Logger logger;
    private final List<ClientHandler> clients;
    private boolean running;

    public ChatServer(String settingsFile) throws IOException {
        Settings settings = new Settings(settingsFile);
        this.port = settings.getPort();
        this.logger = new Logger("server_file.log");
        this.clients = new ArrayList<>();
        this.running = true;
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        logger.log("Сервер запущен на порту " + port);
        while (running) {
            Socket clientSocket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(clientSocket, this, logger);
            synchronized (clients) {
                clients.add(handler);
            }
            new Thread(handler).start();
        }

        serverSocket.close();
    }

    public void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
        logger.log(message);
    }

    public void removeClient(ClientHandler handler) {
        synchronized (clients) {
            clients.remove(handler);
        }
    }

    public static void main(String[] args) {
        try {
            ChatServer server = new ChatServer("src/main/resources/server_settings.txt");
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}