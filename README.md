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


- **produkt jest w bazie** → aplikacja pokazuje informacje o nim (kaloryczność na 100 g, białko, tłuszcze, węglowodany, cukry, sól), a także gramaturę opakowania i zdjęcie produktu (jeśli są dostępne),
- **produktu nie ma w bazie** → użytkownik może sam dodać produkt i jego wartości odżywcze.


Dodatkowo użytkownik może dodawać produkty do **koszyka**, wybierać ich gramaturę i zobaczyć sumę wartości odżywczych.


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
| Baza danych | relacyjna baza danych (H2 zapisywana w pliku na etapie projektu, PostgreSQL / MySQL docelowo) |
| Źródło danych | Open Food Facts (zrzut CSV, produkty sprzedawane w Polsce) |
| Komunikacja | REST, format JSON, protokół HTTP |
| Liczba endpointów | minimum 3 (zrealizowano 3) |
| Wielu klientów | serwer obsługuje równoległe zapytania od wielu aplikacji |


### Proste biblioteki, z których korzystamy


**Aplikacja (Android):**
- `zxing-android-embedded` – skanowanie kodu kreskowego aparatem,
- `Retrofit` + `Gson` – wysyłanie zapytań HTTP i zamiana JSON na obiekty Java,
- `Glide` – wczytywanie zdjęć produktów z internetu.


**Serwer:**
- `Spring Boot Web` – endpointy REST (oraz `RestClient` do jednorazowego uzupełniania danych z Open Food Facts),
- `Spring Data JPA` – zapis i odczyt z bazy danych,
- `H2` / `PostgreSQL` – baza danych.


**Narzędzia pomocnicze:**
- Python 3 (tylko biblioteka standardowa) – skrypt `server/pobierz_dump.py`, który przygotowuje plik CSV z danymi produktów.


### Architektura (schemat)

[Telefon 1] ─┐
[Telefon 2] ─┼──  HTTP + JSON (REST)  ──>  [Serwer Spring Boot]  ──>  [Baza danych H2]
[Telefon N] ─┘                                    │                          ▲
                                                  │ (jednorazowo, brak       │ import przy pustej bazie
                                                  │  zdjęcia/gramatury)      │
                                                  ▼                    [openfoodfacts_sample.csv]
                                         [API Open Food Facts]

Zdjęcia produktów nie są przechowywane na serwerze. W bazie zapisany jest tylko link, a aplikacja pobiera obraz bezpośrednio z serwerów Open Food Facts.


### Endpointy REST


| Metoda | Adres | Opis | Status |
|---|---|---|---|
| `GET` | `/api/products/{barcode}` | Pobranie produktu po kodzie kreskowym (`200 OK` lub `404 Not Found`). Jeśli produkt nie ma zapisanego zdjęcia, serwer jednorazowo dopytuje Open Food Facts o zdjęcie i gramaturę, zapisuje wynik w bazie i zwraca go klientowi. | zrealizowano |
| `POST` | `/api/products` | Dodanie nowego produktu (`201`, `400` lub `409`) | zrealizowano |
| `GET` | `/api/products` | Lista wszystkich produktów | zrealizowano |
| `PUT` | `/api/products/{barcode}` | Aktualizacja danych produktu | nie zaimplementowano (opcjonalnie) |


Przykładowy JSON produktu:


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


Wszystkie wartości odżywcze podawane są na **100 g** produktu. Pole `weight` oznacza gramaturę całego opakowania w gramach (może być puste). Pole `imageUrl` zawiera link do zdjęcia (może być puste albo `""`, gdy zdjęcia nie ma).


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
- Open Food Facts jest wykorzystywany w badaniach jako duże, otwarte źródło danych o produktach [8], [9], [10], [11], co uzasadnia jego użycie jako źródła danych startowych w naszym projekcie.


---


## 4. Wymagania


Priorytety wymagań:


| Priorytet | Znaczenie |
|---|---|
| **Must** | musi być – bez tego projekt nie spełnia założeń |
| **Should** | powinno być – ważne, ale projekt zadziała bez tego |
| **Could** | może być – dodatek, jeśli starczy czasu |


### 4.1 Wymagania funkcjonalne


