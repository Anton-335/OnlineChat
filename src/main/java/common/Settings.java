package common;

import java.io.*;
import java.util.Properties;

public class Settings {
    private final String host;
    private final int port;

    public Settings(String filePath) throws IOException {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(filePath)) {
            props.load(input);
        }
        this.host = props.getProperty("host", "localhost");
        this.port = Integer.parseInt(props.getProperty("port", "8080"));
    }

    public String getHost() { return host; }
    public int getPort() { return port; }
}