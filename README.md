# Moji stroški

Spletna aplikacija za beleženje, pregledovanje, urejanje in analiziranje osebnih stroškov. Uporabnik lahko dodaja nove stroške, jih ureja ali briše ter analizira porabo v izbranem časovnem obdobju in po kategorijah.



## Kazalo

1.  [Sodelujoči](#sodelujoči)
2.  [O projektu](#o-projektu)
3. [Besednjak](#besednjak)
4.  [Vizija projekta](#vizija-projekta)
    -   [Opis rešitve](#opis-rešitve)
    -   [Ključne funkcionalnosti](#ključne-funkcionalnosti)
    -   [Obseg rešitve in morebitne
        omejitve](#obseg-rešitve-in-morebitne-omejitve)
5.  [Uporabljene tehnologije](#uporabljene-tehnologije)
6.  [Struktura projekta](#struktura-projekta)
7.  [Zahteve za namestitev](#zahteve-za-namestitev)
8.  [Namestitev in zagon](#namestitev-in-zagon)
9.  [Funkcionalnosti aplikacije](#funkcionalnosti-aplikacije)
10.  [API-endpointi](#api-endpointi)
11. [Navodila za razvijalce](#navodila-za-razvijalce)
12. [Standardi kodiranja](#standardi-kodiranja)
13. [Testiranje](#testiranje)
14. [Diagram primerov uporabe](#diagram-primerov-uporabe)
15. [Podrobni opisi neimplementiranih primerov uporabe](#podrobni-opisi-neimplementiranih-primerov-uporabe)
16. [Razredni diagram](#razredni-diagram)

- [Uporabniške zgodbe in kriteriji sprejemljivosti (naloga 6)](docs/user-stories.md)
- [Uporabniške zgodbe in kriteriji sprejemljivosti (naloga 8)](docs/user-stories_v2.md)
- [Scrum v1 – statistične analize porabe](docs/scrum_v1.md)

## Sodelujoči

Imena članov skupine:
- Luka Poprask
- Tim Kovačič
- Klemen Kovač

## O projektu

**Moji stroški** je spletna aplikacija, namenjena spremljanju osebnih financ. Omogoča enostavno beleženje vsakodnevnih izdatkov in pregled nad porabo.

Vsak strošek vsebuje:
- opis stroška,
- znesek,
- kategorijo,
- datum.

Aplikacija je sestavljena iz treh glavnih delov:
- **Frontend:** uporabniški vmesnik, izdelan z ogrodjem React.
- **Backend:** strežniški del (REST API), izdelan s Spring Boot.
- **Podatkovna baza:** PostgreSQL, ki shranjuje podatke o stroških in teče v Docker vsebniku.

## Besednjak
| Pojem | Razlaga | Primer uporabe |
| :--- | :--- | :--- |
| Osebni strošek | Primarni uporabljeni objekt. Predstavlja porabo denarja uporabnika v realnem svetu. | 5€ za kavo je osebni strošek. |
| Uporabnik | Oseba, kateri je aplikacija namaenjena in jo tudi uporablja. | Uporabnik lahko spremlja svoje stroške. |
| Izdatek | Strošek, denar, ki je bil porabljen. | Izdatek za račun je znašal 22,50€ |
| Časovno obdobje | Opcija med filtri prikazanih stroškov, ki omejuje prikaz glede na izbrana datuma. | Časovno obdobje: med 1. 11. 2026 in 30. 11. 2026 |
| Kategorija stroška | Atribut stroška, ki opisuje za kakšno vrsto stroška gre. | Hrana, Prevoz, Stanovanje, Prosti čas, Zdravje, Drugo |
| Datum | Časovni okvir, natančen na dan. | `1. 11. 2026` pomeni prvi november leta 2026 |
| Filter | Orodje za omejevanje izpisov na spletni aplikaciji. | Filter lahko omeji stroške po datumu ali kategoriji. |
| Skupna poraba | Skupni seštevek izdatkov v določenem časovnem obdobju ali po drugih filtrih | Skupna poraba za mesec oktober je: `546,22€` |

## Vizija projekta

Vizija projekta **Moji stroški** je razviti preprosto in pregledno spletno aplikacijo, ki uporabnikom omogoča učinkovito spremljanje osebnih stroškov. Namen aplikacije je uporabnikom olajšati beleženje stroškov, omogočiti boljši pregled nad porabo denarja ter jim pomagati pri razumevanju njihovih potrošniških navad.

Aplikacija je namenjena posameznikom, ki želijo na enem mestu spremljati svoje vsakodnevne stroške, da bi tako dobili boljši nadzor nad porabo lastnih financ. Le te lahko razvrščajo po kategorijah in analizirajo porabo v izbranem časovnem obdobju.

### Opis rešitve

Rešitev predstavlja spletna aplikacija, sestavljena iz uporabniškega vmesnika, strežniškega dela in podatkovne baze. Uporabnik prek uporabniškega vmesnika upravlja svoje stroške, backend obdeluje zahtevke in skrbi za komunikacijo s podatkovno bazo, v kateri se podatki trajno shranjujejo.

Vsak zabeležen strošek vsebuje opis, znesek, kategorijo in datum. Na podlagi shranjenih podatkov lahko uporabnik spremlja skupno porabo ter izvede analizo stroškov za izbrano časovno obdobje in kategorijo.

#### Ključne funkcionalnosti

Aplikacija vključuje naslednje ključne funkcionalnosti:

- **Dodajanje stroškov:** uporabnik lahko vnese nov strošek z opisom, zneskom, kategorijo in datumom.
- **Pregled stroškov:** prikaz vseh zabeleženih stroškov na enem mestu.
- **Urejanje stroškov:** uporabnik lahko spremeni podatke že obstoječega stroška.
- **Brisanje stroškov:** uporabnik lahko odstrani stroške, ki jih ne želi več hraniti.
- **Pregled porabe:** prikaz skupnega zneska vseh stroškov in števila zabeleženih stroškov.
- **Analiza stroškov:** izračun skupne porabe v izbranem časovnem obdobju.
- **Filtriranje po kategorijah:** možnost omejitve analize na izbrano kategorijo stroškov.

#### Obseg rešitve in morebitne omejitve

Projekt zajema razvoj osnovne spletne aplikacije za osebno spremljanje stroškov. Vključuje uporabniški vmesnik, REST API za upravljanje podatkov ter PostgreSQL podatkovno bazo za njihovo shranjevanje.

Aplikacija trenutno omogoča:
- upravljanje posameznih stroškov,
- razvrščanje stroškov v vnaprej določene kategorije,
- pregled skupne porabe,
- analizo porabe glede na časovno obdobje in kategorijo.

Cilj prihodnjih nadgradenj bi bil razširiti funkcionalnosti aplikacije in uporabnikom ponuditi še boljši pregled nad njihovimi osebnimi financami.

## Uporabljene tehnologije

Navedene so verzije iz konfiguracijskih datotek `pom.xml` in `package.json`. Pri frontendu predpona `^` pomeni »ta ali novejša različica znotraj iste glavne različice«. Dejansko nameščene različice so zapisane v `package-lock.json`.

### Backend

| Tehnologija | Verzija | Namen |
|---|---|---|
| Java | 25 | programski jezik |
| Spring Boot | 4.1.1 | ogrodje za backend |
| Spring Web MVC | iz Spring Boot 4.1.1 | REST API |
| Spring Data JPA | iz Spring Boot 4.1.1 | dostop do podatkov |
| PostgreSQL JDBC Driver | iz Spring Boot 4.1.1 | povezava s PostgreSQL |
| Springdoc OpenAPI | 3.1.1 | Swagger UI dokumentacija API-ja |
| H2 Database | iz Spring Boot 4.1.1 | **vključena v `pom.xml`, vendar se v aplikaciji ne uporablja** (aplikacija uporablja PostgreSQL) |
| Maven Wrapper | priložen v projektu | gradnja in zagon brez ločene namestitve Mavena |

### Frontend

| Tehnologija | Verzija | Namen |
|---|---|---|
| React | ^19.3.1 | uporabniški vmesnik |
| React DOM | ^19.3.1 | izris komponent |
| Vite | ^8.3.4 | razvojni strežnik in gradnja |
| Axios | ^1.20.0 | HTTP zahteve do backenda |
| ESLint | ^10.13.0 | preverjanje kakovosti kode |
| @vitejs/plugin-react | ^6.1.2 | podpora za React v Vite |
| JavaScript, HTML, CSS | – | jeziki frontenda |

### Podatkovna baza in razvojna orodja

| Orodje | Verzija / opomba |
|---|---|
| PostgreSQL | 18 (Docker slika `postgres:18`) |
| Docker Desktop in Docker Compose | zagon podatkovne baze |
| DataGrip | pregled podatkovne baze (neobvezno) |
| IntelliJ IDEA | priporočeno razvojno okolje |
| Postman | testiranje API-ja |
| Git in GitHub | upravljanje izvorne kode |

## Struktura projekta

Po kloniranju repozitorija dobimo mapo `moji-stroski/`, ki je razdeljena na štiri glavne mape:

```text
moji-stroski/
├── backend/
│   ├── .mvn/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/si/student/backend/
│   │   │   │   ├── controller/
│   │   │   │   │   ├── StatistikaController.java,
│   │   │   │   │   ├── ProracunController.java
│   │   │   │   │   └── StrosekController.java
│   │   │   │   ├── repository/
│   │   │   │   │   ├── ProracunRepository.java
│   │   │   │   │   └── StrosekRepository.java
│   │   │   │   ├── services/
│   │   │   │   │   ├── StatistikaService.java,
│   │   │   │   │   ├── Proracun.java
│   │   │   │   │   ├── ProracunPregled.java
│   │   │   │   │   ├── ProracunService.java
│   │   │   │   │   └── Strosek.java
│   │   │   │   └── BackendApplication.java
│   │   │   └── resources/
│   │   │       ├── static/
│   │   │       ├── templates/
│   │   │       └── application.properties
│   │   └── test/
│   │       └── java/si/student/backend/
│   │           ├── controller/
│   │           │   ├── StatistikaControllerTest.java,
│   │           │   ├── StrosekControllerPdfTest.java
│   │           │   └── StrosekControllerTest.java
│   │           ├── services/
│   │           │   ├── StatistikaServiceTest.java,
│   │           │   ├── NasvetServiceTest.java
│   │           │   ├── PrijavaServiceTest.java
│   │           │   └── ProracunServiceTest.java
│   │           └── BackendApplicationTests.java
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
├── DPU/
│   └── DPU.png
├── docs/
│   ├── scrum_v1.md.
│   ├── user-stories.md
│   ├── user-stories_v2.md
│   ├── razredni_diagram.drawio
│   └── razredni_diagram.png
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── pages/
│   │   │   ├── Statistika.jsx
│   │   │   ├── StatistikaKategorije.jsx
│   │   │   ├── MesecnaStatistika.jsx
│   │   │   ├── PrimerjavaMesecev.jsx
│   │   │   └── statistikaFormat.js
│   │   ├── assets/
│   │   ├── services/
│   │   │   └── api.js
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── index.css
│   │   └── main.jsx
│   ├── index.html
│   ├── eslint.config.js
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
├── database/
│   ├── docker-compose.yml
│   └── .env.example
├── testiranje/
│   └── porocilo_testiranja.md
├── postman/
│   ├── collections/
│   ├── documents/
│   ├── environments/
│   ├── flows/
│   ├── globals/
│   ├── mocks/
│   └── specs/
├── .gitignore
└── README.md
```

| Mapa | Vsebina |
|---|---|
| `backend` | strežniška aplikacija (Spring Boot, REST API) |
| `frontend` | uporabniški vmesnik (React + Vite) |
| `database` | konfiguracija podatkovne baze (Docker Compose) |
| `postman` | zbirke in konfiguracije za testiranje API-ja |
| `docs` | dokumentacija (uporabniške zgodbe, razredni diagram, Scrum v1) |
| `testiranje` | poročilo o unit testiranju zaledja |

## Zahteve za namestitev

Pred zagonom projekta morajo biti nameščeni:

- **Java JDK 25** – za izvajanje backend aplikacije.
- **Node.js in npm** – za izvajanje frontend aplikacije.
- **Docker Desktop** – za zagon PostgreSQL podatkovne baze.
- **Git** – za upravljanje izvorne kode.
- **IntelliJ IDEA** – priporočeno razvojno okolje (neobvezno).
- **DataGrip** – priporočeno orodje za pregledovanje podatkovne baze (neobvezno).

Maven ni treba nameščati posebej, ker projekt vsebuje Maven Wrapper (`mvnw`, `mvnw.cmd`).

Različice, uporabljene pri razvoju:
- Java: 25
- Node.js: 24.11.1
- npm: 11.6.2
- PostgreSQL: 18
- Spring Boot: 4.1.1

## Namestitev in zagon

Za delovanje aplikacije je treba zagnati **tri dele v tem vrstnem redu**: podatkovno bazo, backend in frontend. Vsak del teče v svojem terminalu.

### 1. Prenos projekta

```bash
git clone https://github.com/TimKovacic/moji-stroski.git
cd moji-stroski
```

Nato odpremo mapo projekta v IntelliJ IDEA ali drugem urejevalniku kode.

### 2. Zagon podatkovne baze

Podatkovna baza PostgreSQL se zažene s pomočjo Docker Compose. Preden nadaljujemo, mora biti Docker Desktop zagnan.

Premaknemo se v mapo `database`:

```bash
cd database
```

Iz vzorčne datoteke ustvarimo svojo datoteko `.env`.

**Windows (PowerShell):**

```powershell
Copy-Item .env.example .env
```

**macOS / Linux:**

```bash
cp .env.example .env
```

Odpremo datoteko `database/.env` in nastavimo svoje geslo:

```env
DB_PASSWORD=izbrano_varno_geslo
```

Datoteka `.env` je v `.gitignore`, zato se ne objavi na GitHubu. Gesla ne objavljamo v repozitoriju.

Zaženemo podatkovno bazo:

```bash
docker compose up -d
```

Preverimo, ali podatkovna baza deluje (stanje mora biti `running`):

```bash
docker compose ps
```

Podatkovna baza uporablja naslednje nastavitve:

| Nastavitev | Vrednost |
|---|---|
| Vrsta podatkovne baze | PostgreSQL |
| Različica | 18 |
| Ime vsebnika | `moji-stroski-db` |
| Ime podatkovne baze | `stroski` |
| Uporabniško ime | `postgres` |
| Geslo | vrednost `DB_PASSWORD` iz datoteke `.env` |
| Vrata na računalniku | 5433 |
| Vrata v Docker vsebniku | 5432 |

Podatki se shranjujejo v Docker volume `postgres_data`, zato ostanejo ohranjeni tudi po ustavitvi vsebnika.

**Tabela `strosek` se ustvari samodejno.** Ob prvem zagonu backenda jo ustvari Hibernate (nastavitev `spring.jpa.hibernate.ddl-auto=update`), zato SQL skripte ni treba izvajati ročno.

Za ustavitev podatkovne baze uporabimo:

```bash
docker compose down
```

**Pomembno:** Ukaza `docker compose down -v` ne uporabljamo, če želimo ohraniti podatke, ker odstrani tudi Docker volume.
Lahko pa aplikacijo preprosto zapremo, a se v ozadju še vedno izvaja Docker daemon, zato ga lahko ustavimo preko opravilne vrstice, kjer z desnim klikom kliknemo na ikono Dockerja ter nato `Quit Docker Desktop`. Ali pa prekinemo opravilo Upravljitelju opravil.

### 3. Zagon backend aplikacije

Backend se nahaja v mapi `backend`. Konfiguracija je v datoteki:

```text
backend/src/main/resources/application.properties
```

Povezava s podatkovno bazo je nastavljena tako:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/stroski
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Backend potrebuje okoljsko spremenljivko `DB_PASSWORD`. Njena vrednost mora biti **enaka geslu**, ki je nastavljeno v datoteki `database/.env`.

**Možnost A: zagon v IntelliJ IDEA**

1. Odpremo **Run → Edit Configurations**.
2. Pri konfiguraciji aplikacije `BackendApplication` v polje **Environment variables** vpišemo:

```text
DB_PASSWORD=izbrano_varno_geslo
```

3. Zaženemo aplikacijo `BackendApplication`.

**Možnost B: zagon v terminalu**

Najprej se premaknemo v mapo `backend`.

*Windows (PowerShell):*

```powershell
cd backend
$env:DB_PASSWORD="izbrano_varno_geslo"
.\mvnw.cmd spring-boot:run
```

*macOS / Linux:*

```bash
cd backend
export DB_PASSWORD="izbrano_varno_geslo"
./mvnw spring-boot:run
```

Namesto `izbrano_varno_geslo` uporabimo dejansko geslo iz datoteke `.env`.

Če je zagon uspešen, backend posluša na naslovu:

```text
http://localhost:8080
```

Dokumentacija API-ja (Swagger UI) je dostopna na:

```text
http://localhost:8080/swagger-ui/index.html
```



### 4. Zagon frontend aplikacije

Frontend se nahaja v mapi `frontend`. Odpremo nov terminal in se premaknemo vanjo:

```bash
cd frontend
```

Namestimo potrebne odvisnosti (samo ob prvem zagonu ali po spremembi `package.json`):

```bash
npm install
```

Zaženemo razvojni strežnik:

```bash
npm run dev
```

Po uspešnem zagonu je aplikacija dostopna na naslovu:

```text
http://localhost:5173
```

Frontend za komunikacijo z backendom uporablja Axios. Povezava je nastavljena v datoteki `frontend/src/services/api.js`:

```javascript
import axios from 'axios'

const api = axios.create({
    baseURL: 'http://localhost:8080/api/stroski',
})

export const proracunApi = axios.create({
    baseURL: 'http://localhost:8080/api/proracuni',
})

export default api
```

**Opomba o CORS:** Backend sprejema zahteve samo z naslova `http://localhost:5173` (nastavljeno v `StrosekController` in `ProracunController` z `@CrossOrigin`). Če frontend teče na drugih vratih, jih je treba tam ustrezno popraviti.

**Pomembno:** Podatkovna baza, backend in frontend morajo biti hkrati zagnani, da aplikacija deluje v celoti.

### Pogoste težave

| Težava | Rešitev |
|---|---|
| Backend se ne poveže z bazo | Preverimo, ali Docker vsebnik teče (`docker compose ps`) in ali je `DB_PASSWORD` enak v `.env` in v okoljski spremenljivki backenda. |
| Vrata 5433, 8080 ali 5173 so zasedena | Ustavimo program, ki jih uporablja, ali zamenjamo vrata v konfiguraciji. |
| Frontend ne prikaže podatkov | Preverimo, ali backend teče na `http://localhost:8080` in ali frontend teče na vratih 5173. |
| Po spremembi gesla v `.env` povezava ne deluje | Geslo se v bazi nastavi ob prvem zagonu. Če ga spremenimo pozneje, je treba volume izbrisati z `docker compose down -v` (izgubimo vse podatke). |

## Funkcionalnosti aplikacije

Aplikacija omogoča:

- dodajanje novih stroškov,
- pregled vseh shranjenih stroškov,
- urejanje obstoječih stroškov,
- brisanje stroškov,
- prikaz skupnega zneska vseh stroškov,
- prikaz števila zabeleženih stroškov,
- analizo stroškov v izbranem časovnem obdobju,
- filtriranje analize po kategoriji,
- prikaz skupne porabe za izbrano obdobje,
- pregled porabe po kategorijah (vsota, število stroškov in delež v %),
- pregled porabe po mesecih v izbranem obdobju (tudi meseci brez stroškov),
- primerjavo porabe po kategorijah med dvema mesecema (razlika v € in sprememba v %).

Pri vnosu stroška uporabnik določi opis, znesek, kategorijo in datum.

Na voljo so naslednje kategorije:
- Hrana
- Prevoz
- Stanovanje
- Prosti čas
- Zdravje
- Drugo

Zneski so prikazani v evrih (EUR).

## API-endpointi

Backend omogoča REST API za upravljanje stroškov.

Osnovni naslov API-ja:

```text
http://localhost:8080/api/stroski
```

| HTTP metoda | Endpoint | Opis |
|---|---|---|
| GET | `/api/stroski` | Pridobi vse stroške. |
| GET | `/api/stroski/{id}` | Pridobi strošek z izbranim ID-jem. Če ne obstaja, vrne 404. |
| POST | `/api/stroski` | Ustvari nov strošek. ID se določi samodejno. |
| PUT | `/api/stroski/{id}` | Posodobi obstoječi strošek. Če ne obstaja, vrne 404. |
| DELETE | `/api/stroski/{id}` | Izbriše strošek. Če ne obstaja, vrne 404. |
| GET | `/api/stroski/analiza` | Izvede analizo stroškov za izbrano obdobje. |
| GET | `/api/stroski/izvoz/pdf` | Vrne poročilo o stroških v obliki PDF (enaki parametri kot pri analizi). Če v obdobju ni stroškov, vrne 400. |

Proračuni (osnovni naslov `http://localhost:8080/api/proracuni`):

| HTTP metoda | Endpoint | Opis |
|---|---|---|
| GET | `/api/proracuni` | Pridobi vse proračune skupaj s porabo, odstotkom porabe in opozorilom. |
| POST | `/api/proracuni` | Ustvari nov proračun. Ob neveljavnih podatkih ali prekrivanju obdobij vrne 400. |
| PUT | `/api/proracuni/{id}` | Posodobi obstoječi proračun. Ob neveljavnih podatkih vrne 400. |
| DELETE | `/api/proracuni/{id}` | Izbriše proračun. Če ne obstaja, vrne 404. |

Nasveti finančnega svetovalca – PU-08 (osnovni naslov `http://localhost:8080/api/nasveti`):

| HTTP metoda | Endpoint | Opis |
|---|---|---|
| GET | `/api/nasveti/moji` | Prijavljeni uporabnik pridobi svoje nasvete (od najnovejšega naprej). |
| GET | `/api/nasveti/stranke/{uporabnikId}` | Svetovalec pridobi nasvete svoje stranke. Če uporabnik ni njegova stranka, vrne 403. |
| POST | `/api/nasveti/stranke/{uporabnikId}` | Svetovalec doda nasvet stranki (`{"vsebina": "...", "pomembnost": "NIZKA/SREDNJA/VISOKA"}`). Ob praznem nasvetu ali neveljavni pomembnosti vrne 400. |
| DELETE | `/api/nasveti/{id}` | Svetovalec izbriše svoj nasvet. Če nasvet ne obstaja ali ni njegov, vrne 404. |

Statistika porabe – Scrum v1 (osnovni naslov `http://localhost:8080/api/statistika`):

| HTTP metoda | Endpoint | Opis |
|---|---|---|
| GET | `/api/statistika/kategorije?od=&do=` | Poraba po kategorijah v obdobju: vsota, število stroškov in delež v %. Urejeno od največje porabe. |
| GET | `/api/statistika/meseci?od=&do=` | Skupna poraba za vsak mesec v obdobju, tudi 0 za mesece brez stroškov. |
| GET | `/api/statistika/primerjava?prviMesec=&drugiMesec=` | Poraba po kategorijah v obeh mesecih, razlika v € in sprememba v %. |


### Primer JSON podatkov za dodajanje stroška

```json
{
  "opis": "Kosilo",
  "znesek": 8.90,
  "kategorija": "Hrana",
  "datum": "2026-11-03"
}
```

### Analiza stroškov

```text
GET /api/stroski/analiza?od=2026-11-01&do=2026-11-30&kategorija=Hrana
```

| Parameter | Obvezen | Opis |
|---|---|---|
| `od` | da | začetni datum v obliki `YYYY-MM-DD` |
| `do` | da | končni datum v obliki `YYYY-MM-DD` |
| `kategorija` | ne | kategorija stroška; če ni podana, je prazna ali je `Vse kategorije`, se analiza izvede brez filtriranja po kategoriji |

Odgovor vsebuje seznam stroškov v obdobju in njihovo vsoto:

```json
{
  "stroski": [ { "id": 1, "opis": "Kosilo", "znesek": 8.90, "kategorija": "Hrana", "datum": "2026-11-03" } ],
  "skupaj": 8.90
}
```

Če je začetni datum (`od`) za končnim (`do`), API vrne napako 400 z opisom »Začetni datum ne sme biti za končnim datumom«.

Za pregled in testiranje API-ja lahko uporabimo Swagger UI ali Postman (zbirka je v mapi `postman/`).

### Statistika porabe

Vsi trije endpointi vrnejo podatke samo za prijavljenega uporabnika. Neprijavljen uporabnik dobi napako 401, finančni svetovalec pa 403.

| Parameter | Endpoint | Obvezen | Opis |
|---|---|---|---|
| `od` | `kategorije`, `meseci` | da | začetni datum v obliki `YYYY-MM-DD` |
| `do` | `kategorije`, `meseci` | da | končni datum v obliki `YYYY-MM-DD` |
| `prviMesec` | `primerjava` | da | prvi mesec v obliki `YYYY-MM` |
| `drugiMesec` | `primerjava` | da | drugi mesec v obliki `YYYY-MM` |

**Poraba po kategorijah**

```text
GET /api/statistika/kategorije?od=2026-11-01&do=2026-12-31
```

```json
[
  { "kategorija": "Hrana", "skupaj": 120.50, "steviloStroskov": 4, "delez": 60.25 },
  { "kategorija": "Prevoz", "skupaj": 79.50, "steviloStroskov": 2, "delez": 39.75 }
]
```

**Poraba po mesecih**

```text
GET /api/statistika/meseci?od=2026-10-01&do=2026-12-31
```

```json
[
  { "mesec": "2026-10", "skupaj": 0 },
  { "mesec": "2026-11", "skupaj": 80.00 },
  { "mesec": "2026-12", "skupaj": 120.00 }
]
```

**Primerjava dveh mesecev**

```text
GET /api/statistika/primerjava?prviMesec=2026-11&drugiMesec=2026-12
```

```json
[
  { "kategorija": "Hrana", "porabaPrviMesec": 50.00, "porabaDrugiMesec": 80.00, "razlika": 30.00, "spremembaOdstotek": 60.00 },
  { "kategorija": "Zabava", "porabaPrviMesec": 0, "porabaDrugiMesec": 25.00, "razlika": 25.00, "spremembaOdstotek": null }
]
```

Razlika je poraba v drugem mesecu minus poraba v prvem mesecu. Če je poraba v prvem mesecu 0 €, je `spremembaOdstotek` enak `null`, v aplikaciji pa je prikazan kot »–«. Stroški brez kategorije so združeni pod »Brez kategorije«.

Možne napake:

| Status | Kdaj |
|---|---|
| 400 | manjka parameter, napačna oblika datuma ali meseca, začetni datum je za končnim |
| 401 | uporabnik ni prijavljen |
| 403 | prijavljen je finančni svetovalec |

Za obdobje brez stroškov endpointi vrnejo 200 in prazen seznam (pri `meseci` vse mesece z 0). Primeri klicev za Postman so v mapi `postman/collections/N4`.

## Navodila za razvijalce

Projekt uporablja Git in GitHub za upravljanje izvorne kode ter sodelovanje med razvijalci.

GitHub repozitorij: https://github.com/TimKovacic/moji-stroski

### Osnovni potek dela

Delamo neposredno na veji `main`.

1. Prenesemo najnovejšo različico projekta:

```bash
git checkout main
git pull origin main
```

2. Preverimo spremembe:

```bash
git status
```

3. Dodamo spremembe:

```bash
git add .
```

4. Ustvarimo commit z opisnim sporočilom:

```bash
git commit -m "Opis sprememb"
```

5. Pošljemo spremembe na GitHub:

```bash
git push origin main
```

Pred pošiljanjem preverimo, ali aplikacija deluje pravilno. Če je `git push` zavrnjen, ker je na GitHubu novejša različica, najprej ponovimo `git pull origin main`, po potrebi rešimo konflikte in nato znova zaženemo `git push origin main`.

### Pomembno pri sodelovanju

- Vsak razvijalec mora imeti na svojem računalniku nameščene potrebne tehnologije in svojo lokalno podatkovno bazo.
- Datoteka `database/.env` vsebuje geslo za podatkovno bazo in se ne sme dodajati v Git. V repozitoriju je shranjena samo vzorčna datoteka `.env.example`.
- Nove vnose poimenujemo opisno, na primer `dodaj-filter-kategorij` ali `popravi-izracun-vsote`.

## Standardi kodiranja

Pri razvoju projekta upoštevamo naslednje standarde:

### Java
- Uporabljamo opisna imena razredov, metod in spremenljivk.
- Imena razredov zapisujemo v PascalCase, na primer `StrosekController`.
- Imena metod in spremenljivk zapisujemo v camelCase.
- Razrede in metode organiziramo pregledno.
- Uporabljamo ustrezne podatkovne tipe, na primer `BigDecimal` za denarne zneske in `LocalDate` za datume.
- Kodo razdelimo na ustrezne razrede glede na njihovo odgovornost (entiteta, repozitorij, kontroler).

### JavaScript in React
- Uporabljamo funkcijske React komponente.
- Imena React komponent zapisujemo v PascalCase.
- Imena spremenljivk in funkcij zapisujemo v camelCase.
- Za komunikacijo z backendom uporabljamo Axios prek datoteke `services/api.js`.
- Uporabljamo dosledno oblikovanje kode in preverjanje z ESLint (`npm run lint`).

### Splošna pravila
- Koda mora biti berljiva in razumljiva.
- Imena datotek, razredov, metod in spremenljivk naj bodo smiselna.
- Spremembe naj bodo razdeljene v manjše, opisne commite.
- Gesel, ključev in drugih občutljivih podatkov ne objavljamo v GitHub repozitoriju.
- Pred oddajo sprememb preverimo delovanje aplikacije.

## Testiranje

Dodana je nova mapa **`testiranje/`** s poročilom o testiranju ter **unit testi za zaledje**.

- Poročilo o testiranju: [testiranje/porocilo_testiranja.md](testiranje/porocilo_testiranja.md)
- Unit testi (JUnit 5 in Mockito, brez podatkovne baze):

| Mapa | Testni razred | Funkcionalnost | Odgovorni član |
|---|---|---|---|
| `backend/src/test/java/si/student/backend/services/` | `PrijavaServiceTest` | registracija in prijava | Tim Kovačič |
| `backend/src/test/java/si/student/backend/services/` | `ProracunServiceTest` | proračuni po kategorijah | Tim Kovačič |
| `backend/src/test/java/si/student/backend/controller/` | `StrosekControllerTest` | povezava stroškov z uporabnikom | Luka Poprask |
| `backend/src/test/java/si/student/backend/controller/` | `StrosekControllerPdfTest` | izvoz poročila v PDF | Luka Poprask |
| `backend/src/test/java/si/student/backend/services/` | `NasvetServiceTest` | nasveti finančnega svetovalca (PU-08) | Klemen Kovač |

Zagon vseh unit testov (v mapi `backend`, podatkovna baza ni potrebna):

*Windows (PowerShell):*

```powershell
.\mvnw.cmd test "-Dtest=*ServiceTest,*ControllerTest,*ControllerPdfTest"
```

*macOS / Linux:*

```bash
./mvnw test '-Dtest=*ServiceTest,*ControllerTest,*ControllerPdfTest'
```

Zagon samo enega testnega razreda, npr. `NasvetServiceTest`:

```bash
./mvnw test -Dtest=NasvetServiceTest
```

Ukaz `./mvnw test` brez parametrov zažene tudi `BackendApplicationTests`, ki zažene celotno aplikacijo, zato mora pri tem teči podatkovna baza in biti nastavljen `DB_PASSWORD`.



## Diagram primerov uporabe
![Diagram primerov uporabe](DPU/DPU.png)

# Podrobni opisi neimplementiranih primerov uporabe

V tem dokumentu so podrobno opisani primeri uporabe, ki v trenutni različici aplikacije Moji stroški še niso implementirani, so pa predvideni v prihodnji, načrtovani različici.

---

## Primer uporabe: Iskanje stroškov Po Nazivu

**ID:** PU-05

**Cilj:** Uporabnik želi hitro najti določen strošek ali skupino stroškov glede na ime stroška, ne da bi ročno pregledoval celoten seznam.

**Akterji:** Uporabnik

**Predpogoji:** 
- Uporabnik je v aplikaciji in ima dostop do pregleda stroškov.
- V sistemu obstaja vsaj en zabeležen strošek (sicer iskanje vrne prazen rezultat).

**Stanje sistema po PU:** Stanje sistema se ne spremeni. Iskanje je le poizvedba in ne spreminja podatkov v bazi.

**Scenarij:**
1. Uporabnik odpre pregled stroškov.
2. Uporabnik posreduje iskalni niz (del opisa stroška).
3. Sistem preveri, ali je iskalni niz neprazen.
4. Sistem poišče vse stroške, katerih opis vsebuje iskalni niz.
5. Sistem uporabniku prikaže seznam najdenih stroškov z ustreznimi podatki (opis, znesek, kategorija, datum).

**Alternativni tokovi:**
- **2a. Uporabnik med tipkanjem spreminja iskalni niz:** Sistem sproti posodablja rezultate (iskanje v živo).
- **3a. Iskalni niz je prazen:** Sistem prikaže celoten seznam stroškov (brez filtriranja).
- **4a. Noben strošek ne ustreza iskalnemu nizu:** Sistem prikaže obvestilo, da ni najdenih stroškov, in uporabniku omogoči nov poskus iskanja.

**Izjeme:**
- **Napaka pri pridobivanju podatkov:** Če sistem ne more dostopati do baze podatkov, uporabniku prikaže sporočilo "Iskanje trenutno ni mogoče. Poskusite znova pozneje." in ne prikaže nepopolnega seznama.

---

## Primer uporabe: Nastavi proračun po kategoriji

**ID:** PU-06

**Cilj:** Uporabnik želi za izbrano kategorijo stroškov določiti najvišji dovoljeni znesek porabe. S tem želi spremljati porabo v posamezni kategoriji in preprečiti, da bi presegel načrtovani proračun.

**Akterji:** Uporabnik

**Predpogoji:** 
- Uporabnik je v aplikaciji in ima dostop do pregleda stroškov.
- V aplikaciji so na voljo kategorije stroškov.
- Uporabnik pozna znesek proračuna, ki ga želi določiti za izbrano kategorijo.

**Stanje sistema po PU:**  Stanje sistema se spremeni, saj sistem shrani nov proračun za izbrano kategorijo oziroma posodobi že obstoječi proračun. Podatek o proračunu je nato na voljo za nadaljnje spremljanje porabe.

**Scenarij:** 
- Uporabnik odpre funkcionalnost za nastavljanje proračuna po kategorijah.
- Sistem uporabniku prikaže seznam razpoložljivih kategorij stroškov.
- Uporabnik izbere kategorijo, za katero želi določiti proračun.
- Uporabnik vnese najvišji dovoljeni znesek porabe za izbrano kategorijo.
- Uporabnik potrdi vnos proračuna.
- Sistem preveri pravilnost vnesenih podatkov.
- Sistem shrani proračun za izbrano kategorijo.
- Sistem uporabniku prikaže obvestilo o uspešno nastavljenem proračunu.

**Alternativni tokovi:**
- **2a. Sistem ne prikaže nobene razpoložljive kategorije:** Sistem uporabnika obvesti, da trenutno ni na voljo kategorij, za katere bi lahko nastavil proračun.
- **3a. Uporabnik izbere kategorijo, za katero proračun že obstaja:** Sistem prikaže trenutno nastavljen proračun in uporabniku omogoči njegovo spremembo.
- **4a. Uporabnik vnese neveljaven znesek:** Sistem ga opozori na nepravilen vnos in zahteva ponovni vnos.
- **5a. Uporabnik prekliče nastavitev proračuna:** Sistem prekine postopek in ne shrani sprememb.
- **6a. Proračun za izbrano kategorijo je že nastavljen:** Sistem posodobi obstoječi proračun z novo vnesenim zneskom.

**Izjeme:**
- **Napaka pri shranjevanju podatkov:** Če sistem zaradi težav s podatkovno bazo ne more shraniti proračuna, uporabniku prikaže sporočilo »Proračuna trenutno ni mogoče shraniti. Poskusite znova pozneje.« Obstoječi podatki ostanejo nespremenjeni.
- **Neveljaven znesek proračuna:** Če uporabnik vnese znesek, ki ni število ali je enak oziroma manjši od nič, sistem zavrne vnos in uporabniku prikaže ustrezno opozorilo.
---

## Primer uporabe: Izvozi poročilo o stroških

**ID:** PU-07

**Cilj:** Uporabnik dobi dokument, ki opisuje njegovo zgodovino stroškov - t.i. poročilo.

**Akterji:** Uporabnik, sistem

**Predpogoji:**
- Uporabnik je prijavljen
- Uporabnik ima vsaj en strošek shranjen v sistem

**Stanje sistema po PU:** Sistem se ne spremeni. PU naredi izhodno datoteko, ki ne vpliva na sistem sam.

**Scenarij:** 
1. Uporabnik izbere opcijo za izvoz poročila
2. Uporabnik izbere obdobje in vrste stroškov. 
3. Sistem naloži datoteko na uporabnikovo napravo.

**Alternativni tokovi:** 
- **1a. Uporabnik nima nobenih zabeleženih stroškov:** Sistem opozori uporabnika, da tega primera uporabe ne more izvesti zaradi neizpoljenih predpogojev, v tem primeru, ker uporabnik nima še zabeleženih stroškov v aplikaciji.
- **2a. Uporabnik izbere obdobje, ki ne vsebuje podatkov o stroških:** Sistem pred nadaljevanjem opozori uporabnika, da v izbranem časovnem obdobju nima nobenih stroškov in da izbere drugačno obdobje.
- **2b. Uporabnik izbere kategorijo, ki ne vsebuje podatkov o stroških:** Sistem pred nadaljevanjem opozori uporabnika, da v izbrani kategoriji nima nobenih stroškov in da izbere drugačno kategorijo.
- **3a. Poročilo ne doseže uporabnikove naprave:** Sistem sporoči, da naprava/brskalnik ne dopušča/omogoča prenosa datotek iz aplikacije.

**Izjeme:**
**Napaka pri pridobivanju podatkov:** Sistem ne more dostopiti do baze podatkov. Sistem naj ustavi ustvarjanje datoteke in obvesti uporabnika, da je bilo ustvarjanje neuspešno + razlog.
**Napaka pri nalaganju datoteke na napravo:** Sistem ob neuspešnem hranjenju datoteke poskusi še enkrat in sporoči napako uporabniku.

---

## Primer uporabe: Daj nasvet uporabniku

**ID:** PU-08

**Cilj:** Finančni svetovalec po pregledu stroškov uporabnika uporabniku napiše nasvet, ki ga lahko uporabnik vidi na svoji strani. Nasvetov je lahko več na enkrat.

**Akterji:** Finančni svetovalec, uporabnik

**Predpogoji:**
- Uporabnik je prijavljen v aplikacijo
- Uporabnik ima vsaj en strošek zabeležen
- Finančni svetovalec je prijavljen v aplikacijo
- Finančni svetovalec ima med strankami dodanega uporabnika

**Stanje sistema po PU:** Uporabniku se bo na nadzorni plošči pojavil oddelek "nasveti", kjer so zbrani nasveti njegovega finančnega svetovalca.

**Scenarij:** 
1. Finančni svetovalec izbere stranko - uporabnika
2. V pregledu stroškov uporabnika izbere možnost za dodajanje nasveta
3. V obrazcu finančni svetovalec napiše nasvet
4. V obrazcu izbere pomembnost nasveta
5. Finančni svetovalec potrdi nasvet
6. Uporabnik vidi nasvet na svoji strani

**Alternativni tokovi:**
- **1a. Uporabnik ne obstaja več:** Sistem uporabnika izbriše iz seznama strank finančnega svetovalca in pošlje sporočilo, da uporabnik ne obstaja več.
- **3a. Nasvet je prazen:** Sistem opomne finančnega svetovalca, da je polje obvezno za izpolnitev in prepreči nadaljevanje.

**Izjeme:**
**Napaka pri izbiri uporabnika** Poizvedba uporabnikovih podatkov je neuspešna.
**Napaka pri shranjevanju nasveta v bazo:** Ustvarjen nasvet se ne shrani v bazo podatkov in posledično tudi ne prikaže na uporabnikovi strani.


## Razredni diagram

![Razredni diagram](docs/razredni_diagram.png)

Izvorna datoteka diagrama (za urejanje v [draw.io](https://app.diagrams.net)): [`docs/razredni_diagram.drawio`](docs/razredni_diagram.drawio)

Diagram prikazuje celotno načrtovano strukturo backenda: obstoječe funkcionalnosti (stroški, analiza, proračuni, izvoz PDF) in načrtovane funkcionalnosti (**prijava** z dvema vlogama in **nasveti finančnega svetovalca**, PU-08). Razredi so razporejeni po slojih: **kontrolerji** (REST API) → **servisi** (poslovna logika) → **repozitoriji** (dostop do baze) → **entitete** (podatki).

Zaradi prijave so stroški in proračuni vezani na prijavljenega uporabnika: vsak uporabnik vidi samo svoje podatke, finančni svetovalec pa stroške svojih strank. Prijava deluje s sejo (`HttpSession`): `PrijavaController` ob uspešni prijavi v sejo shrani ID osebe, ostali kontrolerji pa prek `PrijavaService` iz seje ugotovijo, kdo je prijavljen in ali ima ustrezno vlogo.

Iskanje stroškov po nazivu (PU-05) je izvedeno na frontendu (filtriranje seznama v `App.jsx`), zato v razrednem diagramu backenda nima svojih metod.

### Uporabljene povezave

| Povezava | Oznaka | Kje je uporabljena |
|---|---|---|
| Enosmerna asociacija | polna črta, odprta puščica | kontroler → servis/repozitorij, kontrolerji → `PrijavaService`, servis → repozitorij, `Nasvet` → `FinancniSvetovalec` (avtor), `Nasvet` → `Pomembnost` |
| Odvisnost | črtkana črta, odprta puščica | `«create»`: `ProracunService` ustvari `ProracunPregled`, `PrijavaController` ustvari `PrijavljenaOseba`; `«use»`: `PrijavaController` sprejme `PrijavaZahteva`, `ProracunPregled` prebere `Proracun`; `Oseba` vrača `Vloga` |
| Dedovanje (generalizacija) | polna črta, prazen trikotnik | `Uporabnik` in `FinancniSvetovalec` dedujeta od abstraktnega razreda `Oseba`; vsi repozitoriji razširjajo vmesnik `JpaRepository<T, ID>` |
| Kompozicija | poln romb pri celoti | `Uporabnik` 1 ◆— 0..* `Strosek`, `Proracun`, `Nasvet` (ne obstajajo brez uporabnika in se izbrišejo skupaj z njim) |
| Agregacija | prazen romb pri celoti | `FinancniSvetovalec` 0..1 ◇— 0..* `Uporabnik` (svetovalec ima stranke, ki obstajajo tudi brez njega) |

### Opis razredov

**Entitete (podatki)**

- **`Oseba`** *(abstraktni razred)* – skupni podatki vseh računov: ime, priimek, e-pošta in geslo (shranjeno zakodirano). Abstraktna metoda `getVloga()` vrne vlogo, po kateri sistem loči navadnega uporabnika od svetovalca. Uporabnik in svetovalec sta shranjena v isti tabeli, zato prijava deluje enako za obe vlogi.
- **`Uporabnik`** – oseba, ki beleži svoje stroške in proračune ter prejema nasvete. Hrani referenco na svojega finančnega svetovalca (ta je lahko `null`). `getVloga()` vrne `UPORABNIK`.
- **`FinancniSvetovalec`** – oseba, ki pregleduje stroške svojih strank in jim piše nasvete. `getVloga()` vrne `SVETOVALEC`.
- **`Vloga`** *(enum)* – `UPORABNIK` ali `SVETOVALEC`.
- **`Strosek`** – en izdatek z opisom, zneskom, kategorijo in datumom, ki pripada enemu uporabniku.
- **`Proracun`** – najvišji dovoljeni znesek porabe uporabnika za izbrano kategorijo v določenem obdobju (PU-06).
- **`Nasvet`** – nasvet, ki ga svetovalec napiše uporabniku (PU-08). Hrani vsebino, pomembnost, čas nastanka, prejemnika (`uporabnik`) in avtorja (`svetovalec`).
- **`Pomembnost`** *(enum)* – stopnje pomembnosti nasveta: `NIZKA`, `SREDNJA`, `VISOKA`.

**Podatkovni objekti (DTO, ne shranjujejo se v bazo)**

- **`ProracunPregled`** – za prikaz na frontendu združi podatke proračuna z izračunano porabo, odstotkom porabe in opozorilom.
- **`PrijavaZahteva`** – e-pošta in geslo, ki ju frontend pošlje ob prijavi.
- **`PrijavljenaOseba`** – podatki o prijavljeni osebi, ki jih backend vrne frontendu (brez gesla). Frontend po polju `vloga` odloči, ali prikaže pogled uporabnika ali svetovalca.

**Repozitoriji (dostop do podatkovne baze)**

- **`JpaRepository<T, ID>`** – vmesnik iz Spring Data JPA z osnovnimi operacijami (`save`, `findById`, `findAll`, `existsById`, `deleteById`). Vsi repozitoriji ga razširjajo, zato jim teh metod ni treba pisati.
- **`StrosekRepository`** – vse poizvedbe so omejene na enega uporabnika (`uporabnikId`): seznam stroškov, stroški v obdobju (in kategoriji) za analizo in izvoz PDF ter `izracunajSkupnoPorabo()` (`@Query`) za izračun porabe proračuna.
- **`ProracunRepository`** – `findByUporabnikId()` vrne proračune uporabnika, metodi `existsBy…` pa preverita, ali se proračun časovno prekriva z drugim proračunom istega uporabnika v isti kategoriji.
- **`NasvetRepository`** – `findByUporabnikIdOrderByDatumUstvarjanjaDesc()` vrne nasvete uporabnika od najnovejšega naprej.
- **`UporabnikRepository`** – `findByEmail()` poišče uporabnika, ki ga svetovalec doda med stranke, `findBySvetovalecId()` pa vrne vse stranke svetovalca.
- **`OsebaRepository`** – `findByEmail()` poišče račun ob prijavi (ne glede na vlogo), `existsByEmail()` pa pri registraciji prepreči podvojeno e-pošto.

**Servisi (poslovna logika)**

- **`PrijavaService`** – logika prijave. `registracija()` s `preveriPodatkeRegistracije()` preveri vnos in prosto e-pošto, geslo zakodira s `PasswordEncoder` in shrani novega uporabnika. `prijava()` poišče osebo po e-pošti in preveri geslo. `pridobiPrijavljenoOsebo()`, `pridobiPrijavljenegaUporabnika()` in `pridobiPrijavljenegaSvetovalca()` iz seje vrnejo prijavljeno osebo ali vržejo napako, če nihče ni prijavljen oziroma ima napačno vlogo. Te metode uporabljajo vsi ostali kontrolerji.
- **`ProracunService`** – logika proračunov za prijavljenega uporabnika. `ustvariProracun()` in `urediProracun()` s `preveriPodatke()` in `preveriPrekrivanje()` preverita vnos, `pridobiLastniProracun()` pa zagotovi, da uporabnik ureja ali briše samo svoj proračun. `izracunajPorabo()`, `izracunajOdstotekPorabe()` in `pridobiOpozorilo()` primerjajo stroške s proračunom, `pridobiPregledProracunov()` pa iz tega sestavi seznam `ProracunPregled`.
- **`NasvetService`** – logika nasvetov (PU-08), narejena po enakem principu kot `ProracunService` (ob napaki vrže `IllegalArgumentException`, ki jo kontroler pretvori v HTTP odgovor). `pridobiStranko()` preveri, da je uporabnik res stranka svetovalca, `dodajStranko()` doda uporabnika med stranke po e-pošti, `pridobiStroskeStranke()` vrne stroške stranke za pregled, `ustvariNasvet()` s `preveriPodatke()` zavrne prazen nasvet ali manjkajočo pomembnost ter nasvet shrani, `pridobiNasveteUporabnika()` pa vrne nasvete za prikaz na uporabnikovi strani.

**Kontrolerji (REST API)**

- **`PrijavaController`** (`/api/prijava`) – registracija, prijava (v sejo shrani ID osebe), odjava (seja se razveljavi) in `trenutnaOseba()`, s katero frontend ob osvežitvi strani preveri, ali je uporabnik še prijavljen.
- **`StrosekController`** (`/api/stroski`) – dodajanje, pregled, urejanje in brisanje stroškov prijavljenega uporabnika, `analizaStroskov()` in `izvoziPdf()` (PU-07). `pridobiLastniStrosek()` prepreči dostop do tujih stroškov.
- **`ProracunController`** (`/api/proracuni`) – upravljanje proračunov prijavljenega uporabnika. Klice posreduje razredu `ProracunService`.
- **`NasvetController`** (`/api/nasveti`) – za svetovalca: seznam strank, dodajanje stranke, pregled stroškov stranke, dodajanje in brisanje nasveta; za uporabnika: `mojiNasveti()`. Prijavljeno osebo in njeno vlogo dobi prek `PrijavaService`.
- **`BackendApplication`** – vstopna točka aplikacije. Metoda `main()` zažene Spring Boot, ki samodejno ustvari in poveže vse kontrolerje, servise in repozitorije.