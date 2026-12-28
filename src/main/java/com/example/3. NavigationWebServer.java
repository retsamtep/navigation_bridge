package net.runelite.navigation;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class NavigationWebServer {
    private static final int PORT = 8080;
    private static final Gson gson = new Gson();
    private static GameStateManager stateManager;

    public static void start(GameStateManager manager) throws Exception {
        stateManager = manager;
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/state", (exchange) -> {
            String response = gson.toJson(stateManager.getCurrentState());
            exchange.sendResponseHeaders(200, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        });
        server.setExecutor(Executors.newFixedThreadPool(1));
        server.start();
    }
}
