package server;

import common.Logger;
import org.junit.jupiter.api.Test;


public class ServerTest {
    @Test
    public void testLogger() {
        Logger logger = new Logger("test.log");
        logger.log("Тестовое сообщение");

    }
}