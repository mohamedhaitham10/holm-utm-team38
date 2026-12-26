package holm;

import com.sun.net.httpserver.HttpServer;
import holm.dataaccess.Database;
import holm.domain.controller.AlertController;
import holm.view.WebView;
import java.net.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("Africa/Cairo"));

        String url = System.getenv().getOrDefault("HOLM_URL",
                "jdbc:h2:./data/holm;MODE=MySQL;NON_KEYWORDS=OPERATOR,USER,KEY,VALUE");
        Database.connect(url, System.getenv().getOrDefault("HOLM_USER", "sa"),
                System.getenv().getOrDefault("HOLM_PASSWORD", ""));
        Database.initializeDemo();

        var server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", Integer.getInteger("port", 8738)), 0);
        server.createContext("/", new WebView());

        var timer = Executors.newSingleThreadScheduledExecutor();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            timer.shutdownNow();
            server.stop(0);
            try {
                Database.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));

        timer.scheduleAtFixedRate(() -> {
            try {
                new AlertController().tick(LocalDateTime.now());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 2, TimeUnit.SECONDS);

        server.start();
        if (Boolean.getBoolean("browse") && java.awt.Desktop.isDesktopSupported()) {
            try {
                java.awt.Desktop.getDesktop()
                        .browse(new URI("http://127.0.0.1:" + server.getAddress().getPort() + "/"));
            } catch (Exception e) {
                System.err.println("Open the local address below in your browser.");
            }
        }
        System.out.println(
                "HOLM running at http://127.0.0.1:" + server.getAddress().getPort() + " / Ctrl+C to stop");
    }
}
