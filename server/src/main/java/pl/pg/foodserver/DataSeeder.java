package pl.pg.foodserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Przy pierwszym uruchomieniu (pusta baza) dodaje kilka produktów na start.
// Dane z Open Food Facts (https://pl.openfoodfacts.org), wartości na 100 g.
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private ProductRepository repository;

    @Override
    public void run(String... args) {
        // Legacy seed zostawiony jako no-op.
        // W praktyce dane importowane są przez ProductImporter z pliku CSV,
        // aby zainicjalizować bazę tylko raz i w sposób bardziej skalowalny.
        return;
    }
}
