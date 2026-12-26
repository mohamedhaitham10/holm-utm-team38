package holm.view;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static holm.view.Presentation.*;

public final class WebView implements HttpHandler {
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        try {
            String host = "127.0.0.1:" + ex.getLocalAddress().getPort();
            String origin = ex.getRequestHeaders().getFirst("Origin");
            if (!host.equals(ex.getRequestHeaders().getFirst("Host"))
                    || (origin != null && !origin.equals("http://" + host))) {
                send(ex, 403, "text/plain", "Local demo only");
                return;
            }

            if (path.equals("/api") && ex.getRequestMethod().equals("POST")) {
                byte[] bytes = ex.getRequestBody().readNBytes(16385);
                if (bytes.length > 16384)
                    throw new IllegalArgumentException("Form too large.");

                Map<String, String> fields = new HashMap<>();
                for (String item : new String(bytes, StandardCharsets.UTF_8).split("&")) {
                    String[] pair = item.split("=", 2);
                    if (pair.length == 2)
                        fields.put(pair[0], URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
                }

                var form = new FlightPlanForm(fields);
                int id = Integer.parseInt(fields.getOrDefault("id", "0"));
                String action = fields.getOrDefault("action", "");
                Object output = switch (action) {
                    case "catalog" -> form.catalog();
                    case "submit" -> {
                        form.submitFlightPlan();
                        yield form.output;
                    }
                    case "revise" -> form.revise(id);
                    default -> new AlertPanel().handle(action, id, fields.get("mode"));
                };
                send(ex, 200, "application/json", json(output));
            } else if (Set.of("/", "/app.js", "/style.css").contains(path)) {
                try (var stream = getClass().getResourceAsStream(path.equals("/") ? "/index.html" : path)) {
                    send(ex, 200,
                            path.equals("/") ? "text/html"
                                    : path.endsWith("js") ? "text/javascript" : "text/css",
                            new String(Objects.requireNonNull(stream).readAllBytes(),
                                    StandardCharsets.UTF_8));
                }
            } else
                send(ex, 404, "text/plain", "Page not found");
        } catch (IllegalArgumentException | IllegalStateException | java.time.DateTimeException e) {
            send(ex, 400, "application/json", json(obj("error", e.getMessage())));
        } catch (RuntimeException e) {
            e.printStackTrace();
            send(ex, 500, "application/json",
                    json(obj("error", "Could not complete this operation. Check the Java console.")));
        } finally {
            ex.close();
        }
    }

    private void send(HttpExchange ex, int status, String type, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'self'; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'");

        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }
}
