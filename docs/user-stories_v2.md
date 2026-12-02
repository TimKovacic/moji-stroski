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