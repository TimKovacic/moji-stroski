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

## PU-09 – Povezava uporabnika s finančnim svetovalcem

**Odgovorni član:** Luka Poprask

**Ocenjena zahtevnost:** Srednja

**Uporabniška zgodba:**

Kot uporabnik želim po e-pošti poiskati finančnega svetovalca, kot svetovalec pa uporabnika, in mu poslati zahtevo za partnerstvo, da lahko dostop do finančnih podatkov vzpostaviva šele s soglasjem obeh strani.

### Sprejemni kriteriji

**AC-01 – Iskanje osebe nasprotne vloge**

- **Given:** Uporabnik še nima svetovalca oziroma je finančni svetovalec prijavljen v aplikacijo.
- **When:** Vnese e-poštni naslov in izvede iskanje.
- **Then:** Uporabniku se lahko prikaže samo finančni svetovalec, svetovalcu pa samo obstoječi uporabnik, ki še nima dodeljenega svetovalca.

**AC-02 – Oseba ne obstaja ali ni primerna za povezavo**

- **Given:** Prijavljena oseba išče partnerja po e-pošti.
- **When:** E-poštni naslov ne obstaja, pripada osebi napačne vloge ali pripada uporabniku, ki že ima svetovalca.
- **Then:** Sistem ne ustvari zahteve in prikaže ustrezno sporočilo.

**AC-03 – Pošiljanje zahteve za partnerstvo**

- **Given:** Uporabnik nima svetovalca, iskani uporabniški račun obstaja in še nima svetovalca, med osebama pa ni čakajoče zahteve za povezavo.
- **When:** Uporabnik ali finančni svetovalec pošlje zahtevo.
- **Then:** Sistem shrani zahtevo v stanju »čaka« in jo prikaže prejemniku; partnerstvo še ni aktivno.

**AC-04 – Zahteva je medtem postala neveljavna**

- **Given:** Zahteva za povezavo čaka na odgovor.
- **When:** Uporabnik pred sprejemom pridobi drugega svetovalca ali je bila ista zahteva že poslana.
- **Then:** Sistem ne ustvari drugega partnerstva oziroma podvojene zahteve in prejemniku prikaže napako.

**AC-05 – Sprejem ali zavrnitev zahteve za povezavo**

- **Given:** Prejemnik ima čakajočo zahtevo za povezavo.
- **When:** Prejemnik zahtevo sprejme ali zavrne.
- **Then:** Ob sprejemu sistem ustvari partnerstvo; ob zavrnitvi ga ne ustvari. Na zahtevo lahko odgovori samo njen prejemnik.

**AC-06 – Prekinitev partnerstva z obojestranskim soglasjem**

- **Given:** Med uporabnikom in svetovalcem obstaja aktivno partnerstvo.
- **When:** Ena stran predlaga prekinitev.
- **Then:** Partnerstvo ostane aktivno, dokler druga stran zahteve ne sprejme. Če jo zavrne, povezava ostane aktivna.

**AC-07 – Svetovalec vidi samo svoje stranke**

- **Given:** Svetovalec želi pregledati stroške ali proračune uporabnika.
- **When:** Uporabnik je njegova potrjena stranka oziroma z njim ni povezan.
- **Then:** V prvem primeru sistem vrne podatke samo te stranke; v drugem zahtevo zavrne in podatkov ne razkrije.

### Podrobnosti implementacije

**Podatkovna baza:**

- `Partnerstvo` predstavlja potrjeno povezavo uporabnika in finančnega svetovalca. Uporabnik ima lahko največ enega svetovalca, svetovalec pa več uporabnikov.
- `ZahtevaPartnerstva` hrani pošiljatelja, prejemnika, vrsto zahteve (`POVEZAVA` ali `PREKINITEV`) in stanje (`CAKA`, `SPREJETA` ali `ZAVRNJENA`).

**Backend:**

- `PartnerstvoController` in `PartnerstvoService` izvajata iskanje po e-pošti, pošiljanje in prikaz zahtev ter sprejem oziroma zavrnitev.
- Strežnik pošiljatelja določi iz prijavne seje; odjemalec mu ne more podtakniti drugega uporabniškega ID-ja.
- Ob sprejemu se ponovno preveri, da uporabnik še nima svetovalca.
- Dostop do stroškov in proračunov se pred vsakim branjem preveri glede na aktivno partnerstvo.

**Frontend:**

- Zavihek partnerstev omogoča iskanje nasprotne vloge po e-pošti, ogled poslanih in prejetih zahtev, potrjevanje, zavračanje ter predlaganje prekinitve.
- Svetovalec lahko pregleduje stroške in proračune samo potrjenih strank.

**GitHub Issue:** [https://github.com/TimKovacic/moji-stroski/issues/12]