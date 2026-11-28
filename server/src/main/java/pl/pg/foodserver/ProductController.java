package pl.pg.foodserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Endpointy REST (dane w JSON):
//   GET  /api/products                  - lista wszystkich produktów
//   GET  /api/products/{barcode}        - jeden produkt          (200 albo 404)
//   POST /api/products                  - dodanie produktu       (201, 400 albo 409)
//   POST /api/products/{barcode}/image  - zdjęcie produktu       (200, 400 albo 404)
@RestController
public class ProductController {

    private static final Pattern QUANTITY =
            Pattern.compile("^\\s*(\\d+(?:[.,]\\d+)?)\\s*(kg|g|ml|l)\\b", Pattern.CASE_INSENSITIVE);

    @Autowired
    private ProductRepository repository;

    // Klient Open Food Facts - tylko do uzupełniania zdjęcia i gramatury
    private final RestClient offClient = createOffClient();

    private static RestClient createOffClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder()
                .baseUrl("https://world.openfoodfacts.org")
                .requestFactory(factory)
                .defaultHeader("User-Agent", "FoodScanner/1.0 (projekt studencki PG)")
                .build();
    }

    @GetMapping("/api/products")
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    @GetMapping("/api/products/{barcode}")
    public ResponseEntity<Object> getProduct(@PathVariable String barcode) {
        Optional<Product> found = repository.findById(barcode);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(error("Nie znaleziono produktu"));
        }
        Product product = found.get();

        // brak informacji o zdjęciu (null) -> jednorazowo dopytujemy Open Food Facts
        if (product.getImageUrl() == null) {
            completeFromOpenFoodFacts(product);
        }
        return ResponseEntity.ok(withAbsoluteImage(product));
    }

    // Uzupełnia zdjęcie i gramaturę. Gdy zdjęcia nie ma, zapisujemy "" (żeby nie pytać ponownie).
    // Gdy nie ma sieci, nic nie zapisujemy i spróbujemy przy następnym zapytaniu.
    private void completeFromOpenFoodFacts(Product product) {
        String image = "";
        try {
            Map<?, ?> body = offClient.get()
                    .uri("/api/v2/product/{code}.json?fields={f}", product.getBarcode(),
                            "product_quantity,quantity,image_front_small_url,image_front_url,image_small_url")
                    .retrieve()
                    .body(Map.class);

            if (body != null && body.get("product") instanceof Map<?, ?> p) {
                image = firstText(p, "image_front_small_url", "image_front_url", "image_small_url");

                if (product.getWeight() == null) {
                    Double weight = toDouble(p.get("product_quantity"));
                    if (weight == null) {
                        weight = parseQuantity(text(p.get("quantity")));
                    }
                    if (weight != null && weight > 0) {
                        product.setWeight(weight);
                    }
                }
            }
        } catch (Exception e) {
            return;
        }
        product.setImageUrl(image);
        repository.save(product);
    }

    private String firstText(Map<?, ?> map, String... keys) {
        for (String key : keys) {
            String value = text(map.get(key));
            if (!value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private String text(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private Double toDouble(Object o) {
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        try {
            String s = text(o);
            return s.isEmpty() ? null : Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // "400 g", "1,5 l" -> gramy (ml traktujemy jak g)
    private Double parseQuantity(String quantity) {
        Matcher m = QUANTITY.matcher(quantity);
        if (!m.find()) {
            return null;
        }
        double value = Double.parseDouble(m.group(1).replace(',', '.'));
        String unit = m.group(2).toLowerCase();
        return (unit.equals("kg") || unit.equals("l")) ? value * 1000 : value;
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

    // Zdjęcie produktu zrobione w aplikacji (multipart, pole "file").
    // Plik trafia do data/images/{barcode}.jpg, a w bazie zapisujemy względny adres.
    @PostMapping(value = "/api/products/{barcode}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> uploadImage(@PathVariable String barcode,
                                              @RequestParam("file") MultipartFile file) {
        if (!barcode.matches("\\d{8}|\\d{13}")) {
            return ResponseEntity.status(400).body(error("Kod kreskowy musi mieć 8 lub 13 cyfr"));
        }
        Optional<Product> found = repository.findById(barcode);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(error("Nie znaleziono produktu"));
        }
        if (file.isEmpty()) {
            return ResponseEntity.status(400).body(error("Brak pliku ze zdjęciem"));
        }
        try {
            byte[] bytes = file.getBytes();
            if (ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
                return ResponseEntity.status(400).body(error("Plik nie jest obrazem JPEG/PNG"));
            }
            Files.createDirectories(ImageConfig.IMAGE_DIR);
            Files.write(ImageConfig.IMAGE_DIR.resolve(barcode + ".jpg"), bytes);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(error("Nie udało się zapisać zdjęcia"));
        }
        Product product = found.get();
        // ?v=... zmusza aplikację do pobrania nowej wersji zdjęcia po ponownym wysłaniu
        product.setImageUrl("/images/" + barcode + ".jpg?v=" + System.currentTimeMillis());
        repository.save(product);
        return ResponseEntity.ok(withAbsoluteImage(product));
    }

    // Względny adres zdjęcia (/images/...) zamieniamy na pełny, ale tylko w odpowiedzi
    // (robimy kopię, więc nic nie trafia do bazy). Dzięki temu działa i na emulatorze, i na telefonie.
    private Product withAbsoluteImage(Product p) {
        String url = p.getImageUrl();
        if (url == null || !url.startsWith("/")) {
            return p;
        }
        Product copy = new Product(p.getBarcode(), p.getName(), p.getBrand(), p.getKcal(),
                p.getProtein(), p.getFat(), p.getCarbohydrates(), p.getSugars(), p.getSalt());
        copy.setWeight(p.getWeight());
        copy.setImageUrl(ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString() + url);
        return copy;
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
        if (p.getWeight() != null && p.getWeight() <= 0) {
            return "Gramatura musi być większa od zera";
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