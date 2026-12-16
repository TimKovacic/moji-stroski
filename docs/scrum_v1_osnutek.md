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
lestvico: Fibonaccijeva števila (1, 2, 3, 5, 8, 13) kot story points.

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
Še bomo dokončali skupaj

## 6. GitHub Issues in odgovorni člani
še bo na koncu

## 7. Podrobnosti implementacije
Naredi Klemen - spada pod točko N9