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
- **produktu nie ma w bazie** → użytkownik może sam dodać produkt, jego wartości odżywcze i zdjęcie zrobione aparatem telefonu.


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
| Źródło danych | Open Food Facts (plik CSV z produktami sprzedawanymi w Polsce) |
| Zdjęcia produktów | z Open Food Facts albo zrobione aparatem w aplikacji (zapisywane na serwerze) |
| Komunikacja | REST, format JSON, protokół HTTP |
| Liczba endpointów | minimum 3 (zrealizowano 4) |
| Wielu klientów | serwer obsługuje równoległe zapytania od wielu aplikacji |


### Proste biblioteki, z których korzystamy


**Aplikacja (Android):**
- `zxing-android-embedded` – skanowanie kodu kreskowego aparatem,
- `Retrofit` + `Gson` – wysyłanie zapytań HTTP i zamiana JSON na obiekty Java (w tym wysyłanie zdjęć jako multipart),
- `Glide` – wczytywanie zdjęć produktów z internetu i z naszego serwera.


**Serwer:**
- `Spring Boot Web` – endpointy REST (oraz `RestClient` do jednorazowego uzupełniania danych z Open Food Facts),
- `Spring Data JPA` – zapis i odczyt z bazy danych,
- `H2` / `PostgreSQL` – baza danych.


### Architektura (schemat)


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

Zdjęcia mają dwa źródła:
- **zdjęcie zrobione w aplikacji** – telefon zmniejsza je do 800 px, wysyła na serwer, a serwer zapisuje plik w katalogu `server/data/images/`. W bazie zapisywany jest adres do pliku,
- **zdjęcie z Open Food Facts** – gdy produkt nie ma zdjęcia, serwer przy pierwszym wyszukaniu pyta Open Food Facts o ten sam kod kreskowy i zapisuje w bazie link do ich zdjęcia (sam plik zostaje na ich serwerze).

Zdjęcie zrobione w aplikacji ma pierwszeństwo. Jeśli produkt ma już zdjęcie, serwer nie pyta Open Food Facts.


### Endpointy REST


| Metoda | Adres | Opis | Status |
|---|---|---|---|
| `GET` | `/api/products/{barcode}` | Pobranie produktu po kodzie kreskowym (`200 OK` lub `404 Not Found`). Jeśli produkt nie ma zapisanego zdjęcia, serwer jednorazowo dopytuje Open Food Facts o zdjęcie i gramaturę, zapisuje wynik w bazie i zwraca go klientowi. | zrealizowano |
| `POST` | `/api/products` | Dodanie nowego produktu (`201`, `400` lub `409`) | zrealizowano |
| `GET` | `/api/products` | Lista wszystkich produktów | zrealizowano |
| `POST` | `/api/products/{barcode}/image` | Wysłanie zdjęcia produktu (multipart, pole `file`). Plik trafia do `server/data/images/`, a w bazie zapisywany jest link (`200`, `400` lub `404`). | zrealizowano |
| `PUT` | `/api/products/{barcode}` | Aktualizacja danych produktu | nie zaimplementowano (opcjonalnie) |


Zdjęcia zapisane na serwerze są udostępniane pod adresem `/images/{barcode}.jpg`.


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
**Wniosek dla nas:** to dokładnie nasz schemat działania – „skanuj → znajdź w bazie → jeśli brak, dodaj produkt (ze zdjęciem)”.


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
- Dodawanie brakujących produktów (wraz ze zdjęciem) przez użytkowników pozwala szybko rozbudować bazę [1], [2], [8].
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
| 8 | Serwer nie pozwala dodać drugiego produktu z tym samym kodem kreskowym. | Should | ✔ (potwierdzone testem, sekcja 7) |
| 9 | Serwer udostępnia listę wszystkich produktów. | Should | ✔ |
| 10 | Użytkownik może poprawić dane istniejącego produktu. | Could | nie zrealizowano |
| 11 | Aplikacja pokazuje zdjęcie produktu (a gdy go brak, ikonę zastępczą) oraz gramaturę opakowania, jeśli są dostępne. | Should | ✔ |
| 12 | Użytkownik może dodać produkt do koszyka, wybrać gramaturę (domyślnie całe opakowanie, a przy braku danych 100 g), zmieniać ją i usuwać pozycje. | Could | ✔ |
| 13 | Koszyk pokazuje sumę wartości odżywczych (kcal, białko, tłuszcz, węglowodany, cukry, sól) przeliczoną na wybrane gramatury. | Could | ✔ |
| 14 | Baza jest zasilana danymi z Open Food Facts (import z pliku CSV przy pustej bazie). | Should | ✔ |
| 15 | Dla produktu bez zdjęcia serwer jednorazowo uzupełnia zdjęcie i gramaturę z API Open Food Facts. | Could | ✔ |
| 16 | Przy dodawaniu nowego produktu użytkownik może zrobić zdjęcie aparatem telefonu. Aplikacja zmniejsza je, wysyła na serwer, a serwer zapisuje je i udostępnia innym użytkownikom. | Could | ✔ |
| 17 | Formularz dodawania produktu ma przyciski powrotu do poprzedniego ekranu (na górze i na dole). | Could | ✔ |


