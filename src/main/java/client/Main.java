package client;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            ChatClient client = new ChatClient("src/main/resources/client_settings.txt");
            client.connect();
        } catch (IOException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
    }
}
