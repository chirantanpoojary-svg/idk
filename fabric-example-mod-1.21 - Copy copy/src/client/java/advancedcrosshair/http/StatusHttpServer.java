package advancedcrosshair.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;

public class StatusHttpServer {

    private static HttpServer server;

    public static volatile boolean criticalHitReady;
    public static volatile boolean normalHitReady;
    public static volatile boolean cooldownZero;

    public static void updateState(boolean critical, boolean normal, boolean cooldown) {

    criticalHitReady = critical;
    normalHitReady = normal;
    cooldownZero = cooldown;
    }

    public static void start() {

        try {

            if (server != null) {
                return;
            }

            server = HttpServer.create(new InetSocketAddress(8080), 0);

            server.createContext("/status", new HttpHandler() {

                @Override
                public void handle(HttpExchange exchange) {

                    try {

                        String response =
                                "{"
                                + "\"criticalHitReady\":" + criticalHitReady + ","
                                + "\"normalHitReady\":" + normalHitReady + ","
                                + "\"cooldownZero\":" + cooldownZero
                                + "}";

                        exchange.getResponseHeaders().add("Content-Type", "application/json");

                        exchange.sendResponseHeaders(200, response.getBytes().length);

                        OutputStream os = exchange.getResponseBody();

                        os.write(response.getBytes());

                        os.close();

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                }
            });

            server.setExecutor(null);

            server.start();

            System.out.println("HTTP SERVER STARTED");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void stop() {

    if (server != null) {

        server.stop(0);
        server = null;

        System.out.println("HTTP SERVER STOPPED");
    }
    }
}