### 4.2 Wymagania pozafunkcjonalne


| Nr | Wymaganie | Priorytet | Status |
|---|---|---|---|
| 1 | Aplikacja kliencka napisana w Javie w Android Studio (Android 8.0 / API 26 lub nowszy). | Must | ✔ |
| 2 | Serwer napisany w Javie (Spring Boot). | Must | ✔ |
| 3 | Komunikacja przez REST API, dane w formacie JSON. | Must | ✔ |
| 4 | Serwer ma co najmniej 3 endpointy REST. | Must | ✔ |
| 5 | Serwer obsługuje wielu klientów jednocześnie. | Must | ✔ (potwierdzone testem, sekcja 7) |
| 6 | Dane są przechowywane w bazie danych (nie znikają po restarcie serwera – w wersji docelowej). | Must | ✔ |
| 7 | Walidacja danych: kod kreskowy tylko z cyfr (8 lub 13 znaków – EAN-8 / EAN-13), wartości odżywcze nie mogą być ujemne, nazwa jest wymagana, gramatura musi być większa od zera, wysłany plik musi być obrazem. | Should | ✔ |
| 8 | Odpowiedź serwera na zapytanie w sieci lokalnej w czasie poniżej 1 s. | Should | ✔ (najdłuższa odpowiedź w teście: 244 ms, na jednym komputerze) |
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


Serwer należy zawsze uruchamiać z katalogu `server`, ponieważ ścieżki bazy danych (`./data/fooddb`) i zdjęć (`./data/images`) są względne.


Po uruchomieniu serwer będzie dostępny pod adresem:
- http://localhost:8080
- baza H2 będzie zapisana w katalogu `server/data/fooddb`
- zdjęcia zrobione w aplikacji będą zapisywane w katalogu `server/data/images`
- podgląd bazy: http://localhost:8080/h2-console


Dane logowania do H2:
- JDBC URL: `jdbc:h2:file:./data/fooddb;AUTO_SERVER=TRUE`
- użytkownik: `sa`
- hasło: puste


Plik `application.properties` powinien być zapisany w kodowaniu UTF-8 (najlepiej bez polskich znaków w komentarzach), inaczej Maven zgłosi błąd budowania.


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


Telefon musi być w tej samej sieci Wi-Fi co komputer z serwerem. Zdjęcia produktów są pobierane z internetu lub z naszego serwera, więc urządzenie musi mieć dostęp do sieci. Do zrobienia zdjęcia produktu aplikacja prosi o zgodę na użycie aparatu.


Jeśli aplikacja nie może połączyć się z serwerem, wyświetli komunikat: „Brak połączenia z serwerem”.


### 6.3 Typowy scenariusz działania


1. Uruchom serwer.
2. Uruchom aplikację Android.
3. Zeskanuj kod kreskowy albo wpisz go ręcznie.
4. Aplikacja wysyła zapytanie `GET /api/products/{barcode}` do serwera.
5. Jeśli produkt istnieje, pokazują się jego dane odżywcze, gramatura opakowania i zdjęcie (gdy produkt ich nie ma, aplikacja pokazuje „brak danych” i ikonę zastępczą).
6. Jeśli produktu nie ma, aplikacja proponuje dodanie nowego rekordu.
7. W formularzu użytkownik wypełnia dane i może kliknąć „Zrób zdjęcie produktu”. Po zrobieniu zdjęcia widzi jego podgląd.
8. Po kliknięciu „Zapisz” formularz wysyła `POST /api/products` i rekord trafia do bazy danych. Jeśli jest zdjęcie, aplikacja wysyła je zaraz potem na `POST /api/products/{barcode}/image`.
9. Z ekranu produktu można dodać go do koszyka (przycisk „Dodaj do koszyka”), wybrać gramaturę i otworzyć koszyk z ekranu głównego.
10. Przyciski „Wróć” (na górze i na dole formularza) zamykają ekran bez zapisywania produktu.


Pierwsze wyszukanie produktu, który nie ma zapisanego zdjęcia, może potrwać kilka sekund, bo serwer wtedy pyta API Open Food Facts. Wynik jest zapisywany w bazie, więc kolejne zapytania są szybkie.


### 6.4 Dane startowe


