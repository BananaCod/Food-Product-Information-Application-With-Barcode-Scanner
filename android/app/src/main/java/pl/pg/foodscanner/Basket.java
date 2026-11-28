package pl.pg.foodscanner;

import java.util.ArrayList;
import java.util.List;

// Koszyk trzymany w pamięci aplikacji (znika po jej zamknięciu).
public class Basket {

    public static class Item {
        public Product product;
        public double grams;
    }

    private static final List<Item> items = new ArrayList<>();

    public static List<Item> getItems() {
        return items;
    }

    // ten sam produkt dodany drugi raz -> sumujemy gramy
    public static void add(Product product, double grams) {
        for (Item item : items) {
            if (item.product.barcode.equals(product.barcode)) {
                item.grams += grams;
                return;
            }
        }
        Item item = new Item();
        item.product = product;
        item.grams = grams;
        items.add(item);
    }

    public static void clear() {
        items.clear();
    }

    // wartość odżywcza dla podanej gramatury, gdy dane są na 100 g
    public static double calc(Double per100g, double grams) {
        if (per100g == null) {
            return 0;
        }
        return per100g * grams / 100.0;
    }
}