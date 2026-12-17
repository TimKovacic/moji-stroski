# Scrum v1 – Statistične analize porabe

**Skupina:** Tim Kovačič, Luka Poprask, Klemen Kovač

## 1. Izbrana uporabniška zgodba

**Kot** uporabnik **želim** pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, **da** lahko prepoznam svoje finančne navade.

**Izhodišče v aplikaciji:** `GET /api/stroski/analiza` že vrne seznam stroškov in njihovo vsoto za izbrano obdobje in kategorijo. Nova zgodba to razširi na razčlenitev po kategorijah in mesecih ter na primerjavo. Sprememb podatkovne baze ni, ker se vse izračuna iz obstoječih stroškov (`opis`, `znesek`, `kategorija`, `datum`, `uporabnik`).

## 2. Sprejemni kriteriji (osnutek, pregledajte jih in popravite)

**AC-01 – Poraba po kategorijah**
- **Given:** Prijavljeni uporabnik ima evidentirane stroške v več kategorijah.
- **When:** Izbere začetni in končni datum ter odpre pregled po kategorijah.
- **Then:** Aplikacija za vsako kategorijo prikaže skupno porabo, število stroškov in delež v odstotkih glede na skupno porabo v obdobju. Kategorije so razvrščene od največje do najmanjše porabe.

**AC-02 – Poraba po mesecih**
- **Given:** Uporabnik ima stroške v več mesecih.
- **When:** Izbere obdobje in odpre pregled po mesecih.
- **Then:** Aplikacija prikaže skupno porabo za vsak mesec v obdobju. Meseci brez stroškov so prikazani z vrednostjo 0 €.

**AC-03 – Primerjava dveh mesecev**
- **Given:** Uporabnik ima stroške vsaj v enem od dveh mesecev, ki ju želi primerjati.
- **When:** Izbere dva meseca in zahteva primerjavo.
- **Then:** Aplikacija za vsako kategorijo prikaže porabo v obeh mesecih, razliko v evrih in spremembo v odstotkih. Če je poraba v prvem mesecu 0 €, se sprememba v odstotkih ne izračuna in je prikazana kot »–«.

**AC-04 – Obdobje brez stroškov**
- **Given:** Uporabnik v izbranem obdobju nima stroškov.
- **When:** Zahteva katerokoli statistiko.
- **Then:** Aplikacija prikaže sporočilo »Za izbrano obdobje ni stroškov« in ne javi napake.

**AC-05 – Neveljaven vnos**
- **Given:** Uporabnik je na strani s statistiko.
- **When:** Ne izbere datumov ali je začetni datum poznejši od končnega.
- **Then:** Aplikacija statistike ne izračuna in prikaže ustrezno sporočilo o napaki.

**AC-06 – Samo lastni podatki**
- **Given:** V bazi so stroški več uporabnikov.
- **When:** Prijavljeni uporabnik zahteva statistiko.
- **Then:** V izračun so vključeni samo njegovi stroški. Neprijavljen uporabnik dobi napako 401 in podatkov ne vidi.

## 3. Razdelitev na naloge

Povsod velja: ocena (poker) in odgovorni član se vpišeta po izvedenem pokru.

| ID | Naloga | Kdaj je končana (merljivo) | Odvisnost |
|---|---|---|---|
| N1 | **Backend:** `StatistikaService` – poraba po kategorijah (vsota, število, delež v %) | metoda vrne seznam, urejen padajoče po porabi; delež je zaokrožen na 2 decimalki; za prazno obdobje vrne prazen seznam | – |
| N2 | **Backend:** poraba po mesecih v `StatistikaService` | vrne vrednost za vsak mesec v obdobju, tudi 0 € za mesece brez stroškov | – |
| N3 | **Backend:** primerjava dveh mesecev po kategorijah | vrne porabo v obeh mesecih, razliko in % spremembo; pri osnovi 0 € je % enak `null` | N1 |
| N4 | **Backend:** `StatistikaController` s tremi endpointi (npr. `/api/statistika/kategorije`, `/meseci`, `/primerjava`), preverjanje vnosa in prijave | 400 pri napačnih datumih, 401 brez prijave, 200 z JSON pri veljavnem klicu; preizkušeno v Postmanu | N1, N2, N3 |
| N5 | **Backend:** unit testi za `StatistikaService` | vsaj 4 testi, pozitivni in negativni, vsi uspešni | N1, N2, N3 |
| N6 | **Frontend:** nov zavihek »Statistika« z izbiro obdobja in klici API v `api.js` | zavihek je viden prijavljenemu uporabniku, izbira datumov deluje, napake se prikažejo | N4 |
| N7 | **Frontend:** prikaz po kategorijah v tabeli (brez grafov) | prikazani so podatki iz AC-01 | N6 |
| N8 | **Frontend:** prikaz po mesecih in primerjava dveh mesecev | prikazani so podatki iz AC-02 in AC-03 | N6 |
| N9 | **Dokumentacija:** novi endpointi v README, dopolnitev `docs/scrum_v1.md` | v README je opisan vsak endpoint s parametri in primerom odgovora | N4 |

