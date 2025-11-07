package client;


import common.Logger;
import common.Settings;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient2 {
    private final String host;
    private final int port;
    private final Logger logger;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String username;

    public ChatClient2(String settingsFile) throws IOException {
        Settings settings = new Settings(settingsFile);
        this.host = settings.getHost();
        this.port = settings.getPort();
        this.logger = new Logger("client_file.log");
    }
    public void connect() throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);

        // Получить имя пользователя
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите ваше имя: ");
        username = scanner.nextLine();
        writer.println(username);

        // Запустить поток для получения сообщений
        new Thread(new MessageReceiver()).start();

        // Читать ввод пользователя
        String input;
        while (!(input = scanner.nextLine()).equals("/exit")) {
            writer.println(input);
            logger.log(username + ": " + input);
        }

        disconnect();
    }

    private void disconnect() {
        try {
            if (socket != null) {
                writer.println("/exit");
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при отключении: " + e.getMessage());
        }
    }

    private class MessageReceiver implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = reader.readLine()) != null) {
                    System.out.println(message);
                    logger.log(message);
                }
            } catch (IOException e) {
                System.err.println("Соединение с сервером потеряно: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            ChatClient client = new ChatClient("src/main/resources/client_settings.txt");
            client.connect();
        } catch (IOException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
    }
}