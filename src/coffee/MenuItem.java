package coffee;

/** One thing on the menu. A record is a short class that only holds data. */
public record MenuItem(String id, String category, String name, String description, int price) {
}
