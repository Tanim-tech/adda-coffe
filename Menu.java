package coffee;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The menu. To change items or prices, edit only this file. */
public final class Menu {
    private static final Map<String, MenuItem> ITEMS = new LinkedHashMap<>(); // keeps the order below

    static {
        add("espresso", "Coffee", "Espresso", "Short and strong", 120);
        add("americano", "Coffee", "Americano", "Espresso with hot water", 150);
        add("cappuccino", "Coffee", "Cappuccino", "Espresso, steamed milk and foam", 220);
        add("latte", "Coffee", "Cafe Latte", "Smooth and milky", 240);
        add("cold-coffee", "Cold", "Cold Coffee", "Chilled, blended with milk", 260);
        add("lemonade", "Cold", "Mint Lemonade", "Fresh lemon and mint", 140);
        add("brownie", "Snacks", "Chocolate Brownie", "Warm and fudgy", 180);
        add("sandwich", "Snacks", "Chicken Sandwich", "Grilled, with salad", 250);
    }

    private static void add(String id, String category, String name, String description, int price) {
        ITEMS.put(id, new MenuItem(id, category, name, description, price));
    }

    public static MenuItem find(String id) {
        return ITEMS.get(id);
    }

    public static List<MenuItem> all() {
        return List.copyOf(ITEMS.values());
    }
}
