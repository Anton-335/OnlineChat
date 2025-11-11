package server;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            ChatServer server = new ChatServer("src/main/resources/server_settings.txt");
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