## 4. Planning poker

**Navodila:**
1. Določite lestvico, npr. Fibonaccijeva števila (1, 2, 3, 5, 8, 13) kot story points.
2. Za vsako nalogo vsak član **skrivaj** izbere oceno.
3. Vsi hkrati pokažete ocene.
4. Če se ocene razlikujejo, najvišji in najnižji pojasnita svoj razlog, nato glasujete znova.
5. Ponavljate, dokler se ne uskladite. Končno oceno vpišite v zadnji stolpec.

Ocene so zapisane v vrstnem redu Tim / Luka / Klemen.

| ID | 1. krog | 2. krog | Končna ocena (story points) |
|---|---|---|---|
| N1 | 5 / 3 / 3 | 5 / 3 / 3 | 3 |
| N2 | 3 / 1 / 3 | 3 / 3 / 3 | 3 |
| N3 | 3 / 3 / 5 | 3 / 3 / 5 | 3 |
| N4 | 3 / 5 / 3 | 3 / 3 / 3 | 3 |
| N5 | 3 / 2 / 3 | 3 / 2 / 3 | 3 |
| N6 | 2 / 5 / 3 | 2 / 3 / 3 | 3 |
| N7 | 5 / 1 / 2 | 3 / 3 / 3 | 3 |
| N8 | 5 / 2 / 5 | 5 / 5 / 5 | 5 |
| N9 | 1 / 2 / 1 | 1 / 2 / 1 | 1 |

Po 1. krogu smo pri N7 razčistili obseg (prikaz brez grafov) in pri N2, N4 in N8 uskladila ocene. Pri N1, N3, N5, N6 in N9 se ocene razlikujejo za en korak lestvice; za končno oceno je vzeta večinska vrednost (mediana).

**Skupaj:** 27 story points

## 5. Ocena specifikacije po okvirju EPIC

Ocenjevali smo specifikacijo zgodbe »Statistične analize porabe« (razdelki 1–3 in 7).
Izbrani dimenziji: **Expressive (E)** in **Precise (P)**.
Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti se strinjam niti se ne strinjam, 4 – strinjam se, 5 – popolnoma se strinjam.
Ocenjevanje je bilo izvedeno ročno: _ (opišite postopek, npr. vsak član je ocenil sam, nato smo se uskladili).

### Expressive (E) – jasnost in nedvoumnost

