# Food-Product-Information-Application-With-Barcode-Scanner

**Temat:** Aplikacja mobilna – informacje o produktach spożywczych na podstawie kodu kreskowego
Skanowanie kodu kreskowego produktu, sprawdzanie czy istnieje w bazie -> jeśli tak to zwrócenie informacji o nim (np. kaloryczność/100g, ilość białka, tłuszczy..)
Jeśli dany produkt nie został odnaleziony -> możliwość wprowadzenia produktu i informacji o nim
Wymiana danych z serwerem w formacie JSON i z wykorzystaniem techniki REST, obsługa wielu klientów

---

## Autorzy i informacje formalne

- **Autorzy:** Jan Banaszyński, Mateusz Grzelak  
- **Przedmiot:** Przetwarzanie rozproszone w zastosowaniach medycznych, 4 rok  
- **Prowadząca:** mgr. inż. Antoni Górecki  
- **Uczelnia:** Politechnika Gdańska, Wydział ETI, Katedra Inżynierii Biomedycznej (KIB)  

<p align="center">
  <img src="pg_logo_kolor_podstawowa_2.jpg" alt="Logo Politechniki Gdańskiej" height="80">
  <img src="Logo_KIB.png" alt="Logo KIB" height="80">
</p>

---

## Cel projektu i etapy

Celem projektu jest przygotowanie aplikacji mobilnej przedstawiającej informacje o produktach spożywczych na podstawie kodu kreskowego.

## Założenia projektowe
Technologia: klient - Java Android Studio, serwer - Java;
Wykorzystanie bazy danych;
Minimum 3 endpointy w serwerze REST

---

## Przegląd Literatury

### Artykuły

## Skanowanie kodów kreskowych i aplikacje dietetyczne

