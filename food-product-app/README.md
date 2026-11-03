# Food Product Information Application With Barcode Scanner

Aplikacja mobilna – informacje o produktach spożywczych na podstawie kodu kreskowego.

## Informacje formalne

- **Autorzy:** Jan Banaszyński, Mateusz Grzelak
- **Przedmiot:** Przetwarzanie rozproszone w zastosowaniach medycznych, 4 rok
- **Prowadząca:** mgr. inż. Antoni Górecki
- **Uczelnia:** Politechnika Gdańska, Wydział ETI, Katedra Inżynierii Biomedycznej (KIB)

<p align="center">
  <img src="pg_logo_kolor_podstawowa_2.jpg" alt="Logo Politechniki Gdańskiej" height="80">
  <img src="Logo_KIB.png" alt="Logo KIB" height="80">
</p>

## 1. Temat

Aplikacja mobilna na system Android, która po zeskanowaniu kodu kreskowego produktu spożywczego sprawdza, czy produkt jest w bazie danych na serwerze:

- **produkt jest w bazie** → aplikacja pokazuje informacje o nim (np. kaloryczność na 100 g, białko, tłuszcze, węglowodany),
- **produktu nie ma w bazie** → użytkownik może sam dodać produkt i jego wartości odżywcze.

Aplikacja wymienia dane z serwerem w formacie **JSON** z użyciem **REST API**. Serwer obsługuje wielu klientów jednocześnie.

---

## 2. Cel i założenia projektu

### Cel

Celem projektu jest przygotowanie aplikacji mobilnej, która pokazuje informacje o produktach spożywczych na podstawie kodu kreskowego, oraz serwera, który przechowuje te dane i udostępnia je wielu użytkownikom.

### Założenia projektowe

| Element | Założenie |
|---|---|
| Klient | Java, Android Studio |
| Serwer | Java (Spring Boot) |
| Baza danych | relacyjna baza danych (np. H2 na etapie testów, PostgreSQL / MySQL docelowo) |
| Komunikacja | REST, format JSON, protokół HTTP |
| Liczba endpointów | minimum 3 |
| Wielu klientów | serwer obsługuje równoległe zapytania od wielu aplikacji |

### Proste biblioteki, z których korzystamy

**Aplikacja (Android):**
- `zxing-android-embedded` – skanowanie kodu kreskowego aparatem,
- `Retrofit` + `Gson` – wysyłanie zapytań HTTP i zamiana JSON na obiekty Java.

**Serwer:**
- `Spring Boot Web` – endpointy REST,
- `Spring Data JPA` – zapis i odczyt z bazy danych,
- `H2` / `PostgreSQL` – baza danych.

### Architektura (schemat)

```
[Telefon 1] ─┐
[Telefon 2] ─┼──  HTTP + JSON (REST)  ──>  [Serwer Spring Boot]  ──>  [Baza danych]
[Telefon N] ─┘
```

### Planowane endpointy REST

| Metoda | Adres | Opis |
|---|---|---|
| `GET` | `/api/products/{barcode}` | Pobranie produktu po kodzie kreskowym (`200 OK` lub `404 Not Found`) |
| `POST` | `/api/products` | Dodanie nowego produktu |
| `GET` | `/api/products` | Lista wszystkich produktów |
| `PUT` | `/api/products/{barcode}` | Aktualizacja danych produktu (opcjonalnie) |

Przykładowy JSON produktu:

```json
{
  "barcode": "5900259000002",
  "name": "Jogurt naturalny",
  "brand": "Przykładowa marka",
  "kcal": 61,
  "protein": 4.3,
  "fat": 3.0,
  "carbohydrates": 4.6,
  "sugars": 4.6,
  "salt": 0.1
}
```

Wszystkie wartości odżywcze podawane są na **100 g** produktu.

---

## 3. Analiza stanu wiedzy

### 3.1 Aplikacje ze skanerem kodów kreskowych