Katalog `server/data/` (baza H2, zdjęcia i plik `openfoodfacts_sample.csv` z produktami z Open Food Facts) jest ignorowany przez Git, więc nie ma go w repozytorium. Plik CSV został wcześniej przygotowany na podstawie zrzutu danych Open Food Facts (produkty sprzedawane w Polsce, z kompletnymi wartościami odżywczymi i kodem EAN-8 lub EAN-13).


Przy pierwszym uruchomieniu serwera `ProductImporter` wczytuje produkty z pliku `server/data/openfoodfacts_sample.csv`, ale tylko wtedy, gdy baza jest pusta. Bez tego pliku serwer wystartuje z pustą bazą, a produkty można dodawać przez aplikację.


Stan bazy w naszym środowisku (28.11.2026): **24 703** produkty, z czego **16 442** ma zapisany link do zdjęcia. Braki w zdjęciach i gramaturze wynikają z niekompletności danych w Open Food Facts.


---


## 7. Testy


### 7.1 Test wielu użytkowników jednocześnie


Plik `server/test_wielu_uzytkownikow.py` to skrypt w Pythonie (tylko biblioteka standardowa), który symuluje wielu klientów korzystających z serwera w tej samej chwili. Każdy „wirtualny użytkownik" działa w osobnym wątku i wysyła zapytania do serwera tak samo jak aplikacja na telefonie. Dla każdej odpowiedzi skrypt zapisuje, czy zapytanie się powiodło, i mierzy czas odpowiedzi.


Uruchomienie (serwer musi działać):


```bash
cd server
python test_wielu_uzytkownikow.py
```


Skrypt wykonuje cztery testy.


**Test 1 – 20 użytkowników dodaje ten sam produkt w tej samej chwili.**
Sprawdza zasadę, że kod kreskowy jest unikalny. Oczekiwane jest, że dokładnie jednemu użytkownikowi uda się dodać produkt, a pozostałym 19 serwer odmówi jako duplikatom. Dzięki temu w bazie nie powstają zdublowane rekordy, nawet gdy kilka osób kliknie „Dodaj" jednocześnie.


**Test 2 – 50 użytkowników pobiera informacje o istniejących produktach.**
Sprawdza odczyt z bazy przy dużym ruchu. Każdy z 50 użytkowników ma dostać dane produktu, a odpowiedź ma trwać krócej niż 1 sekundę. Skrypt losuje tylko produkty ze zdjęciem, żeby serwer nie odpytywał Open Food Facts i pomiar dotyczył samej bazy.


**Test 3 – 20 użytkowników dodaje różne produkty jednocześnie.**
Sprawdza, czy równoległe zapisy różnych produktów nie przeszkadzają sobie nawzajem. Oczekiwane jest, że wszystkie 20 produktów zostanie poprawnie dodanych.


**Test 4 – 30 użytkowników pyta o produkt, którego nie ma w bazie.**
Sprawdza, czy przy dużym ruchu serwer konsekwentnie informuje, że produkt nie istnieje, i robi to szybko.


Testy 1 i 3 dodają do bazy produkty testowe o nazwie „TEST wielu uzytkownikow". Można je usunąć w konsoli H2 (http://localhost:8080/h2-console), np. `DELETE FROM PRODUCTS WHERE NAME = 'TEST wielu uzytkownikow';`.


### 7.2 Wyniki testów


Data wykonania: **28.11.2026**. Serwer i skrypt działały na tym samym komputerze, a baza zawierała 24 703 produkty.


| Nr | Co się stało | Średni czas odpowiedzi | Najdłuższa odpowiedź | Wynik |
|---|---|---|---|---|
| 1 | 1 próba dodania zakończyła się sukcesem, 19 pozostałych zostało odrzuconych jako duplikaty (nic się nie zdublowało) | 219 ms | 244 ms | zaliczony |
| 2 | wszystkie 50 zapytań o istniejące produkty zakończyło się sukcesem | 27 ms | 45 ms | zaliczony |
| 3 | wszystkie 20 różnych produktów zostało dodanych | 50 ms | 74 ms | zaliczony |
| 4 | wszystkie 30 zapytań o nieistniejący produkt dostało poprawną odpowiedź „nie znaleziono" | 13 ms | 20 ms | zaliczony |


**Wnioski:**
- Wszystkie 4 testy zakończyły się powodzeniem, a serwer nie zwrócił żadnego błędu wewnętrznego.
- Przy równoległym dodawaniu tego samego produktu powstał dokładnie jeden rekord, więc kod kreskowy rzeczywiście jest unikalny nawet pod obciążeniem.
- Najdłuższa odpowiedź trwała 244 ms, czyli poniżej założonej 1 sekundy.
- Pomiar wykonano na jednym komputerze (localhost). W sieci Wi-Fi czasy mogą być nieco dłuższe.


