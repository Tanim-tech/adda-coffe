package coffee;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The web server. It uses only what comes with the JDK. */
public class Server {
    private final OrderService orders;
    private final String adminPassword;

    private Server(OrderService orders, String adminPassword) {
        this.orders = orders;
        this.adminPassword = adminPassword;
    }

    public static HttpServer start(int port, Path ordersFile, String adminPassword) throws IOException {
        Server app = new Server(new OrderService(ordersFile), adminPassword);
        // 127.0.0.1 means only this computer can open the site.
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", app::handle);
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        start(8080, Path.of("orders.tsv"), System.getenv("ADMIN_PASSWORD"));
        System.out.println("Open http://localhost:8080   (press Ctrl+C to stop)");
    }

    private void handle(HttpExchange x) throws IOException {
        try (x) {
            String route = x.getRequestMethod() + " " + x.getRequestURI().getPath();
            switch (route) { // only these addresses exist, so no other file can be read
                case "GET /" -> file(x, "index.html", "text/html");
                case "GET /style.css" -> file(x, "style.css", "text/css");
                case "GET /app.js" -> file(x, "app.js", "text/javascript");
                case "GET /api/menu" -> send(x, 200, "application/json", menuJson());
                case "POST /api/orders" -> order(x);
                case "GET /admin" -> admin(x);
                default -> send(x, 404, "text/plain", "Not found");
            }
        } catch (Exception e) {
            e.printStackTrace(); // details stay in the terminal, not in the browser
            send(x, 500, "text/plain", "Something went wrong.");
        }
    }

    private void order(HttpExchange x) throws IOException {
        byte[] body = x.getRequestBody().readNBytes(4001);
        if (body.length > 4000) {
            send(x, 413, "text/plain", "Request too large.");
            return;
        }
        try {
            Map<String, String> form = new HashMap<>();
            for (String pair : new String(body, StandardCharsets.UTF_8).split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    form.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                }
            }
            OrderService.Order o = orders.place(form);
            send(x, 201, "text/plain", "Order #" + o.number() + " received. Total ৳" + o.total() + ". Pay at pickup.");
        } catch (IllegalArgumentException e) {
            send(x, 400, "text/plain", e.getMessage());
        }
    }

    /** Owner's page, protected by a password (HTTP Basic login, user name "admin"). */
    private void admin(HttpExchange x) throws IOException {
        if (adminPassword == null || adminPassword.length() < 8) {
            send(x, 503, "text/plain", "Set ADMIN_PASSWORD (8+ characters) and restart to use this page.");
            return;
        }
        String expected = "Basic " + Base64.getEncoder()
                .encodeToString(("admin:" + adminPassword).getBytes(StandardCharsets.UTF_8));
        String given = x.getRequestHeaders().getFirst("Authorization");
        if (given == null || !MessageDigest.isEqual(expected.getBytes(), given.getBytes())) {
            x.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"Orders\"");
            send(x, 401, "text/plain", "Login needed.");
            return;
        }
        StringBuilder page = new StringBuilder("<!DOCTYPE html><meta charset=utf-8><title>Orders</title>"
                + "<link rel=stylesheet href=/style.css><main><h1>Orders</h1><div class=scroll><table>"
                + "<tr><th>#<th>Time<th>Name<th>Phone<th>Items<th>Total</tr>");
        for (OrderService.Order o : orders.all().reversed()) {
            page.append("<tr><td>").append(o.number()).append("<td>").append(html(o.time()))
                    .append("<td>").append(html(o.name())).append("<td>").append(html(o.phone()))
                    .append("<td>").append(html(o.items())).append("<td>৳").append(o.total()).append("</tr>");
        }
        send(x, 200, "text/html", page.append("</table></div></main>").toString());
    }

    /** Turns special characters into plain text, so a typed name can never run as code. */
    static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String menuJson() {
        // The values come from Menu.java (our own text, without quotes or backslashes).
        List<String> rows = new ArrayList<>();
        for (MenuItem m : Menu.all()) {
            rows.add("{\"id\":\"%s\",\"category\":\"%s\",\"name\":\"%s\",\"description\":\"%s\",\"price\":%d}"
                    .formatted(m.id(), m.category(), m.name(), m.description(), m.price()));
        }
        return "[" + String.join(",", rows) + "]";
    }

    private static void file(HttpExchange x, String name, String type) throws IOException {
        send(x, 200, type, Files.readString(Path.of("public", name)));
    }

    private static void send(HttpExchange x, int status, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        x.sendResponseHeaders(status, bytes.length);
        x.getResponseBody().write(bytes);
    }
}
