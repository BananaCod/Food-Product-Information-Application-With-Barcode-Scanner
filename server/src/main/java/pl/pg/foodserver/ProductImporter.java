package pl.pg.foodserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Importer danych uruchamiany raz, gdy baza jest pusta.
// Odczytuje produkty z lokalnego pliku CSV i dodaje je do tabeli products.
// Format: barcode,name,brand,kcal,protein,fat,carbohydrates,sugars,salt[,weight,imageUrl]
@Component
public class ProductImporter implements CommandLineRunner {

    @Autowired
    private ProductRepository repository;

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            return;
        }

        Path csvPath = Path.of("data", "openfoodfacts_sample.csv");
        if (!Files.exists(csvPath)) {
            return;
        }

        List<Product> products = loadProducts(csvPath);
        if (!products.isEmpty()) {
            repository.saveAll(products);
        }
    }

    private List<Product> loadProducts(Path csvPath) throws IOException {
        List<Product> products = new ArrayList<>();

        try (var reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return products;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] values = line.split(",", -1);
                if (values.length < 9) {
                    continue;
                }

                Product product = parseProduct(values);
                if (product != null) {
                    products.add(product);
                }
            }
        }

        return products;
    }

    private Product parseProduct(String[] values) {
        String barcode = clean(values[0]);
        String name = clean(values[1]);
        String brand = clean(values[2]);

        if (barcode.isBlank() || name.isBlank()) {
            return null;
        }

        Product product = new Product(
                barcode,
                name,
                brand,
                parseDouble(values[3]),
                parseDouble(values[4]),
                parseDouble(values[5]),
                parseDouble(values[6]),
                parseDouble(values[7]),
                parseDouble(values[8])
        );

        // opcjonalne kolumny: gramatura opakowania i link do zdjęcia
        if (values.length > 9) {
            product.setWeight(parseDouble(values[9]));
        }
        if (values.length > 10 && !clean(values[10]).isBlank()) {
            product.setImageUrl(clean(values[10]));
        }
        return product;
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}