package coffee;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Small tests without any library. */
public class OrderServiceTest {
    static int passed = 0;

    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError("FAILED: " + what);
        passed++;
    }

    static Map<String, String> form(String name, String phone, String latte) {
        return new HashMap<>(Map.of("name", name, "phone", phone, "qty.latte", latte));
    }

    static void rejected(OrderService s, Map<String, String> f, String what) throws Exception {
        try {
            s.place(f);
            check(false, what);
        } catch (IllegalArgumentException e) {
            passed++;
        }
    }

    public static void main(String[] args) throws Exception {
        Path file = Files.createTempDirectory("orders").resolve("orders.tsv");
        OrderService service = new OrderService(file);

        rejected(service, form("", "01700000000", "1"), "empty name");
        rejected(service, form("A", "12345", "1"), "bad phone");
        rejected(service, form("A", "01700000000", "0"), "empty cart");
        rejected(service, form("A", "01700000000", "21"), "too many");
        rejected(service, form("A", "01700000000", "-1"), "negative");
        check(service.all().isEmpty(), "rejected orders are not saved");

        Map<String, String> f = form("A\tB", "01700000000", "2");
        f.put("price", "1"); // a visitor trying to set the price
        OrderService.Order first = service.place(f);
        check(first.total() == 480, "total uses menu prices");
        check(service.place(form("C", "01800000000", "1")).number() == 2, "numbers increase");
        check(new OrderService(file).all().size() == 2, "orders survive a restart");
        check(service.all().get(0).name().equals("A B"), "tabs cannot break the file");
        check(Server.html("<script>").equals("&lt;script&gt;"), "HTML is escaped");
        System.out.println("All " + passed + " checks passed.");
    }
}