| ID | Praksa | Ocena | Utemeljitev |
|---|---|---|---|
| **E1** | **Unambiguous (nedvoumnost)** | | |
| E1.1 | Explicit Clarification-Seeking | 2 | V poročilu scrum-a nismo bili zelo specifični glede dogajanja na sestanku in dogovorov. |
| E1.2 | Quantified / Measurable Requirements | 4 | Večina AC-jev JE merljiva, ne pa vsi. Primer je AC-05: "ustrezno sporočilo" |
| E1.3 | Bounded Vocabulary & Enumerated Definitions | 5 | `README.md` vsebuje besednjak s pojmi. |
| E1.4 | Normative & Structural Consistency | 5 | AC so konsistentno strukturirani.  |
| E1.5 | Explicit Scope & Verification Boundaries | 3 | User story ni bil dovolj ekspliciten - vprašanje o grafih ipd. |
| **E2** | **Singular (posamičnost)** | | |
| E2.1 | Atomic Functional & Behavioral Statements | 3 | AC opisujejo več stvari hkrati, lahko bi bili še bolj atomarni. |
| E2.2 | Singular Architecture & Design Facts | 5 | Arhitektura je konsistentna čez projekt. |
| E2.3 | Isolated Risk, Assumption, Edge-Case & Constraint Entries | 4 | Soočanje z robnimi primeri je enotno, a bi lahko bilo bolj sistematično. Npr.: razdelek v poročilih. |
| E2.4 | Singular Definitional, Scenario & Relational Statements | 3 | Neenakomerno opisovanje relacij in scenarijev. |
| E2.5 | Singular Security & Privacy Properties | 2 | Ni veliko mišljenega na področju varnosti, priporočen vpogled. |
| **E3** | **Verifiable (preverljivost)** | | |
| E3.1 | Verification Criteria & Measurable Outcomes | 4 | AC imajo preverljive ampak ne vedno merljive definicije pripravljenosti (definition of ready) |
| E3.2 | Verification Scenarios & Validation Methods | 1 | Testi so izbrani in implementirani po občutku. "Vsaj 4 testi" ne opisuje katerih ali kakšnih. |
| E3.3 | Comprehensive Verification Coverage | 3 | Nekateri testi ne pokrivajo tako backenda kot frontenda. |
| E3.4 | Verification Completion & Readiness | 5 | Dosledno dokumentiranje razvoja, zaprti issues in pretok skozi TO-DO - DOING - DONE tabelo |

**Povprečje E1:** 3,8 **Povprečje E2:** 3,4 **Povprečje E3:** 3,25 **Skupaj E:** 3,5

### Precise (P) – natančnost in popolnost

| ID | Praksa | Ocena | Utemeljitev |
|---|---|---|---|
| **P1** | **Dependency Control (nadzor odvisnosti)** | | |
| P1.1 | Declared Assumptions & Dependencies | 4 | Predpostavke so, ampak niso vse merljive ali specifične. |
| P1.2 | Explicit Constraint & Scope Boundaries | 3 | Omejitve niso eksplicitne, lahko bi bile bolj. |
| P1.3 | Requirement/Task-Level Dependency & Risk Traceability | 3 | Odvisnosti so dokumentirane, tveganja pa ne. |
| P1.4 | Dependency Verification & Failure-Mode Handling | 2 | Dokumentacije ne obravnava napake tipa `500`. |
| **P2** | **Complete (popolnost)** | | |
| P2.1 | Functional and User Requirement Coverage | 5 | AC pokrivajo vse, kar opisuje user story. |
| P2.2 | Exceptional Behavior & Scope Definition | 4 | Definirane omejitve, a ne vse. |
| P2.3 | Technical, Operational & Quality Constraints | 1 | Nefunkcionalne omejitve niso obravnavane. |
| P2.4 | Dependency & Delivery Planning | 5 | Planiranje je dokumentirano. |
| P2.5 | Specification Completeness Management | 4 | User story implementacija je dokončna. EPIC bi lahko bil obširnejši. |

**Povprečje P1:** 3 **Povprečje P2:** 3,8 **Skupaj P:** 3,4

### Povzetek ocene

- **Najmočnejše prakse:** E1 in P2
- **Najšibkejše prakse:** P1
- **Predlagane izboljšave specifikacije:** Nadzor odvisnosti, specifikacije testov in tveganja.

## 6. GitHub Issues in odgovorni člani

GitHub Project: **Moji stroški – Scrum v1 (statistika)** (stolpci Todo, Doing, Done).