---


## 8. Koszyk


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


## 9. Sprawdzanie kodów i zdjęć


### Kody kreskowe


- Kod musi mieć dokładnie 8 lub 13 cyfr (EAN-8 / EAN-13). Pole w aplikacji przyjmuje tylko cyfry (maksymalnie 13), a serwer sprawdza format ponownie.
- Kod jest kluczem głównym produktu. Przed zapisem serwer sprawdza, czy taki kod już istnieje. Zapis jest synchronizowany, więc dwa równoległe zapytania nie utworzą duplikatu.
- Serwer **nie weryfikuje cyfry kontrolnej** EAN ani tego, czy kod istnieje w rzeczywistości.
- Przy dodawaniu produktu serwer **nie sprawdza** Open Food Facts. Dane (nazwa, wartości odżywcze) pochodzą wyłącznie od użytkownika.


### Zdjęcia z Open Food Facts


1. Przy pobraniu produktu, który nie ma zapisanego zdjęcia (`imageUrl` puste), serwer wysyła zapytanie do API Open Food Facts o ten sam kod kreskowy (limit czasu 3 s na połączenie i 5 s na odpowiedź).
2. Z odpowiedzi wybiera pierwsze dostępne zdjęcie: małe zdjęcie przodu, zdjęcie przodu lub małe zdjęcie.
3. Jeśli produkt nie ma gramatury, serwer pobiera ją z pola `product_quantity` albo odczytuje z tekstu typu „400 g" lub „1,5 l".
4. Wynik zapisuje w bazie. Gdy zdjęcia nie ma, zapisuje pusty tekst, żeby nie pytać ponownie. Gdy nie ma sieci, nic nie zapisuje i spróbuje przy następnym zapytaniu.


Open Food Facts uzupełnia tylko zdjęcie i gramaturę. Dopasowanie odbywa się wyłącznie po kodzie kreskowym.


### Zdjęcia zrobione w aplikacji


1. Użytkownik klika „Zrób zdjęcie produktu" w formularzu dodawania i robi zdjęcie aparatem (aplikacja prosi o zgodę na aparat).
2. Aplikacja zmniejsza zdjęcie do 800 px, poprawia jego obrót i zapisuje jako JPEG.
3. Po zapisaniu produktu aplikacja wysyła zdjęcie na `POST /api/products/{barcode}/image`.
4. Serwer sprawdza, czy kod ma poprawny format, czy produkt istnieje w bazie, czy plik nie jest pusty i czy da się go odczytać jako obraz.
5. Serwer zapisuje plik jako `server/data/images/{barcode}.jpg` i ustawia w bazie adres do niego. W odpowiedzi serwer zamienia adres względny na pełny, dzięki czemu zdjęcie działa zarówno na emulatorze, jak i na fizycznym telefonie.


Serwer nie ocenia treści zdjęcia, więc przyjmie każdy poprawny plik graficzny.


---


## 10. Ograniczenia i dalszy rozwój


- Brak edycji danych produktu (`PUT /api/products/{barcode}`) oraz moderacji danych dodawanych przez użytkowników.
- Brak uwierzytelniania użytkowników i zabezpieczeń (komunikacja przez HTTP), co jest akceptowalne w projekcie zaliczeniowym w sieci lokalnej.
- Baza H2 i zdjęcia (`server/data/`) są lokalne dla każdego komputera z serwerem. W wersji docelowej należy użyć PostgreSQL / MySQL i wspólnego miejsca na zdjęcia.
- Serwer sprawdza format kodu kreskowego, ale nie jego cyfrę kontrolną.
- Dane z Open Food Facts są tworzone przez społeczność, więc mogą zawierać błędy lub być nieaktualne [10]. Część produktów nie ma zdjęcia ani gramatury.
- Dla produktów z gramaturą podaną w mililitrach przyjmujemy uproszczenie 1 ml ≈ 1 g.
- Test wielu użytkowników wykonano na jednym komputerze. Nie wykonano jeszcze testów w sieci Wi-Fi z kilkoma telefonami ani kolekcji zapytań w Postmanie.
- Brak endpointu do usuwania produktów (usuwanie tylko przez konsolę H2).
- Możliwe rozszerzenia: lista produktów i wyszukiwanie po nazwie w aplikacji, zapis koszyka, paginacja listy produktów, weryfikacja cyfry kontrolnej EAN, podpowiedzi danych z Open Food Facts przy dodawaniu produktu.
- Dane i zdjęcia z Open Food Facts podlegają jego licencji (warunki ponownego wykorzystania opisane na stronie projektu).