| Nr | Wymaganie | Priorytet | Status |
|---|---|---|---|
| 1 | Użytkownik może zeskanować kod kreskowy produktu aparatem telefonu. | Must | ✔ |
| 2 | Aplikacja wysyła zapytanie do serwera i sprawdza, czy produkt jest w bazie. | Must | ✔ |
| 3 | Jeśli produkt istnieje, aplikacja pokazuje: nazwę, markę, kalorie, białko, tłuszcze, węglowodany, cukry i sól (na 100 g). | Must | ✔ |
| 4 | Jeśli produktu nie ma, aplikacja wyświetla komunikat i proponuje dodanie produktu. | Must | ✔ |
| 5 | Użytkownik może wypełnić formularz z danymi nowego produktu i wysłać go na serwer. | Must | ✔ |
| 6 | Serwer zapisuje nowy produkt w bazie danych. | Must | ✔ |
| 7 | Użytkownik może wpisać kod kreskowy ręcznie (gdy skanowanie nie działa). | Should | ✔ |
| 8 | Serwer nie pozwala dodać drugiego produktu z tym samym kodem kreskowym. | Should | ✔ |
| 9 | Serwer udostępnia listę wszystkich produktów. | Should | ✔ |
| 10 | Użytkownik może poprawić dane istniejącego produktu. | Could | nie zrealizowano |
| 11 | Aplikacja pokazuje zdjęcie produktu (a gdy go brak, ikonę zastępczą) oraz gramaturę opakowania, jeśli są dostępne. | Should | ✔ |
| 12 | Użytkownik może dodać produkt do koszyka, wybrać gramaturę (domyślnie całe opakowanie, a przy braku danych 100 g), zmieniać ją i usuwać pozycje. | Could | ✔ |
| 13 | Koszyk pokazuje sumę wartości odżywczych (kcal, białko, tłuszcz, węglowodany, cukry, sól) przeliczoną na wybrane gramatury. | Could | ✔ |
| 14 | Baza jest zasilana danymi z Open Food Facts (import z pliku CSV przy pustej bazie). | Should | ✔ |
| 15 | Dla produktu bez zdjęcia serwer jednorazowo uzupełnia zdjęcie i gramaturę z API Open Food Facts. | Could | ✔ |


### 4.2 Wymagania pozafunkcjonalne