### 1.1 Dunford E.K., Neal B. (2017)
**FoodSwitch and use of crowdsourcing to inform nutrient databases**
*Czasopismo:* Journal of Food Composition and Analysis, 64:13–17 · **DOI:** [10.1016/j.jfca.2017.07.022](https://doi.org/10.1016/j.jfca.2017.07.022)

Praca w recenzowanym czasopiśmie z zakresu analizy składu żywności, poświęcona wykorzystaniu crowdsourcingu (danych zbieranych przez aplikację FoodSwitch) do budowy i aktualizacji baz danych żywieniowych. Bezpośrednio uzasadnia funkcję „produkt nieznaleziony → użytkownik wprowadza dane". *Ograniczenie: abstrakt niedostępny przy odczycie 15.10.2026 (strona Elsevier); treść ocenić po pełnym tekście.* Cytowań: b.d.

### 1.2 Wellard-Cole L., Potter M., Jung J., i in. (2018)
**A Tool to Measure Young Adults' Food Intake: Design and Development of an Australian Database of Foods for the Eat and Track Smartphone App**
*Czasopismo:* JMIR mHealth and uHealth, 6(11):e12136 · **DOI:** [10.2196/12136](https://doi.org/10.2196/12136)

Praca projektowa: adaptacja narodowej bazy składu żywności (AUSNUT 2011–13) do bazy aplikacji (6 274 pozycje) oraz 3 rundy testów użyteczności z młodymi dorosłymi (średni wynik SUS = 69). Artykuł omawia też rolę skanowania kodów kreskowych dla produktów paczkowanych i jego ograniczenia (żywność nieprzetworzona, gotowana poza domem). Wzorce do rozdziału o projektowaniu bazy produktów i badaniu użyteczności. Status recenzji potwierdzony na stronie (recenzenci: Y. Probst, K. Appleton). Cytowania: 14 (licznik JMIR, odczyt 15.10.2026).

### 1.3 Evenepoel C., Clevers E., Deroover L., i in. (2020)
**Accuracy of Nutrient Calculations Using the Consumer-Focused Online App MyFitnessPal: Validation Study**
*Czasopismo:* Journal of Medical Internet Research, 22(10):e18237 · **DOI:** [10.2196/18237](https://doi.org/10.2196/18237)

Walidacja bazy MyFitnessPal (w tym zapisów tworzonych przez skanowanie kodów kreskowych) względem belgijskiej bazy Nubel, u 50 uczestników (2 × 4-dniowe dzienniczki). Po usunięciu wartości skrajnych: dobra zgodność dla energii, makroskładników, cukrów i błonnika; słaba dla cholesterolu i sodu. Wniosek ważny dla projektu: dane o energii i makroskładnikach z bazy aplikacji mogą być zadowalająco trafne, ale wymagają kontroli jakości, a część pól — nie. Status recenzji potwierdzony (recenzenci wymienieni na stronie). Cytowań: b.d.

### 1.4 Hanras E., Chevrier B., Dorard G. (2024)
**Who uses food barcode scanner apps and why? Exploration of users' characteristics and development of the Food Barcode Scanner App Questionnaire**
*Czasopismo:* Journal of Human Nutrition and Dietetics · **DOI:** [10.1111/jhn.13240](https://doi.org/10.1111/jhn.13240)

Badanie dokładnie Twojego typu aplikacji: ankieta 1 626 kobiet, z których 25,7% używało aplikacji ze skanerem kodów kreskowych; opracowano i zwalidowano 14-itemowy kwestionariusz FBSAQ (czynniki: patologiczne używanie, troska o dietę, wykluczanie niezdrowych składników). Przydatne do uzasadnienia grupy docelowej i wymagań funkcjonalnych. *Ograniczenie: próba wyłącznie kobiet.* Strona Wiley eksponuje historię recenzji; cytowania: 5 (CrossRef, wg strony Wiley, odczyt 15.10.2026).

### 1.5 Fernandez-Lazaro C.I., Santamaría G., Fernandez Milano A., i in. (2024)
**Nutrition-Related Mobile Apps in the Spanish App Stores: Quality and Content Analysis**
*Czasopismo:* JMIR mHealth and uHealth, 12:e52424 · **DOI:** [10.2196/52424](https://doi.org/10.2196/52424)

Analiza treści i jakości 42 aplikacji żywieniowych z hiszpańskich sklepów (skala uMARS, średnio 3,78/5): skanowanie kodów/QR oferowało 17 z 42 aplikacji (41%); zróżnicowane bazy żywieniowe wskazane jako możliwe źródło rozbieżności w wyliczeniach. Materiał do analizy porównawczej istniejących rozwiązań. Status recenzji potwierdzony (recenzenci wymienieni na stronie). Cytowania: 6 (licznik JMIR, odczyt 15.10.2026).

### 1.6 Zamora Zamorano G., Déniz-García A., Torres-Castaño A., i in. (2026)
**The Landscape of Mobile Apps for Healthy Eating: Case Study for a Systematic Review and Quality Assessment**
*Czasopismo:* JMIR mHealth and uHealth, 14:e68737 · **DOI:** [10.2196/68737](https://doi.org/10.2196/68737)

Najświeższy (2026) systematyczny przegląd aplikacji zdrowego żywienia: trzystopniowa ocena jakości informacji, użyteczności i funkcji zmiany zachowań (m.in. Yazio, MyNetDiary, FatSecret ze skanerami kodów). Punkt wyjścia do rozdziału „stan obecny rozwiązań". Status recenzji potwierdzony (recenzenci wymienieni na stronie). Cytowań: b.d. (publikacja nowa).


### 1.7 Dunford E., Trevena H., Goodsell C., i in. (2014)
**FoodSwitch: A Mobile Phone App to Enable Consumers to Make Healthier Food Choices and Crowdsourcing of National Food Composition Data**
*Czasopismo:* JMIR mHealth and uHealth, 2(3):e37 · **DOI:** [10.2196/mhealth.3230](https://doi.org/10.2196/mhealth.3230)

Fundamentowy opis aplikacji ze skanowaniem kodów kreskowych opartej na bazie 17 000 australijskich produktów: skanowanie kodu wybrano jako optymalny mechanizm interakcji telefonu z bazą; informacje o ponad 30 000 dodatkowych produktach uzyskano od użytkowników dzięki funkcji crowdsourcingowej w aplikacji (pełny tekst JMIR opisuje, że przy nieznalezieniu kodu w bazie użytkownik fotografuje opakowanie i etykietę). Cytowania: 218 (licznik JMIR, odczyt 15.10.2026).

---

## Bazy danych produktów spożywczych i jakość danych

### 2.1 Harrington R.A., Adhikari V., Rayner M., Scarborough P. (2019)
**Nutrient composition databases in the age of big data: foodDB, a comprehensive, real-time database infrastructure**
*Czasopismo:* BMJ Open, 9(6):e026652 · **DOI:** [10.1136/bmjopen-2018-026652](https://doi.org/10.1136/bmjopen-2018-026652)

Opis infrastruktury nowoczesnej bazy produktów: automatyczny cotygodniowy zbiór danych o produktach z witryn supermarketów (skład, cena, dostępność). Artykuł omawia w wprowadzeniu crowdsourcing (FoodSwitch, Open Food Facts) jako uzupełnienie tradycyjnych tabel składu żywności. Wzorce do rozdziału o aktualizacji bazy produktów w Twoim projekcie. Status: „externally peer reviewed" (wymieniony na stronie BMJ/PMC). Cytowań: b.d.

### 2.2 Romero Ferreiro C., Lora Pablos D., Gómez de la Cámara A. (2021)
**Two Dimensions of Nutritional Value: Nutri-Score and NOVA**
*Czasopismo:* Nutrients, 13(8):2783 · **DOI:** [10.3390/nu13082783](https://doi.org/10.3390/nu13082783)

Porównanie dwóch klasyfikacji (Nutri-Score — jakość żywieniowa, NOVA — stopień przetworzenia) dla 9 931 produktów z hiszpańskiego rynku, pobranych z bazy Open Food Facts: żywność ultraprzetworzona występowała we wszystkich kategoriach Nutri-Score (od 26,08% w kategorii A do 83,69% w E). Przykład naukowego wykorzystania danych z crowdsourcingowej bazy OFF — do rozdziału o źródłach danych i prezentacji informacji o produkcie. Cytowania: 86 (Crossref, wg strony MDPI, odczyt 15.10.2026).

### 2.3 Holliday N., Leibinger A., Huizinga O., i in. (2023)
**Use of the WHO Nutrient Profile Model for Food Marketing Regulation in Germany: Feasibility and Public Health Implications**
*Czasopismo:* Obesity Facts · **DOI:** [10.1159/000534542](https://doi.org/10.1159/000534542)

Zastosowanie modelu WHO NPM do losowej próby 660 produktów z bazy Open Food Facts: kontrola jakości wykazała, że dane OFF są „względnie wiarygodne", ale u części produktów różniły się od danych producentów (potencjalnie nieaktualne). Mocny argument za mechanizmem weryfikacji i aktualizacji rekordów w Twojej aplikacji. *Ograniczenie: ocena trafności danych była badaniem ubocznym, nie głównym celem pracy.* Cytowań: b.d.

### 2.4 Jun D., Knowles K., Fazzino T.L. (2025)
**Examination of hyper-palatable foods and their nutrient characteristics using globally crowdsourced data**
*Czasopismo:* PLOS ONE, 20(6):e0325479 · **DOI:** [10.1371/journal.pone.0325479](https://doi.org/10.1371/journal.pone.0325479)

Badanie z użyciem danych OFF (314 229 produktów, 17 krajów) — cenne metodologicznie: opisuje procedury kontroli jakości danych crowdsourcingowych (deduplikacja po identyfikatorze produktu, usuwanie pozycji z niekompletnymi polami żywieniowymi, ocena reprezentatywności). Gotowy wzorzec kontroli jakości danych dla bazy produktów. *Ograniczenie: autorzy zaznaczają, że z powodu crowdsourcingowego charakteru danych wyniki nie są reprezentatywne dla krajowych rynków.* Cytowań: b.d.

