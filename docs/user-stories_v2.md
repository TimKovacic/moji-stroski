## Registracija, prijava in odjava uporabnika

**Odgovorni član:** Tim Kovačič

**Ocenjena zahtevnost:** Srednja

**Uporabniška zgodba:**

Kot nov ali obstoječ uporabnik se želim registrirati, prijaviti v aplikacijo in se odjaviti, da lahko dostopam do svojih funkcionalnosti aplikacije Moji stroški prek osebnega uporabniškega računa.

### Kriteriji sprejemljivosti (Acceptance Criteria)

**AC-01 – Registracija novega uporabnika**

- **Given:** Obiskovalec še nima uporabniškega računa in se nahaja na strani za registracijo.
- **When:** Vnese ime, priimek, veljaven e-poštni naslov in geslo, ki vsebuje vsaj 8 znakov.
- **Then:** Aplikacija ustvari nov uporabniški račun, podatke shrani v podatkovno bazo, geslo shrani v zgoščeni obliki in uporabniku prikaže obvestilo o uspešni registraciji. Po kratkem času ga preusmeri na stran za prijavo.

**AC-02 – Preverjanje podatkov pri registraciji**

- **Given:** Obiskovalec se nahaja na strani za registracijo.
- **When:** Ne izpolni vseh obveznih polj, vnese neveljaven e-poštni naslov, geslo s premalo znaki ali e-poštni naslov, ki je že registriran.
- **Then:** Aplikacija registracije ne izvede in uporabniku prikaže ustrezno sporočilo o napaki.

**AC-03 – Uspešna prijava**

- **Given:** Uporabnik ima že ustvarjen uporabniški račun.
- **When:** Vnese pravilen e-poštni naslov in geslo.
- **Then:** Aplikacija preveri podatke, ustvari prijavno sejo in uporabnika preusmeri v glavni del aplikacije. V glavi aplikacije prikaže njegovo ime in priimek.

**AC-04 – Neuspešna prijava**

- **Given:** Uporabnik se nahaja na strani za prijavo.
- **When:** Vnese napačen e-poštni naslov ali geslo oziroma ne izpolni obveznih polj.
- **Then:** Aplikacija prijave ne izvede in uporabniku prikaže ustrezno sporočilo o napaki.

**AC-05 – Ohranjanje prijavne seje**

- **Given:** Uporabnik je uspešno prijavljen v aplikacijo.
- **When:** Osveži spletno stran.
- **Then:** Aplikacija preveri obstoječo prijavno sejo in uporabnika ohrani prijavljenega, če je seja še veljavna.

**AC-06 – Odjava uporabnika**

- **Given:** Uporabnik je prijavljen v aplikacijo.
- **When:** Klikne gumb »Odjava«.
- **Then:** Aplikacija zaključi prijavno sejo, uporabnika vrne na stran za prijavo in mu onemogoči pridobitev podatkov o trenutno prijavljeni osebi prek seje.

### Tehnične podrobnosti implementacije (Implementation Details)

**Podatkovna baza:**

- Za shranjevanje uporabnikov in finančnih svetovalcev se uporablja tabela `oseba`.
- Uporabljena je strategija dedovanja `SINGLE_TABLE`, zato se različne vrste oseb shranjujejo v isti tabeli.
- Tabela vsebuje podatke: `id`, `ime`, `priimek`, `email`, `geslo` in `vrsta_osebe`.
- Vrednost `vrsta_osebe` določa tip osebe: `UPORABNIK` ali `SVETOVALEC`.
- E-poštni naslov se preveri, da se prepreči registracija več računov z istim naslovom.

**Backend (Spring Boot):**

