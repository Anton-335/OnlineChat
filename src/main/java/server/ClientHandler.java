package server;

import common.Logger;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ChatServer server;
    private final Logger logger;
    private BufferedReader reader;
    private PrintWriter writer;
    private String username;

    public ClientHandler(Socket socket, ChatServer server, Logger logger) throws IOException {
        this.socket = socket;
        this.server = server;
        this.logger = logger;

        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {
            // Получить имя пользователя
            writer.println("Введите ваше имя:");
            username = reader.readLine();
            if (username == null) return;

            String welcomeMessage = username + " присоединился к чату.";
            server.broadcast(welcomeMessage, this);
            logger.log(welcomeMessage);

            String inputLine;
            while ((inputLine = reader.readLine()) != null) {
                if ("/exit".equals(inputLine)) {
                    break;
                }
                String message = username + ": " + inputLine;
                server.broadcast(message, this);
            }
        } catch (IOException e) {
            System.err.println("Ошибка обработки клиента: " + e.getMessage());
        } finally {
            close();
        }
    }

    public void sendMessage(String message) {
        writer.println(message);
    }

    private void close() {
        try {
            if (username != null) {
                String leaveMessage = username + " покинул чат.";
                server.broadcast(leaveMessage, this);
                logger.log(leaveMessage);
            }
            reader.close();
            writer.close();
            socket.close();
            server.removeClient(this);
        } catch (IOException e) {
            System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
        }
    }
}