**[1] Dunford E., Trevena H., Goodsell C. i in. (2014)** – *FoodSwitch: A Mobile Phone App to Enable Consumers to Make Healthier Food Choices and Crowdsourcing of National Food Composition Data*, JMIR mHealth and uHealth, 2(3):e37. DOI: [10.2196/mhealth.3230](https://doi.org/10.2196/mhealth.3230)

Opis aplikacji FoodSwitch, która działa na bazie około 17 000 australijskich produktów. Autorzy wybrali skanowanie kodu kreskowego jako najlepszy sposób połączenia telefonu z bazą. Gdy kodu nie ma w bazie, użytkownik robi zdjęcie opakowania i etykiety – w ten sposób zebrano dane o ponad 30 000 kolejnych produktów.
**Wniosek dla nas:** to dokładnie nasz schemat działania – „skanuj → znajdź w bazie → jeśli brak, dodaj produkt”.

**[2] Dunford E.K., Neal B. (2017)** – *FoodSwitch and use of crowdsourcing to inform nutrient databases*, Journal of Food Composition and Analysis, 64:13–17. DOI: [10.1016/j.jfca.2017.07.022](https://doi.org/10.1016/j.jfca.2017.07.022)

Praca o wykorzystaniu danych od użytkowników (crowdsourcing) do budowy i aktualizacji baz danych żywieniowych.
**Wniosek dla nas:** uzasadnia funkcję dodawania nieznanego produktu przez użytkownika.

**[3] Wellard-Cole L., Potter M., Jung J. i in. (2018)** – *A Tool to Measure Young Adults' Food Intake: Design and Development of an Australian Database of Foods for the Eat and Track Smartphone App*, JMIR mHealth and uHealth, 6(11):e12136. DOI: [10.2196/12136](https://doi.org/10.2196/12136)

Autorzy przerobili narodową bazę składu żywności na bazę dla aplikacji (6 274 pozycje) i przeprowadzili 3 rundy testów użyteczności (średni wynik SUS = 69). Opisują też, że skanowanie kodu dobrze działa dla produktów paczkowanych, ale nie dla żywności nieprzetworzonej czy jedzenia poza domem.
**Wniosek dla nas:** wzór projektowania bazy produktów i testów użyteczności.

**[4] Evenepoel C., Clevers E., Deroover L. i in. (2020)** – *Accuracy of Nutrient Calculations Using the Consumer-Focused Online App MyFitnessPal: Validation Study*, Journal of Medical Internet Research, 22(10):e18237. DOI: [10.2196/18237](https://doi.org/10.2196/18237)

Porównanie danych z MyFitnessPal (także tych ze skanowania kodów) z belgijską bazą Nubel u 50 uczestników. Zgodność była dobra dla energii, makroskładników, cukrów i błonnika, a słaba dla cholesterolu i sodu.
**Wniosek dla nas:** kalorie i makroskładniki z bazy aplikacji mogą być wiarygodne, ale dane wymagają kontroli (walidacja wprowadzanych wartości).

**[5] Hanras E., Chevrier B., Dorard G. (2024)** – *Who uses food barcode scanner apps and why?*, Journal of Human Nutrition and Dietetics. DOI: [10.1111/jhn.13240](https://doi.org/10.1111/jhn.13240)

Ankieta wśród 1 626 kobiet – 25,7% z nich używało aplikacji ze skanerem kodów. Autorzy opracowali kwestionariusz FBSAQ (14 pytań). Ograniczenie: badano tylko kobiety.
**Wniosek dla nas:** pomaga określić grupę docelową i potrzebne funkcje.

**[6] Fernandez-Lazaro C.I., Santamaría G., Fernandez Milano A. i in. (2024)** – *Nutrition-Related Mobile Apps in the Spanish App Stores: Quality and Content Analysis*, JMIR mHealth and uHealth, 12:e52424. DOI: [10.2196/52424](https://doi.org/10.2196/52424)

Analiza 42 aplikacji żywieniowych (średnia ocena uMARS 3,78/5). Skanowanie kodów oferowało 17 z 42 aplikacji (41%). Różne bazy danych mogą dawać różne wyniki obliczeń.

**[7] Zamora Zamorano G., Déniz-García A., Torres-Castaño A. i in. (2026)** – *The Landscape of Mobile Apps for Healthy Eating: Case Study for a Systematic Review and Quality Assessment*, JMIR mHealth and uHealth, 14:e68737. DOI: [10.2196/68737](https://doi.org/10.2196/68737)

Najnowszy przegląd aplikacji zdrowego żywienia (m.in. Yazio, MyNetDiary, FatSecret ze skanerami kodów) – ocena jakości informacji, użyteczności i funkcji wspierających zmianę nawyków.

### 3.2 Bazy danych produktów i jakość danych

**[8] Harrington R.A., Adhikari V., Rayner M., Scarborough P. (2019)** – *Nutrient composition databases in the age of big data: foodDB*, BMJ Open, 9(6):e026652. DOI: [10.1136/bmjopen-2018-026652](https://doi.org/10.1136/bmjopen-2018-026652)

Opis bazy, która co tydzień automatycznie pobiera dane o produktach ze stron supermarketów. Wspomina crowdsourcing (FoodSwitch, Open Food Facts) jako uzupełnienie tradycyjnych tabel składu żywności.

**[9] Romero Ferreiro C., Lora Pablos D., Gómez de la Cámara A. (2021)** – *Two Dimensions of Nutritional Value: Nutri-Score and NOVA*, Nutrients, 13(8):2783. DOI: [10.3390/nu13082783](https://doi.org/10.3390/nu13082783)

Analiza 9 931 produktów z bazy Open Food Facts – przykład naukowego wykorzystania bazy tworzonej przez użytkowników.

**[10] Holliday N., Leibinger A., Huizinga O. i in. (2023)** – *Use of the WHO Nutrient Profile Model for Food Marketing Regulation in Germany*, Obesity Facts. DOI: [10.1159/000534542](https://doi.org/10.1159/000534542)

Kontrola 660 produktów z Open Food Facts wykazała, że dane są „względnie wiarygodne”, ale część różni się od danych producenta (mogą być nieaktualne).
**Wniosek dla nas:** warto umożliwić poprawianie (aktualizację) danych produktu.

**[11] Jun D., Knowles K., Fazzino T.L. (2025)** – *Examination of hyper-palatable foods and their nutrient characteristics using globally crowdsourced data*, PLOS ONE, 20(6):e0325479. DOI: [10.1371/journal.pone.0325479](https://doi.org/10.1371/journal.pone.0325479)

Analiza 314 229 produktów z 17 krajów. Opisuje proste zasady kontroli jakości danych: usuwanie duplikatów po identyfikatorze produktu i odrzucanie rekordów z brakującymi wartościami.
**Wniosek dla nas:** kod kreskowy jako unikalny klucz w bazie i obowiązkowe pola przy dodawaniu produktu.

### 3.3 Podsumowanie analizy

- Skanowanie kodu kreskowego to sprawdzony i wygodny sposób wyszukiwania produktu w bazie [1], [6].
- Dodawanie brakujących produktów przez użytkowników pozwala szybko rozbudować bazę [1], [2], [8].
- Dane od użytkowników mogą zawierać błędy, dlatego potrzebna jest walidacja i możliwość poprawiania rekordów [4], [10], [11].
- Kod kreskowy powinien być unikalnym kluczem produktu, żeby nie było duplikatów [11].

---

## 4. Wymagania

Priorytety wymagań:

| Priorytet | Znaczenie |
|---|---|
| **Must** | musi być – bez tego projekt nie spełnia założeń |
| **Should** | powinno być – ważne, ale projekt zadziała bez tego |
| **Could** | może być – dodatek, jeśli starczy czasu |

### 4.1 Wymagania funkcjonalne

| Nr | Wymaganie | Priorytet |
|---|---|---|
| 1 | Użytkownik może zeskanować kod kreskowy produktu aparatem telefonu. | Must |
| 2 | Aplikacja wysyła zapytanie do serwera i sprawdza, czy produkt jest w bazie. | Must |
| 3 | Jeśli produkt istnieje, aplikacja pokazuje: nazwę, markę, kalorie, białko, tłuszcze, węglowodany, cukry i sól (na 100 g). | Must |
| 4 | Jeśli produktu nie ma, aplikacja wyświetla komunikat i proponuje dodanie produktu. | Must |
| 5 | Użytkownik może wypełnić formularz z danymi nowego produktu i wysłać go na serwer. | Must |
| 6 | Serwer zapisuje nowy produkt w bazie danych. | Must |
| 7 | Użytkownik może wpisać kod kreskowy ręcznie (gdy skanowanie nie działa). | Should |
| 8 | Serwer nie pozwala dodać drugiego produktu z tym samym kodem kreskowym. | Should |
| 9 | Serwer udostępnia listę wszystkich produktów. | Should |
| 10 | Użytkownik może poprawić dane istniejącego produktu. | Could |

### 4.2 Wymagania pozafunkcjonalne

| Nr | Wymaganie | Priorytet |
|---|---|---|
| 1 | Aplikacja kliencka napisana w Javie w Android Studio (Android 8.0 / API 26 lub nowszy). | Must |
| 2 | Serwer napisany w Javie (Spring Boot). | Must |
| 3 | Komunikacja przez REST API, dane w formacie JSON. | Must |
| 4 | Serwer ma co najmniej 3 endpointy REST. | Must |
| 5 | Serwer obsługuje wielu klientów jednocześnie. | Must |
| 6 | Dane są przechowywane w bazie danych (nie znikają po restarcie serwera – w wersji docelowej). | Must |
| 7 | Walidacja danych: kod kreskowy tylko z cyfr (8 lub 13 znaków – EAN-8 / EAN-13), wartości odżywcze nie mogą być ujemne, nazwa jest wymagana. | Should |
| 8 | Odpowiedź serwera na zapytanie w sieci lokalnej w czasie poniżej 1 s. | Should |
| 9 | Prosty i czytelny interfejs, aplikacja w języku polskim. | Should |
| 10 | Aplikacja pokazuje czytelny komunikat, gdy nie ma połączenia z serwerem. | Should |
| 11 | Serwer zwraca poprawne kody HTTP (`200`, `201`, `400`, `404`, `409`). | Should |
| 12 | Kod przechowywany w repozytorium Git (GitHub), z instrukcją uruchomienia w README. | Could |

---

## 5. Harmonogram i podział prac

### Harmonogram

| Etap | Termin | Zadania |
|---|---|---|
| 1. Analiza i dokumentacja | 12.10 – 20.10.2026 | Temat, cel, przegląd literatury, wymagania, harmonogram (ten dokument) |
| 2. Projekt systemu | 21.10 – 27.10.2026 | Schemat bazy danych, lista endpointów, format JSON, makiety ekranów |
| 3. Serwer – podstawy | 28.10 – 08.11.2026 | Projekt Spring Boot, encja `Product`, połączenie z bazą, endpointy GET i POST |
| 4. Aplikacja – podstawy | 28.10 – 12.11.2026 | Ekrany aplikacji, skanowanie kodu (ZXing), połączenie z serwerem (Retrofit) |
| 5. Integracja | 13.11 – 19.11.2026 | Pełny scenariusz: skan → wynik / dodanie produktu, obsługa błędów |
| 6. Testy | 20.11 – 25.11.2026 | Testy endpointów (Postman), test wielu klientów, testy na telefonie |
| 7. Poprawki i przygotowanie prezentacji | 26.11 – 30.11.2026 | Poprawki, dokumentacja końcowa, slajdy, próba prezentacji |
| **Prezentacja końcowa** | **01.12.2026 (wtorek)** | Pokaz działającej aplikacji i serwera |

### Podział prac

| Zadanie | Jan Banaszyński | Mateusz Grzelak |
|---|:---:|:---:|
| Dokumentacja i przegląd literatury | ✔ | ✔ |
| Projekt bazy danych i API | ✔ | ✔ |
| Serwer REST (Spring Boot, baza danych) | ✔ | |
| Aplikacja Android – interfejs | | ✔ |
| Aplikacja Android – skaner i komunikacja z serwerem | | ✔ |
| Walidacja danych po stronie serwera | ✔ | |
| Integracja klient–serwer | ✔ | ✔ |
| Testy | ✔ | ✔ |
| Prezentacja końcowa | ✔ | ✔ |

---

## 6. Struktura repozytorium i uruchomienie

```
food-product-app/
├── server/    serwer REST – Java 21, Spring Boot 4.1.2, H2 / PostgreSQL
├── android/   aplikacja mobilna – Java, Android 8.0+, ZXing, Retrofit, Gson
└── docs/      projekt systemu, makiety ekranów, kolekcja Postman
```

Szczegóły projektu (baza danych, API, JSON, makiety): [docs/PROJEKT_SYSTEMU.md](docs/PROJEKT_SYSTEMU.md)

### Klasy w kodzie

| Serwer (`server/src/main/java/pl/pg/foodserver`) | Co robi |
|---|---|
| `FoodserverApplication` | uruchamia serwer |
| `Product` | produkt = jeden wiersz w tabeli `products` |
| `ProductRepository` | zapis i odczyt z bazy (Spring Data JPA) |
| `ProductController` | 4 endpointy REST + sprawdzanie danych |
| `DataSeeder` | dodaje produkty startowe do pustej bazy |

| Aplikacja (`android/app/src/main/java/pl/pg/foodscanner`) | Co robi |
|---|---|
| `MainActivity` | ekran główny: skanowanie, ręczny kod, adres serwera |
| `ProductActivity` | wartości odżywcze produktu na 100 g |
| `AddProductActivity` | formularz dodawania i poprawiania produktu |
| `Product` | te same pola co na serwerze |
| `ApiService`, `ApiClient` | zapytania do serwera (Retrofit) |

### Serwer

Wymagania: JDK 21 ([Eclipse Temurin](https://adoptium.net)).

```bash
cd server
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Albo w IntelliJ IDEA: otwórz folder `server/` i uruchom klasę `FoodserverApplication`.

- API: http://localhost:8080/api/products
- Podgląd bazy: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/fooddb`, użytkownik `sa`, bez hasła)
- Przy pierwszym uruchomieniu serwer dodaje 10 produktów startowych (dane: [Open Food Facts](https://pl.openfoodfacts.org), licencja ODbL).
- Wyczyszczenie bazy: zatrzymaj serwer i usuń folder `server/data/`.

### Aplikacja Android

1. Android Studio → **Open** → folder `android/`, poczekaj na synchronizację Gradle.
2. Uruchom na emulatorze lub telefonie (zielony trójkąt).
3. Adres serwera ustawiasz na ekranie głównym aplikacji:
   - emulator: `http://10.0.2.2:8080/` (domyślnie),
   - telefon: `http://<IP komputera>:8080/` – telefon i komputer w tej samej sieci Wi-Fi (IP komputera: `ipconfig` w Windows). Jeśli nie działa, zezwól Javie na połączenia w Zaporze Windows.

### Testy API

Zaimportuj `docs/postman_collection.json` do Postmana (zmienna `baseUrl` = `http://localhost:8080`).

---

## Literatura

1. Dunford E., Trevena H., Goodsell C. i in. (2014). JMIR mHealth and uHealth, 2(3):e37. [https://doi.org/10.2196/mhealth.3230](https://doi.org/10.2196/mhealth.3230)
2. Dunford E.K., Neal B. (2017). Journal of Food Composition and Analysis, 64:13–17. [https://doi.org/10.1016/j.jfca.2017.07.022](https://doi.org/10.1016/j.jfca.2017.07.022)
3. Wellard-Cole L., Potter M., Jung J. i in. (2018). JMIR mHealth and uHealth, 6(11):e12136. [https://doi.org/10.2196/12136](https://doi.org/10.2196/12136)
4. Evenepoel C., Clevers E., Deroover L. i in. (2020). Journal of Medical Internet Research, 22(10):e18237. [https://doi.org/10.2196/18237](https://doi.org/10.2196/18237)
5. Hanras E., Chevrier B., Dorard G. (2024). Journal of Human Nutrition and Dietetics. [https://doi.org/10.1111/jhn.13240](https://doi.org/10.1111/jhn.13240)
6. Fernandez-Lazaro C.I., Santamaría G., Fernandez Milano A. i in. (2024). JMIR mHealth and uHealth, 12:e52424. [https://doi.org/10.2196/52424](https://doi.org/10.2196/52424)
7. Zamora Zamorano G., Déniz-García A., Torres-Castaño A. i in. (2026). JMIR mHealth and uHealth, 14:e68737. [https://doi.org/10.2196/68737](https://doi.org/10.2196/68737)
8. Harrington R.A., Adhikari V., Rayner M., Scarborough P. (2019). BMJ Open, 9(6):e026652. [https://doi.org/10.1136/bmjopen-2018-026652](https://doi.org/10.1136/bmjopen-2018-026652)
9. Romero Ferreiro C., Lora Pablos D., Gómez de la Cámara A. (2021). Nutrients, 13(8):2783. [https://doi.org/10.3390/nu13082783](https://doi.org/10.3390/nu13082783)
10. Holliday N., Leibinger A., Huizinga O. i in. (2023). Obesity Facts. [https://doi.org/10.1159/000534542](https://doi.org/10.1159/000534542)
11. Jun D., Knowles K., Fazzino T.L. (2025). PLOS ONE, 20(6):e0325479. [https://doi.org/10.1371/journal.pone.0325479](https://doi.org/10.1371/journal.pone.0325479)