- `Oseba.java` – abstraktna osnovna entiteta, ki vsebuje skupne podatke osebe.
- `Uporabnik.java` – entiteta, ki predstavlja običajnega uporabnika.
- `FinancniSvetovalec.java` – entiteta, ki predstavlja finančnega svetovalca.
- `Vloga.java` – naštevalni tip, ki določa vlogo osebe (`UPORABNIK` ali `SVETOVALEC`).
- `OsebaRepository.java` – dostop do podatkovne baze ter iskanje oseb po e-poštnem naslovu in preverjanje obstoja računa.
- `PrijavaZahteva.java` – objekt za sprejem podatkov, ki jih uporabnik pošlje pri registraciji oziroma prijavi.
- `PrijavljenaOseba.java` – objekt s podatki trenutno prijavljene osebe, ki ne vsebuje gesla.
- `PrijavaService.java` – poslovna logika za registracijo, validacijo podatkov, preverjanje gesla in prijavo.
- `PrijavaController.java` – API-končne točke za registracijo, prijavo, odjavo in pridobitev trenutno prijavljene osebe.
- `SejaService.java` – upravljanje podatkov prijavljene osebe in preverjanje njene vloge.
- `VarnostnaKonfiguracija.java` – konfiguracija Spring Security, kodiranja gesel in komunikacije med frontendom in backendom.

**Registracija in varnost gesel:**

- Ob registraciji se preveri, ali so vsa obvezna polja izpolnjena.
- Geslo mora vsebovati najmanj 8 znakov.
- E-poštni naslov se pred shranjevanjem pretvori v male črke in odstrani odvečne presledke.
- Preveri se osnovna veljavnost e-poštnega naslova in ali je že uporabljen.
- Geslo se pred shranjevanjem v podatkovno bazo obdela z algoritmom BCrypt.
- Pri javni registraciji se vedno ustvari oseba z vlogo `UPORABNIK`. Vloga finančnega svetovalca se ne izbira prek javnega registracijskega obrazca.

**Prijava in upravljanje seje:**

- Ob prijavi backend poišče osebo glede na e-poštni naslov.
- Vneseno geslo primerja s shranjeno zgoščeno vrednostjo s pomočjo `PasswordEncoder`.
- Ob uspešni prijavi se podatki osebe shranijo v `HttpSession` pod atributom `prijavljenaOseba`.
- Geslo se ne vrača frontendu.
- Končna točka `/api/prijava/trenutna` omogoča preverjanje, ali je uporabnik še prijavljen.
- Ob odjavi se seja zaključi z metodo `session.invalidate()`.

**API-končne točke:**

- `POST /api/prijava/registracija` – registracija novega uporabnika.
- `POST /api/prijava/prijava` – prijava uporabnika.
- `POST /api/prijava/odjava` – odjava uporabnika.
- `GET /api/prijava/trenutna` – pridobitev podatkov trenutno prijavljene osebe.

**Frontend (React):**

- `Prijava.jsx` – komponenta z obrazcem za prijavo in prikazom napak.
- `Registracija.jsx` – komponenta z obrazcem za registracijo, preverjanjem odziva in preusmeritvijo na prijavo.
- `App.jsx` – upravljanje stanja prijavljenega uporabnika, preverjanje obstoječe seje in prikaz ustreznega dela aplikacije.
- `api.js` – konfiguracija Axios povezav z backendom in omogočeno pošiljanje sejnih piškotkov (`withCredentials: true`).
- Po uspešni prijavi se v glavi aplikacije prikažeta ime in priimek uporabnika ter gumb za odjavo.
- Ob osvežitvi strani frontend preveri obstoječo prijavno sejo.
- Ob odjavi se uporabnik vrne na prijavno stran.

**Preverjanje delovanja:**

- Preizkušena je bila uspešna registracija uporabnika in shranjevanje podatkov v podatkovno bazo.
- Preizkušena je bila uspešna prijava registriranega uporabnika.
- Preverjeno je bilo ohranjanje prijave po osvežitvi spletne strani.
- Preizkušena je bila odjava in preverjanje, da po odjavi končna točka za trenutno prijavljeno osebo vrne odgovor `401 Unauthorized`.
- Preizkušena je bila tudi prijava finančnega svetovalca, ustvarjenega neposredno v podatkovni bazi.

