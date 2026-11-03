# Etap 2 – Projekt systemu

Projekt bazy danych, API REST, formatu JSON i ekranów aplikacji FoodScanner.

---

## 1. Architektura

```
┌──────────────┐
│  Telefon 1   │──┐
├──────────────┤  │   HTTP + JSON (REST)    ┌─────────────────────┐   JPA    ┌──────────────┐
│  Telefon 2   │──┼────────────────────────>│ Serwer Spring Boot  │────────> │ Baza danych  │
├──────────────┤  │ <────────────────────── │ (Tomcat, port 8080) │ <────────│ H2 / Postgres│
│  Telefon N   │──┘                         └─────────────────────┘          └──────────────┘
└──────────────┘
 Android (Java)
 ZXing + Retrofit + Gson
```

| Warstwa | Technologia | Pliki |
|---|---|---|
| Aplikacja mobilna | Java, Android (min. 8.0 / API 26) | `android/` |
| Skanowanie kodu | `zxing-android-embedded` 4.3.0 | `MainActivity.java` |
| Komunikacja HTTP / JSON | `Retrofit` 3.0.0 + `Gson` | `ApiService.java`, `ApiClient.java` |
| Serwer REST | Java 21, Spring Boot 4.1.2 (Spring Web MVC) | `ProductController.java` |
| Dostęp do bazy | Spring Data JPA (Hibernate) | `ProductRepository.java` |
| Baza danych | H2 (plik `server/data/fooddb`), opcjonalnie PostgreSQL 18 | `application.properties` |

**Obsługa wielu klientów:** wbudowany serwer Tomcat obsługuje każde zapytanie w osobnym wątku (domyślnie do 200 naraz). Dodawanie produktu (`POST`) jest oznaczone `synchronized`, więc gdy dwa telefony w tej samej chwili dodają ten sam kod, zapisze się tylko jeden produkt, a drugi dostanie `409`.

---

## 2. Baza danych

Jedna tabela `products`. Tworzy ją automatycznie Hibernate na podstawie klasy `Product.java` (`spring.jpa.hibernate.ddl-auto=update`).

| Kolumna | Typ | Wymagane | Sprawdzane w `validate()` |
|---|---|---|---|
| `barcode` | VARCHAR | tak | **klucz główny**, 8 lub 13 cyfr (EAN-8 / EAN-13) |
| `name` | VARCHAR | tak | niepusta |
| `brand` | VARCHAR | nie | – |
| `kcal` | DOUBLE | tak | ≥ 0 |
| `protein` | DOUBLE | tak | ≥ 0 |
| `fat` | DOUBLE | tak | ≥ 0 |
| `carbohydrates` | DOUBLE | tak | ≥ 0 |
| `sugars` | DOUBLE | nie | ≥ 0 |
| `salt` | DOUBLE | nie | ≥ 0 |

Wszystkie wartości odżywcze są podane na 100 g produktu.

**Dane startowe:** przy pierwszym uruchomieniu serwer (`DataSeeder.java`) dodaje 10 prawdziwych produktów (m.in. Coca-Cola, Nutella, Snickers, Pringles, makaron Barilla). Dane pochodzą z bazy [Open Food Facts](https://pl.openfoodfacts.org) (licencja ODbL).

---

## 3. API REST

Adres bazowy: `http://<adres-serwera>:8080`

| Metoda | Adres | Opis | Odpowiedzi |
|---|---|---|---|
| `GET` | `/api/products` | lista wszystkich produktów | `200` |
| `GET` | `/api/products/{barcode}` | jeden produkt | `200`, `404` |
| `POST` | `/api/products` | dodanie produktu | `201`, `400`, `409` |
| `PUT` | `/api/products/{barcode}` | poprawienie produktu | `200`, `400`, `404` |

### Format JSON produktu

```json
{
  "barcode": "8000500179864",
  "name": "Nutella",
  "brand": "Ferrero",
  "kcal": 539.0,
  "protein": 6.3,
  "fat": 30.9,
  "carbohydrates": 57.2,
  "sugars": 56.3,
  "salt": 0.11
}
```

### Format JSON błędu

```json
{ "error": "Nie znaleziono produktu" }
```

Przy błędnych danych (`400`) w polu `error` jest opis, co jest źle, np.:

```json
{ "error": "Wartości odżywcze nie mogą być ujemne" }
```

### Przykłady

| Zapytanie | Odpowiedź |
|---|---|
| `GET /api/products/8000500179864` | `200` + JSON produktu |
| `GET /api/products/1234567890123` | `404` + `{"error":"Nie znaleziono produktu"}` |
| `POST /api/products` z nowym kodem | `201` + zapisany produkt |
| `POST /api/products` z istniejącym kodem | `409` + `{"error":"Produkt o tym kodzie już istnieje"}` |
| `POST /api/products` z `"kcal": -5` | `400` + `{"error":"Wartości odżywcze nie mogą być ujemne"}` |
| `PUT /api/products/{barcode}` | `200` + poprawiony produkt (kod bierzemy z adresu) |

---

## 4. Działanie aplikacji

```
           ┌──────────────────┐
           │  Ekran główny    │
           └────────┬─────────┘
       skan ZXing   │   lub kod wpisany ręcznie
                    ▼
     GET /api/products/{barcode}
          │                  │
       200 OK           404 Not Found
          ▼                  ▼
 ┌──────────────────┐  ┌──────────────────────┐
 │ Szczegóły        │  │ "Nie znaleziono –    │
 │ produktu         │  │  dodać produkt?"     │
 └────────┬─────────┘  └──────────┬───────────┘
          │ "Popraw dane"         │ "Dodaj produkt"
          ▼                       ▼
 ┌─────────────────────────────────────────────┐
 │ Formularz produktu                          │
 │  PUT (poprawianie)  /  POST (dodawanie)     │
 │  201/200 → szczegóły   400/409 → błędy      │
 └─────────────────────────────────────────────┘

 Brak połączenia z serwerem → komunikat "Brak połączenia z serwerem"
```

---

## 5. Makiety ekranów

![Makiety – ekran główny, skaner, produkt, brak produktu](makiety_1.png)

![Makiety – formularz dodawania i walidacja](makiety_2.png)

| Nr | Ekran | Plik w aplikacji |
|---|---|---|
| 1 | Ekran główny – skanowanie, ręczne wpisanie kodu, adres serwera | `activity_main.xml`, `MainActivity.java` |
| 2 | Skaner kodu (gotowy ekran z biblioteki ZXing) | – |
| 3a | Szczegóły produktu (odpowiedź `200`) | `activity_product.xml`, `ProductActivity.java` |
| 3b | Okno „Nie znaleziono produktu” (odpowiedź `404`) | `MainActivity.java` |
| 4 | Formularz dodawania / poprawiania produktu | `activity_add_product.xml`, `AddProductActivity.java` |
| 5 | Walidacja formularza (w aplikacji i na serwerze) | `AddProductActivity.java` |
