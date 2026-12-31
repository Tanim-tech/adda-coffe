package coffee;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The rules for taking an order. No web code here, so it is easy to test. */
public class OrderService {
    public record Order(int number, String time, String name, String phone, String items, int total) {
    }

    private final Path file;

    public OrderService(Path file) {
        this.file = file;
    }

    /**
     * Checks the form, calculates the total and saves the order.
     * Prices come from Menu, never from the browser, so a visitor cannot change them.
     * synchronized: two orders at the same moment cannot get the same number.
     */
    public synchronized Order place(Map<String, String> form) throws IOException {
        String name = form.getOrDefault("name", "").replaceAll("\\p{Cntrl}", " ").trim();
        String phone = form.getOrDefault("phone", "").trim();
        if (name.isEmpty() || name.length() > 60) {
            throw new IllegalArgumentException("Please enter your name (up to 60 letters).");
        }
        if (!phone.matches("01[3-9][0-9]{8}")) {
            throw new IllegalArgumentException("Please enter an 11 digit mobile number, like 01XXXXXXXXX.");
        }

        List<String> lines = new ArrayList<>();
        int total = 0;
        for (MenuItem item : Menu.all()) {
            String text = form.getOrDefault("qty." + item.id(), "0");
            if (!text.matches("[0-9]{1,2}") || Integer.parseInt(text) > 20) {
                throw new IllegalArgumentException("Quantity must be between 0 and 20.");
            }
            int quantity = Integer.parseInt(text);
            if (quantity > 0) {
                lines.add(quantity + " x " + item.name());
                total += quantity * item.price();
            }
        }
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        String time = LocalDateTime.now(ZoneId.of("Asia/Dhaka")).format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"));
        Order order = new Order(all().size() + 1, time, name, phone, String.join(", ", lines), total);
        // One order per line, fields separated by tabs.
        String row = String.join("\t", String.valueOf(order.number()), time, name, phone, order.items(),
                String.valueOf(total)) + "\n";
        Files.writeString(file, row, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        return order;
    }

    public synchronized List<Order> all() throws IOException {
        List<Order> orders = new ArrayList<>();
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] f = line.split("\t");
                if (f.length == 6) {
                    orders.add(new Order(Integer.parseInt(f[0]), f[1], f[2], f[3], f[4], Integer.parseInt(f[5])));
                }
            }
        }
        return orders;
    }
}
