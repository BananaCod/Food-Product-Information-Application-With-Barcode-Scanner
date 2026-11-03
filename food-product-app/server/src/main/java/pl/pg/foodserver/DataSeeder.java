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
        if (repository.count() > 0) {
            return; // w bazie już coś jest
        }
        // kolejność: kod, nazwa, marka, kcal, białko, tłuszcz, węglowodany, cukry, sól
        repository.save(new Product("5449000054227", "Coca-Cola", "Coca-Cola", 42.0, 0.0, 0.0, 10.6, 10.6, 0.0));
        repository.save(new Product("9002490100070", "Red Bull", "Red Bull", 46.0, 0.0, 0.0, 11.0, 11.0, 0.1));
        repository.save(new Product("8000500179864", "Nutella", "Ferrero", 539.0, 6.3, 30.9, 57.2, 56.3, 0.11));
        repository.save(new Product("80052760", "Kinder Bueno", "Kinder", 575.0, 8.6, 37.0, 52.0, 41.0, 0.27));
        repository.save(new Product("5900951311505", "Snickers", "Mars", 489.0, 8.6, 23.0, 60.0, 51.0, 0.52));
        repository.save(new Product("4014400400007", "Toffifee", "Storck", 521.0, 6.0, 29.0, 58.9, 48.8, 0.27));
        repository.save(new Product("3045140105502", "Czekolada mleczna alpejska", "Milka", 539.0, 6.5, 31.0, 57.0, 55.0, 0.28));
        repository.save(new Product("5053990101573", "Pringles Original", "Pringles", 528.0, 6.2, 31.0, 54.0, 0.9, 1.0));
        repository.save(new Product("8076802085738", "Makaron Penne Rigate", "Barilla", 359.0, 13.0, 2.0, 71.0, 3.5, 0.01));
        repository.save(new Product("87157215", "Ketchup pomidorowy", "Heinz", 102.0, 1.2, 0.1, 23.2, 22.8, 1.8));
    }
}
