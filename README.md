# Food Product Information Application With Barcode Scanner

Aplikacja mobilna, która pokazuje informacje o produktach spożywczych na podstawie kodu kreskowego.

<p align="center">
  <img src="pg_logo_kolor_podstawowa_2.jpg" alt="Logo Politechniki Gdańskiej" height="80">
  <img src="Logo_KIB.png" alt="Logo KIB" height="80">
</p>

## Informacje formalne

| Pole | Wartość |
|---|---|
| Autorzy | Jan Banaszyński, Mateusz Grzelak |
| Przedmiot | Przetwarzanie rozproszone w zastosowaniach medycznych, 4 rok |
| Prowadzący | mgr. inż. Antoni Górecki |
| Uczelnia | Politechnika Gdańska, Wydział ETI, Katedra Inżynierii Biomedycznej (KIB) |

## Spis treści

1. [Opis projektu](#1-opis-projektu)
2. [Założenia i architektura](#2-założenia-i-architektura)
3. [Dokumentacja API](#3-dokumentacja-api)
4. [Analiza stanu wiedzy](#4-analiza-stanu-wiedzy)
5. [Wymagania](#5-wymagania)
6. [Harmonogram i podział prac](#6-harmonogram-i-podział-prac)
7. [Instrukcja uruchomienia](#7-instrukcja-uruchomienia)
8. [Dane startowe](#8-dane-startowe)
9. [Testy](#9-testy)
10. [Funkcje aplikacji](#10-funkcje-aplikacji)
11. [Ograniczenia i dalszy rozwój](#11-ograniczenia-i-dalszy-rozwój)
12. [Literatura](#literatura)

---

## 1. Opis projektu

Aplikacja działa na Androidzie. Użytkownik skanuje kod kreskowy produktu, a aplikacja pyta serwer, czy ten produkt jest w bazie.

- **Produkt jest w bazie.** Aplikacja pokazuje nazwę, markę i wartości odżywcze na 100 g (kalorie, białko, tłuszcze, węglowodany, cukry, sól). Pokazuje też gramaturę opakowania i zdjęcie, jeśli są dostępne.
- **Produktu nie ma w bazie.** Użytkownik może sam dodać produkt, jego wartości odżywcze i zdjęcie zrobione aparatem telefonu.

Użytkownik może też dodawać produkty do **koszyka**, wybierać ich gramaturę i zobaczyć sumę wartości odżywczych.

Aplikacja i serwer wymieniają dane w formacie **JSON** przez **REST API**. Serwer obsługuje wielu klientów jednocześnie.

---

## 2. Założenia i architektura

### 2.1 Założenia projektu

| Element | Założenie |
|---|---|
| Klient | Java, Android Studio |
| Serwer | Java (Spring Boot) |
| Baza danych | H2 zapisywana w pliku (na etapie projektu), PostgreSQL / MySQL (docelowo) |
| Źródło danych | Open Food Facts (plik CSV z produktami sprzedawanymi w Polsce) |
| Zdjęcia produktów | z Open Food Facts albo zrobione aparatem w aplikacji (zapisywane na serwerze) |
| Komunikacja | REST, JSON, HTTP |
| Liczba endpointów | minimum 3  |
| Wielu klientów | serwer obsługuje równoległe zapytania |

### 2.2 Biblioteki

**Aplikacja (Android):**
- `zxing-android-embedded` – skanowanie kodu kreskowego aparatem,
- `Retrofit` + `Gson` – wysyłanie zapytań HTTP i zamiana JSON na obiekty Java (także wysyłanie zdjęć),
- `Glide` – wczytywanie zdjęć produktów z internetu i z naszego serwera.

**Serwer:**
- `Spring Boot Web` – endpointy REST (oraz `RestClient` do uzupełniania danych z Open Food Facts),
- `Spring Data JPA` – zapis i odczyt z bazy danych,
- `H2` / `PostgreSQL` – baza danych.

### 2.3 Schemat architektury

```
[Telefon 1] ─┐
[Telefon 2] ─┼──  HTTP + JSON (REST)  ──>  [Serwer Spring Boot]  ──>  [Baza danych H2]
[Telefon N] ─┘                                    │      │                    ▲
                                                  │      │                    │ import przy pustej bazie
                                                  │      ▼                    │
                                                  │  [server/data/images]  [openfoodfacts_sample.csv]
                                                  │   (zdjęcia z aparatu)
                                                  │ (jednorazowo, brak zdjęcia/gramatury)
                                                  ▼
                                         [API Open Food Facts]
```

### 2.4 Skąd pochodzą zdjęcia

- **Zdjęcie zrobione w aplikacji.** Telefon zmniejsza je do 800 px i wysyła na serwer. Serwer zapisuje plik w `server/data/images/`, a w bazie zapisuje adres do pliku.
- **Zdjęcie z Open Food Facts.** Gdy produkt nie ma zdjęcia, serwer przy pierwszym wyszukaniu pyta Open Food Facts o ten sam kod kreskowy. W bazie zapisuje link do ich zdjęcia (sam plik zostaje na ich serwerze).

Zdjęcie zrobione w aplikacji ma pierwszeństwo. Jeśli produkt ma już zdjęcie, serwer nie pyta Open Food Facts.

---

## 3. Dokumentacja API

### 3.1 Endpointy

| Metoda | Adres | Opis | Kody odpowiedzi | Status |
|---|---|---|---|---|
| `GET` | `/api/products/{barcode}` | Pobiera produkt po kodzie kreskowym. Jeśli produkt nie ma zdjęcia, serwer jednorazowo pyta Open Food Facts o zdjęcie i gramaturę, zapisuje wynik w bazie i zwraca go klientowi. | `200`, `404` |
| `POST` | `/api/products` | Dodaje nowy produkt. | `201`, `400`, `409` |
| `GET` | `/api/products` | Zwraca listę wszystkich produktów. | `200` |
| `POST` | `/api/products/{barcode}/image` | Wysyła zdjęcie produktu (multipart, pole `file`). Plik trafia do `server/data/images/`, a w bazie zapisuje się link. | `200`, `400`, `404` | 

Zdjęcia zapisane na serwerze są dostępne pod adresem `/images/{barcode}.jpg`.

### 3.2 Przykładowy produkt (JSON)

```json
{
  "barcode": "0074603003287",
  "name": "Kimchi ramen",
  "brand": "NongshimSamyang",
  "kcal": 433,
  "protein": 10.0,
  "fat": 15.8,
  "carbohydrates": 62.5,
  "sugars": 2.5,
  "salt": 4.5,
  "weight": 120.0,
  "imageUrl": "https://images.openfoodfacts.org/images/products/007/460/300/3287/front_en.67.200.jpg"
}
```

### 3.3 Opis pól

| Pole | Opis |
|---|---|
| `barcode` | Kod kreskowy (8 lub 13 cyfr). Jest kluczem głównym produktu. |
| `name` | Nazwa produktu |
| `brand` | Marka  |
| `kcal`, `protein`, `fat`, `carbohydrates` | Wartości odżywcze na 100 g. |
| `sugars`, `salt` | Cukry i sól na 100 g. |
| `weight` | Gramatura całego opakowania w gramach. |
| `imageUrl` | Link do zdjęcia. |

### 3.4 Przykładowy błąd

```json
{
  "error": "Nie znaleziono produktu"
}
```

---

## 4. Analiza stanu wiedzy

### 4.1 Aplikacje ze skanerem kodów kreskowych

**[1] Dunford E., Trevena H., Goodsell C. i in. (2014)** – *FoodSwitch: A Mobile Phone App to Enable Consumers to Make Healthier Food Choices and Crowdsourcing of National Food Composition Data*, JMIR mHealth and uHealth, 2(3):e37. DOI: [10.2196/mhealth.3230](https://doi.org/10.2196/mhealth.3230)

Aplikacja FoodSwitch działa na bazie około 17 000 australijskich produktów. Autorzy wybrali skanowanie kodu kreskowego jako najlepszy sposób połączenia telefonu z bazą. Gdy kodu nie ma w bazie, użytkownik robi zdjęcie opakowania i etykiety. W ten sposób zebrano dane o ponad 30 000 kolejnych produktów.
**Wniosek dla nas:** to nasz schemat działania: skanuj, znajdź w bazie, a jeśli brak, dodaj produkt (ze zdjęciem).

**[2] Dunford E.K., Neal B. (2017)** – *FoodSwitch and use of crowdsourcing to inform nutrient databases*, Journal of Food Composition and Analysis, 64:13–17. DOI: [10.1016/j.jfca.2017.07.022](https://doi.org/10.1016/j.jfca.2017.07.022)

Praca o tym, jak dane od użytkowników (crowdsourcing) pomagają budować i aktualizować bazy danych żywieniowych.
**Wniosek dla nas:** uzasadnia funkcję dodawania nieznanego produktu przez użytkownika.

**[3] Wellard-Cole L., Potter M., Jung J. i in. (2018)** – *A Tool to Measure Young Adults' Food Intake: Design and Development of an Australian Database of Foods for the Eat and Track Smartphone App*, JMIR mHealth and uHealth, 6(11):e12136. DOI: [10.2196/12136](https://doi.org/10.2196/12136)

Autorzy przerobili narodową bazę składu żywności na bazę dla aplikacji (6 274 pozycje) i przeprowadzili 3 rundy testów użyteczności (średni wynik SUS = 69). Skanowanie kodu dobrze działa dla produktów paczkowanych, ale nie dla żywności nieprzetworzonej czy jedzenia poza domem.
**Wniosek dla nas:** wzór projektowania bazy produktów i testów użyteczności.

**[4] Evenepoel C., Clevers E., Deroover L. i in. (2020)** – *Accuracy of Nutrient Calculations Using the Consumer-Focused Online App MyFitnessPal: Validation Study*, Journal of Medical Internet Research, 22(10):e18237. DOI: [10.2196/18237](https://doi.org/10.2196/18237)

Porównanie danych z MyFitnessPal z belgijską bazą Nubel u 50 uczestników. Zgodność była dobra dla energii, makroskładników, cukrów i błonnika, a słaba dla cholesterolu i sodu.
**Wniosek dla nas:** dane z bazy aplikacji mogą być wiarygodne, ale trzeba je kontrolować (walidacja wprowadzanych wartości).

**[5] Hanras E., Chevrier B., Dorard G. (2024)** – *Who uses food barcode scanner apps and why?*, Journal of Human Nutrition and Dietetics. DOI: [10.1111/jhn.13240](https://doi.org/10.1111/jhn.13240)

Ankieta wśród 1 626 kobiet. Aplikacji ze skanerem kodów używało 25,7% z nich. Ograniczenie badania: uczestniczyły tylko kobiety.
**Wniosek dla nas:** pomaga określić grupę docelową i potrzebne funkcje.

**[6] Fernandez-Lazaro C.I., Santamaría G., Fernandez Milano A. i in. (2024)** – *Nutrition-Related Mobile Apps in the Spanish App Stores: Quality and Content Analysis*, JMIR mHealth and uHealth, 12:e52424. DOI: [10.2196/52424](https://doi.org/10.2196/52424)

Analiza 42 aplikacji żywieniowych (średnia ocena uMARS 3,78/5). Skanowanie kodów oferowało 17 z 42 aplikacji (41%). Różne bazy danych mogą dawać różne wyniki obliczeń.

**[7] Zamora Zamorano G., Déniz-García A., Torres-Castaño A. i in. (2026)** – *The Landscape of Mobile Apps for Healthy Eating: Case Study for a Systematic Review and Quality Assessment*, JMIR mHealth and uHealth, 14:e68737. DOI: [10.2196/68737](https://doi.org/10.2196/68737)

Najnowszy przegląd aplikacji zdrowego żywienia (m.in. Yazio, MyNetDiary, FatSecret). Ocenia jakość informacji, użyteczność i funkcje wspierające zmianę nawyków.

### 4.2 Bazy danych produktów i jakość danych

**[8] Harrington R.A., Adhikari V., Rayner M., Scarborough P. (2019)** – *Nutrient composition databases in the age of big data: foodDB*, BMJ Open, 9(6):e026652. DOI: [10.1136/bmjopen-2018-026652](https://doi.org/10.1136/bmjopen-2018-026652)

Opis bazy, która co tydzień automatycznie pobiera dane o produktach ze stron supermarketów. Wspomina crowdsourcing (FoodSwitch, Open Food Facts) jako uzupełnienie tradycyjnych tabel składu żywności.

**[9] Romero Ferreiro C., Lora Pablos D., Gómez de la Cámara A. (2021)** – *Two Dimensions of Nutritional Value: Nutri-Score and NOVA*, Nutrients, 13(8):2783. DOI: [10.3390/nu13082783](https://doi.org/10.3390/nu13082783)

Analiza 9 931 produktów z bazy Open Food Facts. To przykład naukowego wykorzystania bazy tworzonej przez użytkowników.

**[10] Holliday N., Leibinger A., Huizinga O. i in. (2023)** – *Use of the WHO Nutrient Profile Model for Food Marketing Regulation in Germany*, Obesity Facts. DOI: [10.1159/000534542](https://doi.org/10.1159/000534542)

Kontrola 660 produktów z Open Food Facts wykazała, że dane są „względnie wiarygodne", ale część różni się od danych producenta (mogą być nieaktualne).
**Wniosek dla nas:** warto umożliwić poprawianie (aktualizację) danych produktu.

**[11] Jun D., Knowles K., Fazzino T.L. (2025)** – *Examination of hyper-palatable foods and their nutrient characteristics using globally crowdsourced data*, PLOS ONE, 20(6):e0325479. DOI: [10.1371/journal.pone.0325479](https://doi.org/10.1371/journal.pone.0325479)

Analiza 314 229 produktów z 17 krajów. Opisuje proste zasady kontroli jakości danych: usuwanie duplikatów po identyfikatorze produktu i odrzucanie rekordów z brakującymi wartościami.
**Wniosek dla nas:** kod kreskowy jako unikalny klucz w bazie i obowiązkowe pola przy dodawaniu produktu.

### 4.3 Wnioski z analizy

- Skanowanie kodu kreskowego to sprawdzony i wygodny sposób wyszukiwania produktu w bazie [1], [6].
- Dodawanie brakujących produktów (wraz ze zdjęciem) przez użytkowników pozwala szybko rozbudować bazę [1], [2], [8].
- Dane od użytkowników mogą zawierać błędy, dlatego potrzebna jest walidacja i możliwość poprawiania rekordów [4], [10], [11].
- Kod kreskowy powinien być unikalnym kluczem produktu, żeby nie było duplikatów [11].
- Open Food Facts jest używany w badaniach jako duże, otwarte źródło danych o produktach [8], [9], [10], [11]. Dlatego używamy go jako źródła danych startowych.

---

## 5. Wymagania

| Priorytet | Znaczenie |
|---|---|
| **Must** | musi być – bez tego projekt nie spełnia założeń |
| **Should** | powinno być – ważne, ale projekt zadziała bez tego |
| **Could** | może być – dodatek, jeśli starczy czasu |

### 5.1 Wymagania funkcjonalne

| Nr | Wymaganie | Priorytet | Status |
|---|---|---|---|
| 1 | Użytkownik może zeskanować kod kreskowy produktu aparatem telefonu. | Must | ✔ |
| 2 | Aplikacja wysyła zapytanie do serwera i sprawdza, czy produkt jest w bazie. | Must | ✔ |
| 3 | Jeśli produkt istnieje, aplikacja pokazuje nazwę, markę, kalorie, białko, tłuszcze, węglowodany, cukry i sól (na 100 g). | Must | ✔ |
| 4 | Jeśli produktu nie ma, aplikacja wyświetla komunikat i proponuje dodanie produktu. | Must | ✔ |
| 5 | Użytkownik może wypełnić formularz z danymi nowego produktu i wysłać go na serwer. | Must | ✔ |
| 6 | Serwer zapisuje nowy produkt w bazie danych. | Must | ✔ |
| 7 | Użytkownik może wpisać kod kreskowy ręcznie (gdy skanowanie nie działa). | Should | ✔ |
| 8 | Serwer nie pozwala dodać drugiego produktu z tym samym kodem kreskowym. | Should | ✔ (potwierdzone testem, sekcja 9) |
| 9 | Serwer udostępnia listę wszystkich produktów. | Should | ✔ |
| 10 | Użytkownik może poprawić dane istniejącego produktu. | Could | nie zrealizowano |
| 11 | Aplikacja pokazuje zdjęcie produktu (a gdy go brak, ikonę zastępczą) oraz gramaturę opakowania, jeśli są dostępne. | Should | ✔ |
| 12 | Użytkownik może dodać produkt do koszyka, wybrać gramaturę (domyślnie całe opakowanie, a przy braku danych 100 g), zmieniać ją i usuwać pozycje. | Could | ✔ |
| 13 | Koszyk pokazuje sumę wartości odżywczych (kcal, białko, tłuszcz, węglowodany, cukry, sól) przeliczoną na wybrane gramatury. | Could | ✔ |
| 14 | Baza jest zasilana danymi z Open Food Facts (import z pliku CSV przy pustej bazie). | Should | ✔ |
| 15 | Dla produktu bez zdjęcia serwer jednorazowo uzupełnia zdjęcie i gramaturę z API Open Food Facts. | Could | ✔ |
| 16 | Przy dodawaniu produktu użytkownik może zrobić zdjęcie aparatem. Aplikacja zmniejsza je i wysyła na serwer, a serwer zapisuje je i udostępnia innym użytkownikom. | Could | ✔ |
| 17 | Formularz dodawania produktu ma przyciski powrotu do poprzedniego ekranu (na górze i na dole). | Could | ✔ |

### 5.2 Wymagania pozafunkcjonalne

| Nr | Wymaganie | Priorytet | Status |
|---|---|---|---|
| 1 | Aplikacja kliencka napisana w Javie w Android Studio (Android 8.0 / API 26 lub nowszy). | Must | ✔ |
| 2 | Serwer napisany w Javie (Spring Boot). | Must | ✔ |
| 3 | Komunikacja przez REST API, dane w formacie JSON. | Must | ✔ |
| 4 | Serwer ma co najmniej 3 endpointy REST. | Must | ✔ |
| 5 | Serwer obsługuje wielu klientów jednocześnie. | Must | ✔ (potwierdzone testem, sekcja 9) |
| 6 | Dane są przechowywane w bazie danych (nie znikają po restarcie serwera). | Must | ✔ |
| 7 | Walidacja danych: kod kreskowy tylko z cyfr (8 lub 13 znaków – EAN-8 / EAN-13), wartości odżywcze nie mogą być ujemne, nazwa jest wymagana, gramatura musi być większa od zera, wysłany plik musi być obrazem. | Should | ✔ |
| 8 | Odpowiedź serwera w sieci lokalnej w czasie poniżej 1 s. | Should | ✔ (najdłuższa odpowiedź w teście: 244 ms, na jednym komputerze) |
| 9 | Prosty i czytelny interfejs, aplikacja w języku polskim. | Should | ✔ |
| 10 | Aplikacja pokazuje czytelny komunikat, gdy nie ma połączenia z serwerem. | Should | ✔ |
| 11 | Serwer zwraca poprawne kody HTTP (`200`, `201`, `400`, `404`, `409`). | Should | ✔ |
| 12 | Kod przechowywany w repozytorium Git (GitHub), z instrukcją uruchomienia w README. | Could | ✔ |

---

## 6. Harmonogram i podział prac

### 6.1 Harmonogram

| Etap | Termin | Zadania |
|---|---|---|
| 1. Analiza i dokumentacja | 12.10 – 20.10.2026 | Temat, cel, przegląd literatury, wymagania, harmonogram |
| 2. Projekt systemu | 21.10 – 27.10.2026 | Schemat bazy danych, lista endpointów, format JSON, makiety ekranów |
| 3. Serwer – podstawy | 28.10 – 08.11.2026 | Projekt Spring Boot, encja `Product`, połączenie z bazą, endpointy GET i POST |
| 4. Aplikacja – podstawy | 28.10 – 12.11.2026 | Ekrany aplikacji, skanowanie kodu (ZXing), połączenie z serwerem (Retrofit) |
| 5. Integracja | 13.11 – 19.11.2026 | Pełny scenariusz: skan, wynik lub dodanie produktu, obsługa błędów |
| 6. Testy | 20.11 – 25.11.2026 | Test wielu klientów, testy na telefonie |
| 7. Poprawki i prezentacja | 26.11 – 30.11.2026 | Poprawki, dokumentacja końcowa, slajdy, próba prezentacji |
| **Prezentacja końcowa** | **01.12.2026 (wtorek)** | Pokaz działającej aplikacji i serwera |

### 6.2 Podział prac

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

## 7. Instrukcja uruchomienia

### 7.1 Serwer Spring Boot

**Wymagania:** Java 21, Maven / Maven Wrapper.

Przejdź do katalogu serwera i uruchom aplikację:


Na systemie Linux:

```bash
cd server
./mvnw spring-boot:run
```

Na systemie Windows:

```bat
cd server
mvnw.cmd spring-boot:run
```

Serwer zawsze uruchamiaj z katalogu `server`, bo ścieżki bazy danych (`./data/fooddb`) i zdjęć (`./data/images`) są względne.

Po uruchomieniu:

| Co | Gdzie |
|---|---|
| Serwer | `http://localhost:8080` |
| Baza H2 (plik) | `server/data/fooddb` |
| Zdjęcia z aplikacji | `server/data/images` |
| Podgląd bazy | `http://localhost:8080/h2-console` |

**Dane logowania do H2:**
- JDBC URL: `jdbc:h2:file:./data/fooddb;AUTO_SERVER=TRUE`
- użytkownik: `sa`
- hasło: puste

Plik `application.properties` zapisz w kodowaniu UTF-8 (najlepiej bez polskich znaków w komentarzach). Inaczej Maven zgłosi błąd budowania.

Możesz też zbudować gotowy plik JAR:

```bash
cd server
./mvnw clean package
java -jar target/foodserver-0.0.1-SNAPSHOT.jar
```

### 7.2 Aplikacja Android

1. Otwórz folder `android` w Android Studio.
2. Poczekaj na synchronizację Gradle i pobranie zależności (w tym biblioteki Glide).
3. Wybierz emulator Androida lub podłączony telefon z Androidem 8.0 lub nowszym.
4. Uruchom aplikację z poziomu Android Studio.

Adres serwera ustawia się w pliku `android/app/src/main/java/pl/pg/foodscanner/ApiClient.java`:

- w emulatorze: `http://10.0.2.2:8080/`,
- na fizycznym telefonie: adres komputera w sieci lokalnej.


Aplikacja prosi o zgodę na użycie aparatu przy robieniu zdjęcia produktu. Zdjęcia są pobierane z internetu lub z naszego serwera, więc urządzenie musi mieć dostęp do sieci.

### 7.3 Typowy scenariusz działania

1. Uruchom serwer.
2. Uruchom aplikację Android.
3. Zeskanuj kod kreskowy albo wpisz go ręcznie.
4. Aplikacja wysyła zapytanie `GET /api/products/{barcode}`.
5. Jeśli produkt istnieje, pokazują się jego dane odżywcze, gramatura i zdjęcie. Gdy produkt ich nie ma, aplikacja pokazuje „brak danych" i ikonę zastępczą.
6. Jeśli produktu nie ma, aplikacja proponuje dodanie nowego rekordu.
7. W formularzu użytkownik wypełnia dane i może kliknąć „Zrób zdjęcie produktu". Po zrobieniu zdjęcia widzi jego podgląd.
8. Po kliknięciu „Zapisz" aplikacja wysyła `POST /api/products`, a rekord trafia do bazy. Jeśli jest zdjęcie, aplikacja wysyła je zaraz potem na `POST /api/products/{barcode}/image`.
9. Z ekranu produktu można dodać go do koszyka, wybrać gramaturę i otworzyć koszyk z ekranu głównego.
10. Przyciski „Wróć" zamykają ekran bez zapisywania produktu.

Pierwsze wyszukanie produktu bez zdjęcia może potrwać kilka sekund, bo serwer pyta wtedy API Open Food Facts. Wynik jest zapisywany w bazie, więc kolejne zapytania są szybkie.

---

## 8. Dane startowe

### 8.1 Skąd pochodzą dane

Dane o produktach pochodzą z **Open Food Facts**. To otwarta baza produktów spożywczych tworzona przez użytkowników z całego świata.

- Strona z danymi do pobrania: [https://world.openfoodfacts.org/data](https://world.openfoodfacts.org/data)
- Plik CSV z wszystkimi produktami spożywczymi: [en.openfoodfacts.org.products.csv.gz](https://static.openfoodfacts.org/data/en.openfoodfacts.org.products.csv.gz). Open Food Facts odświeża go co noc. Po rozpakowaniu ma około 9 GB.
- Opis kolumn w pliku: [data-fields.txt](https://static.openfoodfacts.org/data/data-fields.txt)
- Dokumentacja API (używamy jej do uzupełniania zdjęć i gramatury): [https://openfoodfacts.github.io/openfoodfacts-server/api/](https://openfoodfacts.github.io/openfoodfacts-server/api/)

### 8.2 Jak powstał plik `openfoodfacts_sample.csv`

Pobraliśmy pełny zrzut z Open Food Facts i zostawiliśmy tylko potrzebne rekordy i kolumny:

1. Wybraliśmy produkty sprzedawane w Polsce.
2. Zostawiliśmy tylko produkty z kodem EAN-8 lub EAN-13.
3. Zostawiliśmy tylko produkty z pełnymi wartościami odżywczymi (kalorie, białko, tłuszcz, węglowodany).
4. Zapisaliśmy kolumny: kod kreskowy, nazwa, marka, kcal, białko, tłuszcz, węglowodany, cukry, sól (wartości na 100 g).

Plik jest w kodowaniu UTF-8.

### 8.3 Import do bazy

Przy pierwszym uruchomieniu serwera `ProductImporter` wczytuje produkty z tego pliku, ale tylko wtedy, gdy baza jest pusta. Bez pliku serwer wystartuje z pustą bazą, a produkty można dodawać przez aplikację.

### 8.4 Stan bazy

W naszym środowisku baza ma **24 703** produkty, z czego **16 442** ma zapisany link do zdjęcia. Braki w zdjęciach i gramaturze wynikają z niekompletnych danych w Open Food Facts. Serwer uzupełnia je przy pierwszym wyszukaniu produktu.

### 8.5 Licencja danych

Baza Open Food Facts jest udostępniona na licencji **ODbL** (Open Database License), a pojedyncze dane na licencji **DbCL**. Przy korzystaniu z danych trzeba podać źródło. Szczegóły: [https://world.openfoodfacts.org/data](https://world.openfoodfacts.org/data) [48][130].

## 9. Testy

### 9.1 Test wielu użytkowników jednocześnie

Plik `server/test_wielu_uzytkownikow.py` to skrypt w Pythonie. Symuluje wielu klientów, którzy korzystają z serwera w tej samej chwili. Każdy „wirtualny użytkownik" działa w osobnym wątku i wysyła zapytania tak jak aplikacja na telefonie. Skrypt zapisuje, czy każde zapytanie się powiodło, i mierzy czas odpowiedzi.

Uruchomienie:

```bash
cd server
python test_wielu_uzytkownikow.py
```

| Test | Co sprawdza | Oczekiwany wynik |
|---|---|---|
| 1 | 20 użytkowników dodaje ten sam produkt jednocześnie | Dokładnie 1 zapis udany, 19 odrzuconych jako duplikaty |
| 2 | 50 użytkowników pobiera istniejące produkty | Wszystkie dostają dane, odpowiedź poniżej 1 s |
| 3 | 20 użytkowników dodaje różne produkty jednocześnie | Wszystkie 20 produktów zapisanych |
| 4 | 30 użytkowników pyta o produkt, którego nie ma | Wszyscy dostają „nie znaleziono", odpowiedź jest szybka |

W teście 2 skrypt losuje tylko produkty ze zdjęciem. Dzięki temu serwer nie pyta Open Food Facts, a pomiar dotyczy samej bazy.

### 9.2 Wyniki testów

Serwer i skrypt działały na tym samym komputerze, a baza zawierała 24 703 produkty.

| Nr | Wynik testu | Średni czas | Najdłuższa odpowiedź | Ocena |
|---|---|---|---|---|
| 1 | 1 próba dodania udana, 19 odrzuconych jako duplikaty (nic się nie zdublowało) | 219 ms | 244 ms | zaliczony |
| 2 | Wszystkie 50 zapytań o istniejące produkty udane | 27 ms | 45 ms | zaliczony |
| 3 | Wszystkie 20 różnych produktów dodane | 50 ms | 74 ms | zaliczony |
| 4 | Wszystkie 30 zapytań o nieistniejący produkt dostało odpowiedź „nie znaleziono" | 13 ms | 20 ms | zaliczony |

**Wnioski:**
- Wszystkie 4 testy zakończyły się powodzeniem. Serwer nie zwrócił żadnego błędu wewnętrznego.
- Przy równoległym dodawaniu tego samego produktu powstał dokładnie jeden rekord, więc kod kreskowy jest unikalny także pod obciążeniem.
- Najdłuższa odpowiedź trwała 244 ms, czyli mniej niż założona 1 sekunda.

---

## 10. Funkcje aplikacji

### 10.1 Koszyk

Koszyk pozwala policzyć wartości odżywcze zestawu produktów.

- Z ekranu produktu użytkownik wybiera „Dodaj do koszyka" i podaje gramaturę. Domyślnie aplikacja podpowiada gramaturę całego opakowania, a gdy jej brak, 100 g.
- Dodanie tego samego produktu drugi raz zwiększa jego gramaturę w koszyku.
- W koszyku każdy produkt ma miniaturę zdjęcia, nazwę, pole z gramaturą (można ją zmienić) i przycisk usunięcia.
- Suma wartości odżywczych przelicza się na bieżąco według wzoru:

```
wartość = wartość na 100 g × gramatura / 100
```

- Podsumowanie zawiera łączną masę, kcal, białko, tłuszcz, węglowodany (w tym cukry) i sól.
- Koszyk jest w pamięci aplikacji i znika po jej zamknięciu.

### 10.2 Sprawdzanie kodów kreskowych

- Kod musi mieć dokładnie 8 lub 13 cyfr (EAN-8 / EAN-13). Pole w aplikacji przyjmuje tylko cyfry (maksymalnie 13), a serwer sprawdza format jeszcze raz.
- Kod jest kluczem głównym produktu. Przed zapisem serwer sprawdza, czy taki kod już istnieje. Zapis jest synchronizowany, więc dwa równoległe zapytania nie utworzą duplikatu.
- Serwer **nie sprawdza cyfry kontrolnej** EAN ani tego, czy kod istnieje w rzeczywistości.
- Przy dodawaniu produktu serwer **nie pyta** Open Food Facts. Nazwa i wartości odżywcze pochodzą tylko od użytkownika.

### 10.3 Zdjęcia z Open Food Facts

1. Przy pobraniu produktu bez zdjęcia (`imageUrl` puste) serwer pyta API Open Food Facts o ten sam kod kreskowy. Limit czasu to 3 s na połączenie i 5 s na odpowiedź.
2. Z odpowiedzi serwer wybiera pierwsze dostępne zdjęcie: małe zdjęcie przodu, zdjęcie przodu lub małe zdjęcie.
3. Jeśli produkt nie ma gramatury, serwer bierze ją z pola `product_quantity` albo odczytuje z tekstu, np. „400 g" lub „1,5 l".
4. Wynik trafia do bazy. Gdy zdjęcia nie ma, serwer zapisuje pusty tekst, żeby nie pytać ponownie. Gdy nie ma sieci, nic nie zapisuje i spróbuje przy następnym zapytaniu.

Open Food Facts uzupełnia tylko zdjęcie i gramaturę. Dopasowanie odbywa się wyłącznie po kodzie kreskowym.

### 10.4 Zdjęcia zrobione w aplikacji

1. Użytkownik klika „Zrób zdjęcie produktu" w formularzu dodawania i robi zdjęcie aparatem.
2. Aplikacja zmniejsza zdjęcie do 800 px, poprawia jego obrót i zapisuje jako JPEG.
3. Po zapisaniu produktu aplikacja wysyła zdjęcie na `POST /api/products/{barcode}/image`.
4. Serwer sprawdza, czy kod ma poprawny format, czy produkt istnieje w bazie, czy plik nie jest pusty i czy da się go odczytać jako obraz.
5. Serwer zapisuje plik jako `server/data/images/{barcode}.jpg` i ustawia w bazie adres do niego. W odpowiedzi zamienia adres względny na pełny, dzięki czemu zdjęcie działa na emulatorze i na telefonie.

Serwer nie ocenia treści zdjęcia, więc przyjmie każdy poprawny plik graficzny.

---

## 11. Ograniczenia i dalszy rozwój

### Ograniczenia

- Brak edycji danych produktu (`PUT /api/products/{barcode}`) i moderacji danych dodawanych przez użytkowników.
- Brak logowania użytkowników i zabezpieczeń (komunikacja przez HTTP). W projekcie zaliczeniowym w sieci lokalnej jest to akceptowalne.
- Baza H2 i zdjęcia (`server/data/`) są lokalne dla każdego komputera z serwerem. W wersji docelowej trzeba użyć PostgreSQL / MySQL i wspólnego miejsca na zdjęcia.
- Serwer sprawdza format kodu kreskowego, ale nie jego cyfrę kontrolną.
- Dane z Open Food Facts tworzy społeczność, więc mogą zawierać błędy lub być nieaktualne [10]. Część produktów nie ma zdjęcia ani gramatury.
- Dla produktów z gramaturą w mililitrach przyjmujemy uproszczenie 1 ml ≈ 1 g.
- Test wielu użytkowników wykonano na jednym komputerze. Nie wykonano jeszcze testów w sieci Wi-Fi z kilkoma telefonami.
- Brak endpointu do usuwania produktów (usuwanie tylko przez konsolę H2).

### Możliwe rozszerzenia

- lista produktów i wyszukiwanie po nazwie w aplikacji,
- zapis koszyka,
- paginacja listy produktów,
- sprawdzanie cyfry kontrolnej EAN,
- podpowiedzi danych z Open Food Facts przy dodawaniu produktu.

### Licencja danych

Dane i zdjęcia z Open Food Facts podlegają jego licencji. Warunki ponownego wykorzystania opisano na stronie projektu.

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

### Źródła danych i dokumentacja techniczna

- Open Food Facts – otwarta, tworzona przez użytkowników baza produktów spożywczych: [https://world.openfoodfacts.org](https://world.openfoodfacts.org)
- Dokumentacja API Open Food Facts: [https://openfoodfacts.github.io/openfoodfacts-server/api/](https://openfoodfacts.github.io/openfoodfacts-server/api/)