| ID | Issue | Odgovoren | Ocena (SP) |
|---|---|---|---|
| N1 | [#13 – Poraba po kategorijah](https://github.com/TimKovacic/moji-stroski/issues/13) | Tim Kovačič | 3 |
| N2 | [#14 – Poraba po mesecih](https://github.com/TimKovacic/moji-stroski/issues/14) | Tim Kovačič | 3 |
| N3 | [#15 – Primerjava dveh mesecev](https://github.com/TimKovacic/moji-stroski/issues/15) | Tim Kovačič | 3 |
| N4 | [#16 – StatistikaController](https://github.com/TimKovacic/moji-stroski/issues/16) | Luka Poprask | 3 |
| N5 | [#17 – Unit testi za StatistikaService](https://github.com/TimKovacic/moji-stroski/issues/17) | Luka Poprask | 3 |
| N6 | [#18 – Zavihek »Statistika«](https://github.com/TimKovacic/moji-stroski/issues/18) | Luka Poprask | 3 |
| N7 | [#19 – Prikaz po kategorijah](https://github.com/TimKovacic/moji-stroski/issues/19) | Klemen Kovač | 3 |
| N8 | [#20 – Prikaz po mesecih in primerjava](https://github.com/TimKovacic/moji-stroski/issues/20) | Klemen Kovač | 5 |
| N9 | [#21 – Dokumentacija](https://github.com/TimKovacic/moji-stroski/issues/21) | Klemen Kovač | 1 |

**Skupaj po članih:** Tim Kovačič 9 SP, Luka Poprask 9 SP, Klemen Kovač 9 SP.

## 7. Podrobnosti implementacije

### N1–N3: `StatistikaService` (backend)

**Datoteke** (paket `backend/src/main/java/si/student/backend/services/`):
- `StatistikaService.java` – poslovna logika
- `KategorijaStatistika.java` – rezultat N1 (kategorija, skupaj, število stroškov, delež v %)
- `MesecStatistika.java` – rezultat N2 (mesec, skupaj)
- `PrimerjavaKategorije.java` – rezultat N3 (kategorija, poraba v obeh mesecih, razlika, sprememba v %)

**Podatki:** vsi izračuni uporabljajo obstoječo metodo `StrosekRepository.findByUporabnikAndDatumBetween(uporabnik, od, doDatuma)`. Spremembe podatkovne baze niso potrebne, upoštevani so samo stroški podanega uporabnika.

**Metode:**

| Metoda | Naloga | Pravila izračuna |
|---|---|---|
| `poraboPoKategorijah(uporabnik, od, doDatuma)` | N1 | seštevek zneskov po kategorijah; delež = vsota kategorije / skupna poraba × 100, zaokroženo na 2 decimalki (HALF_UP); urejeno padajoče po porabi, pri enaki porabi po abecedi; prazno obdobje vrne prazen seznam; pri skupni porabi 0 € je delež 0,00 |
| `poraboPoMesecih(uporabnik, od, doDatuma)` | N2 | vsi meseci od meseca začetnega do meseca končnega datuma, tudi tisti brez stroškov (0 €); urejeno naraščajoče |
| `primerjajMeseca(uporabnik, prviMesec, drugiMesec)` | N3 | združene kategorije iz obeh mesecev (po abecedi); razlika = drugi mesec minus prvi; sprememba v % = razlika / poraba v prvem mesecu × 100 (2 decimalki), pri 0 € v prvem mesecu je `null` |

**Odločitve:**
- Stroški brez kategorije se združijo pod oznako »Brez kategorije«.
- Stroški brez zneska se preskočijo.
- Neveljaven vnos (manjkajoč datum, začetni datum za končnim, manjkajoč mesec) sproži `IllegalArgumentException`. Preslikavo v HTTP 400 naredi kontroler (N4), enako kot pri proračunih.

**Preverjanje:** logiko smo preverili na testnih podatkih (zaokroževanje, prazno obdobje, meseci brez stroškov, meja meseca, tuji stroški).




### N7–N8: prikaz statistike (frontend)

**Datoteke** (`frontend/src/pages/`):
- `StatistikaKategorije.jsx` – tabela porabe po kategorijah (N7)
- `MesecnaStatistika.jsx` – tabela porabe po mesecih (N8)
- `PrimerjavaMesecev.jsx` – tabela primerjave dveh mesecev (N8)
- `statistikaFormat.js` – skupne funkcije za prikaz zneskov (`12,50 €`), odstotkov (`25,00 %`) in imen mesecev (`november 2026`)

Komponente dobijo podatke od strani `Statistika.jsx` (N6) in same ne kličejo API-ja.

**Odločitve:**
- Prikaz je v tabelah, brez knjižnic za grafe.
- Pri primerjavi je povečanje porabe označeno rdeče, zmanjšanje zeleno; pri porabi 0 € v prvem mesecu je sprememba prikazana kot »–«.
- Pod tabelo kategorij je prikazana skupna poraba v obdobju.

### N9: dokumentacija

V README so dodani novi endpointi s parametri, primeri odgovorov in napakami, nove funkcionalnosti, posodobljena struktura projekta in povezava na ta dokument.
