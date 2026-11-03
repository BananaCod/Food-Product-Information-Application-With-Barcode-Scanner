package pl.pg.foodserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Endpointy REST (dane w JSON):
//   GET  /api/products            - lista wszystkich produktów
//   GET  /api/products/{barcode}  - jeden produkt          (200 albo 404)
//   POST /api/products            - dodanie produktu       (201, 400 albo 409)
//   PUT  /api/products/{barcode}  - poprawienie produktu   (200, 400 albo 404)
@RestController
public class ProductController {

    @Autowired
    private ProductRepository repository;

    @GetMapping("/api/products")
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    @GetMapping("/api/products/{barcode}")
    public ResponseEntity<Object> getProduct(@PathVariable String barcode) {
        Optional<Product> product = repository.findById(barcode);
        if (product.isEmpty()) {
            return ResponseEntity.status(404).body(error("Nie znaleziono produktu"));
        }
        return ResponseEntity.ok(product.get());
    }

    // synchronized - gdy dwa telefony dodają ten sam kod w tej samej chwili,
    // drugi musi poczekać i dostanie 409 (produkt już istnieje)
    @PostMapping("/api/products")
    public synchronized ResponseEntity<Object> addProduct(@RequestBody Product product) {
        String problem = validate(product);
        if (problem != null) {
            return ResponseEntity.status(400).body(error(problem));
        }
        if (repository.existsById(product.getBarcode())) {
            return ResponseEntity.status(409).body(error("Produkt o tym kodzie już istnieje"));
        }
        repository.save(product);
        return ResponseEntity.status(201).body(product);
    }

    @PutMapping("/api/products/{barcode}")
    public ResponseEntity<Object> updateProduct(@PathVariable String barcode, @RequestBody Product product) {
        if (!repository.existsById(barcode)) {
            return ResponseEntity.status(404).body(error("Nie znaleziono produktu"));
        }
        product.setBarcode(barcode); // kod bierzemy z adresu
        String problem = validate(product);
        if (problem != null) {
            return ResponseEntity.status(400).body(error(problem));
        }
        repository.save(product);
        return ResponseEntity.ok(product);
    }

    // Sprawdza dane produktu. Zwraca opis błędu albo null, gdy wszystko jest dobrze.
    private String validate(Product p) {
        if (p.getBarcode() == null || !p.getBarcode().matches("\\d{8}|\\d{13}")) {
            return "Kod kreskowy musi mieć 8 lub 13 cyfr";
        }
        if (p.getName() == null || p.getName().isBlank()) {
            return "Nazwa jest wymagana";
        }
        if (p.getKcal() == null || p.getProtein() == null || p.getFat() == null || p.getCarbohydrates() == null) {
            return "Kalorie, białko, tłuszcz i węglowodany są wymagane";
        }
        if (isNegative(p.getKcal()) || isNegative(p.getProtein()) || isNegative(p.getFat())
                || isNegative(p.getCarbohydrates()) || isNegative(p.getSugars()) || isNegative(p.getSalt())) {
            return "Wartości odżywcze nie mogą być ujemne";
        }
        return null;
    }

    private boolean isNegative(Double value) {
        return value != null && value < 0;
    }

    // Odpowiedź z błędem, np. {"error": "Nie znaleziono produktu"}
    private Map<String, String> error(String message) {
        Map<String, String> map = new HashMap<>();
        map.put("error", message);
        return map;
    }
}