| Nr | Wymaganie | Priorytet | Status |
|---|---|---|---|
| 1 | Aplikacja kliencka napisana w Javie w Android Studio (Android 8.0 / API 26 lub nowszy). | Must | ✔ |
| 2 | Serwer napisany w Javie (Spring Boot). | Must | ✔ |
| 3 | Komunikacja przez REST API, dane w formacie JSON. | Must | ✔ |
| 4 | Serwer ma co najmniej 3 endpointy REST. | Must | ✔ |
| 5 | Serwer obsługuje wielu klientów jednocześnie. | Must | ✔ (test obciążeniowy do wykonania) |
| 6 | Dane są przechowywane w bazie danych (nie znikają po restarcie serwera – w wersji docelowej). | Must | ✔ |
| 7 | Walidacja danych: kod kreskowy tylko z cyfr (8 lub 13 znaków – EAN-8 / EAN-13), wartości odżywcze nie mogą być ujemne, nazwa jest wymagana, gramatura musi być większa od zera. | Should | ✔ |
| 8 | Odpowiedź serwera na zapytanie w sieci lokalnej w czasie poniżej 1 s. | Should | do zmierzenia w testach |
| 9 | Prosty i czytelny interfejs, aplikacja w języku polskim. | Should | ✔ |
| 10 | Aplikacja pokazuje czytelny komunikat, gdy nie ma połączenia z serwerem. | Should | ✔ |
| 11 | Serwer zwraca poprawne kody HTTP (`200`, `201`, `400`, `404`, `409`). | Should | ✔ |
| 12 | Kod przechowywany w repozytorium Git (GitHub), z instrukcją uruchomienia w README. | Could | ✔ |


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
- Zrzut danych (CSV) Open Food Facts: [https://static.openfoodfacts.org/data/en.openfoodfacts.org.products.csv.gz](https://static.openfoodfacts.org/data/en.openfoodfacts.org.products.csv.gz)


---


## 6. Instrukcja uruchomienia


### 6.1 Uruchomienie serwera Spring Boot


Wymagania:
- Java 21
- Maven / Maven Wrapper


Przejdź do katalogu serwera i uruchom aplikację:


```bash
cd server
./mvnw spring-boot:run
```


Na systemie Windows:


```bat
cd server
mvnw.cmd spring-boot:run
```


Serwer należy zawsze uruchamiać z katalogu `server`, ponieważ ścieżka bazy danych (`./data/fooddb`) jest względna.


Po uruchomieniu serwer będzie dostępny pod adresem:
- http://localhost:8080
- baza H2 będzie zapisana w katalogu `server/data/fooddb`
- podgląd bazy: http://localhost:8080/h2-console


Dane logowania do H2:
- JDBC URL: `jdbc:h2:file:./data/fooddb;AUTO_SERVER=TRUE`
- użytkownik: `sa`
- hasło: puste


Alternatywnie możesz zbudować gotowy plik JAR:


```bash
cd server
./mvnw clean package
java -jar target/foodserver-0.0.1-SNAPSHOT.jar
```


### 6.2 Uruchomienie aplikacji Android


1. Otwórz folder `android` w Android Studio.
2. Poczekaj na synchronizację Gradle i pobranie zależności (w tym biblioteki Glide).
3. Wybierz emulator Androida lub podłączony telefon z Androidem 8.0+.
4. Uruchom aplikację z poziomu Android Studio.


Uwaga dotycząca połączenia z serwerem:
- w emulatorze jest ustawione: `http://10.0.2.2:8080/`
- na fizycznym telefonie trzeba zmienić adres w pliku `android/app/src/main/java/pl/pg/foodscanner/ApiClient.java` na adres komputera w sieci lokalnej, np.:


```java
private static final String SERVER_URL = "http://192.168.1.24:8080/";
```


Telefon musi być w tej samej sieci Wi-Fi co komputer z serwerem. Zdjęcia produktów są pobierane z internetu, więc urządzenie musi mieć dostęp do sieci.


Jeśli aplikacja nie może połączyć się z serwerem, wyświetli komunikat: „Brak połączenia z serwerem”.


### 6.3 Typowy scenariusz działania


1. Uruchom serwer.
2. Uruchom aplikację Android.
3. Zeskanuj kod kreskowy albo wpisz go ręcznie.
4. Aplikacja wysyła zapytanie `GET /api/products/{barcode}` do serwera.
5. Jeśli produkt istnieje, pokazują się jego dane odżywcze, gramatura opakowania i zdjęcie (gdy produkt ich nie ma, aplikacja pokazuje „brak danych” i ikonę zastępczą).
6. Jeśli produktu nie ma, aplikacja proponuje dodanie nowego rekordu.
7. Po dodaniu produktu, formularz wysyła `POST /api/products` i rekord trafia do bazy danych.
8. Z ekranu produktu można dodać go do koszyka (przycisk „Dodaj do koszyka”), wybrać gramaturę i otworzyć koszyk z ekranu głównego.


Pierwsze wyszukanie produktu, który nie ma zapisanego zdjęcia, może potrwać kilka sekund, bo serwer wtedy pyta API Open Food Facts. Wynik jest zapisywany w bazie, więc kolejne zapytania są szybkie.


### 6.4 Dane startowe

Katalog `server/data/` (baza H2 i plik `openfoodfacts_sample.csv` z produktami z Open Food Facts) jest ignorowany przez Git, więc nie ma go w repozytorium. Plik CSV z danymi został wcześniej przygotowany na podstawie zrzutu danych Open Food Facts (produkty sprzedawane w Polsce, z kompletnymi wartościami odżywczymi i kodem EAN-8 lub EAN-13).

Przy pierwszym uruchomieniu serwera `ProductImporter` wczytuje produkty z pliku `server/data/openfoodfacts_sample.csv`, ale tylko wtedy, gdy baza jest pusta. Bez tego pliku serwer wystartuje z pustą bazą, a produkty można dodawać przez aplikację (`POST /api/products`).

Stan bazy w naszym środowisku (28.11.2026): **24 703** produkty, z czego **16 442** miało zapisany link do zdjęcia i **11 136** gramaturę opakowania.


## 7. Koszyk


Koszyk pozwala policzyć wartości odżywcze zestawu produktów.


- Z ekranu produktu użytkownik wybiera „Dodaj do koszyka” i podaje gramaturę. Domyślnie podpowiadana jest gramatura całego opakowania, a gdy jej brak, 100 g.
- Dodanie tego samego produktu drugi raz zwiększa jego gramaturę w koszyku.
- W koszyku każdy produkt ma miniaturę zdjęcia, nazwę, pole z edytowalną gramaturą i przycisk usunięcia.
- Suma wartości odżywczych przelicza się na bieżąco według wzoru:


```
wartość = wartość na 100 g × gramatura / 100
```


- Podsumowanie zawiera: łączną masę, kcal, białko, tłuszcz, węglowodany (w tym cukry) i sól.
- Koszyk jest przechowywany w pamięci aplikacji i znika po jej zamknięciu.


---


## 8. Ograniczenia i dalszy rozwój


- Brak edycji danych produktu (`PUT /api/products/{barcode}`) oraz moderacji danych dodawanych przez użytkowników.
- Brak uwierzytelniania użytkowników i zabezpieczeń (komunikacja przez HTTP, `usesCleartextTraffic`), co jest akceptowalne w projekcie zaliczeniowym w sieci lokalnej.
- Baza H2 jest lokalna dla każdego komputera z serwerem. W wersji docelowej należy użyć PostgreSQL / MySQL.
- Dane z Open Food Facts są tworzone przez społeczność, więc mogą zawierać błędy lub być nieaktualne [10]. Część produktów nie ma zdjęcia ani gramatury.
- Dla produktów z gramaturą podaną w mililitrach przyjmujemy uproszczenie 1 ml ≈ 1 g.
- Do wykonania: test obciążeniowy wielu klientów, kolekcja zapytań w Postmanie i pomiar czasu odpowiedzi serwera.
- Możliwe rozszerzenia: lista produktów i wyszukiwanie po nazwie w aplikacji, zapis koszyka, paginacja listy produktów, pełne pobieranie nowych produktów z API Open Food Facts dla nieznanych kodów.
- Dane i zdjęcia pochodzą z Open Food Facts i podlegają jego licencji (warunki ponownego wykorzystania opisane na stronie projektu).