**GitHub Issue:** [https://github.com/TimKovacic/moji-stroski/issues/10]



## PU-08 – Nasveti finančnega svetovalca uporabniku

**Odgovorni član:** Klemen Kovač

**Prioriteta:** Srednja

**Ocenjena zahtevnost:** Srednja (5 točk zgodbe)

**Uporabniška zgodba:**

Kot finančni svetovalec želim po pregledu stroškov in proračunov svoje stranke tej stranki napisati nasvet in mu določiti pomembnost, da uporabniku pomagam pri boljšem upravljanju osebnih financ.

Kot uporabnik želim na svoji strani videti vse nasvete, ki mi jih je napisal moj finančni svetovalec, da jih lahko upoštevam pri porabi denarja.

### Kriteriji sprejemljivosti (Acceptance Criteria)

**AC-01 – Uspešno dodajanje nasveta**

- **Given:** Finančni svetovalec je prijavljen in ima uporabnika med svojimi strankami (potrjeno partnerstvo).
- **When:** V pregledu financ stranke vpiše besedilo nasveta (do 1000 znakov), izbere pomembnost (Nizka, Srednja ali Visoka) in klikne »Dodaj nasvet«.
- **Then:** Aplikacija nasvet shrani v podatkovno bazo skupaj z datumom in časom nastanka, prikaže obvestilo »Nasvet je bil uspešno dodan.« in nasvet doda na vrh seznama nasvetov stranke.

**AC-02 – Prikaz nasvetov uporabniku**

- **Given:** Uporabnik je prijavljen in mu je svetovalec napisal vsaj en nasvet.
- **When:** Uporabnik v navigaciji izbere zavihek »Nasveti«.
- **Then:** Aplikacija prikaže vse njegove nasvete od najnovejšega do najstarejšega. Pri vsakem nasvetu je prikazano besedilo, pomembnost (z barvno oznako), ime in priimek svetovalca ter datum in čas nastanka.

**AC-03 – Uporabnik brez nasvetov**

- **Given:** Uporabnik je prijavljen in nima nobenega nasveta.
- **When:** Odpre zavihek »Nasveti«.
- **Then:** Aplikacija prikaže sporočilo »Trenutno nimaš nobenega nasveta.«

**AC-04 – Prazen ali predolg nasvet (scenarij napake)**

- **Given:** Finančni svetovalec je v obrazcu za dodajanje nasveta.
- **When:** Polje za besedilo pusti prazno (ali vpiše samo presledke) oziroma vpiše več kot 1000 znakov in klikne »Dodaj nasvet«.
- **Then:** Aplikacija nasveta ne shrani in prikaže sporočilo »Vsebina nasveta je obvezna.« oziroma »Nasvet je lahko dolg največ 1000 znakov.« Backend v tem primeru vrne `400 Bad Request`.

**AC-05 – Neveljavna pomembnost (scenarij napake)**

- **Given:** Zahteva za nov nasvet je poslana neposredno na API (npr. prek Postmana).
- **When:** Pomembnost manjka ali ni ena izmed vrednosti `NIZKA`, `SREDNJA`, `VISOKA`.
- **Then:** Backend nasveta ne shrani in vrne `400 Bad Request` s sporočilom o napaki.

**AC-06 – Nasvet osebi, ki ni stranka, ali neobstoječemu uporabniku (scenarij napake)**

- **Given:** Finančni svetovalec je prijavljen.
- **When:** Poskusi dodati nasvet uporabniku, ki ni njegova stranka, ali uporabniku, ki ne obstaja več.
- **Then:** Backend nasveta ne shrani in vrne `403 Forbidden` (»Ta uporabnik ni vaša stranka.«) oziroma `404 Not Found` (»Uporabnik ne obstaja več.«).

**AC-07 – Dostop brez ustrezne vloge (scenarij napake)**

- **Given:** Oseba ni prijavljena ali je prijavljena kot navaden uporabnik.
- **When:** Pokliče API za dodajanje nasveta.
- **Then:** Backend vrne `401 Unauthorized` (ni prijavljen) oziroma `403 Forbidden` (ni svetovalec) in nasveta ne shrani.

**AC-08 – Brisanje nasveta**

- **Given:** Finančni svetovalec je stranki že dal nasvet.
- **When:** Pri nasvetu klikne »Izbriši« in potrdi brisanje.
- **Then:** Nasvet se izbriše iz baze in ni več viden ne svetovalcu ne uporabniku. Nasveta, ki ga je napisal drug svetovalec, ni mogoče izbrisati (backend vrne `404 Not Found`).

### Tehnične podrobnosti implementacije (Implementation Details)

**Podatkovna baza:**

- Nova tabela `nasveti` (ustvari jo Hibernate) s stolpci `id`, `vsebina` (do 1000 znakov), `pomembnost`, `datum_ustvarjanja`, `uporabnik_id` (prejemnik) in `svetovalec_id` (avtor).
- Ali je uporabnik stranka svetovalca, se preveri v obstoječi tabeli `partnerstva`.

**Backend (Spring Boot):**

- `Pomembnost.java` – naštevalni tip s stopnjami `NIZKA`, `SREDNJA`, `VISOKA`.
- `Nasvet.java` – entiteta nasveta (vsebina, pomembnost, datum nastanka, uporabnik, svetovalec).
- `NasvetVnos.java` – DTO s podatki, ki jih frontend pošlje ob dodajanju nasveta.
- `NasvetPregled.java` – DTO, ki ga backend vrne frontendu (doda ime in priimek svetovalca).
- `NasvetRepository.java` – `findByUporabnikOrderByDatumUstvarjanjaDesc()` in `findByIdAndSvetovalec()`.
- `NasvetService.java` – `ustvariNasvet()`, `nasvetiStranke()`, `mojiNasveti()`, `izbrisiNasvet()` ter pomožne metode `preveriPodatke()`, `preveriSvetovalca()` in `pridobiStranko()`. Ob napaki vrže `ResponseStatusException` z ustrezno HTTP kodo.
- `NasvetController.java` – REST API pod `/api/nasveti`. Prijavljeno osebo dobi iz seje prek `SejaService`.
- `application.properties` – dodana nastavitev `spring.mvc.problemdetails.enabled=true`, da backend sporočilo napake vrne v polju `detail`.

**API-končne točke:**

| Metoda | Endpoint | Vloga | Opis |
|---|---|---|---|
| GET | `/api/nasveti/moji` | uporabnik | nasveti prijavljenega uporabnika |
| GET | `/api/nasveti/stranke/{uporabnikId}` | svetovalec | nasveti izbrane stranke |
| POST | `/api/nasveti/stranke/{uporabnikId}` | svetovalec | dodajanje nasveta, vrne `201 Created` |
| DELETE | `/api/nasveti/{id}` | svetovalec | brisanje lastnega nasveta, vrne `204 No Content` |

**Frontend (React):**

- `services/api.js` – nova Axios povezava `nasvetApi`.
- `pages/NasvetiStranke.jsx` – obrazec za nov nasvet (števec znakov, izbira pomembnosti), preverjanje vnosa in seznam nasvetov z gumbom za brisanje; prikaže se v pregledu financ stranke (`Partnerstva.jsx`).
- `pages/MojiNasveti.jsx` – stran z nasveti za uporabnika (nov zavihek »Nasveti« v `App.jsx`).
- `pages/nasvetiPomoc.js` – skupne pomožne funkcije.
- `App.css` – slogi; pomembnost je označena z barvo levega roba (siva, rumena, rdeča).

**Testni podatki:** `database/testni_podatki.sql` (geslo za vse račune `geslo123`).

**Preverjanje delovanja:**

- `NasvetServiceTest.java` – 8 avtomatskih testov (H2 baza v pomnilniku), ki pokrivajo AC-01, AC-02, AC-04 do AC-08. Zagon: `./mvnw test -Dtest=NasvetServiceTest`.
- Ročno preizkušeno prek API-ja in v brskalniku: svetovalka doda nasvet stranki, prazen nasvet je zavrnjen, nasvet osebi, ki ni stranka, vrne 403, neprijavljen dostop vrne 401, uporabnica vidi nasvete v zavihku »Nasveti«.

**GitHub Issue:** [https://github.com/TimKovacic/moji-stroski/issues/11]

cd Documents/FERI/2.letnik/3.semester/RIS/vaja5/moji-stroski