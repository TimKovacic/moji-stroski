# Poročilo o testiranju – Moji stroški

## Člani skupine in odgovornosti

| Član | Testi |
|---|---|
| Tim Kovačič | `PrijavaServiceTest`, `ProracunServiceTest` |
| Luka Poprask | `StrosekControllerPdfTest`, `StrosekControllerTest` |
| Klemen Kovač | `NasvetServiceTest` |

Testi so v `backend/src/test/java/si/student/backend/services/` in `backend/src/test/java/si/student/backend/controller/`. Uporabljata se JUnit in Mockito; testi storitev in kontrolerjev zunanje odvisnosti izolirajo z mocki.

Uporabljene anotacije: `@Test`, `@ParameterizedTest`, `@ValueSource`, `@CsvSource`, `@NullAndEmptySource`, `@BeforeEach`, `@DisplayName`, `@Mock`, `@InjectMocks`, `@ExtendWith`.

## Opis testov

### Registracija in prijava (`PrijavaServiceTest`)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `registriraj_veljavniPodatki_shraniUporabnika` | urejanje e-naslova, kodiranje gesla, privzeto vlogo | osnovni potek registracije |
| `registriraj_neveljavenEmail_vrzeNapako` | zavrnitev štirih neveljavnih e-naslovov | v bazo ne smejo priti napačni podatki |
| `registriraj_obstojecEmail_vrzeNapako` | zavrnitev podvojenega e-naslova | en e-naslov pomeni en račun |
| `prijavi_napacnoGeslo_vrzeNapako` | zavrnitev napačnega gesla | varnost računa |

### Proračuni po kategorijah (`ProracunServiceTest`)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `ustvariProracun_veljavniPodatki_shrani` | shranjevanje in lastnika proračuna | osnovni potek |
| `ustvariProracun_neveljavenZnesek_vrzeNapako` | znesek 0 in negativen znesek | proračun mora biti pozitiven |
| `ustvariProracun_prekrivanje_vrzeNapako` | prekrivanje obdobij | za kategorijo velja le en proračun naenkrat |
| `pridobiOpozorilo_glede_na_porabo` | meje 80 % in 100 % | pravilna opozorila uporabniku |

### Izvoz poročila v PDF (`StrosekControllerPdfTest`)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `izvoziPdf_veljavnoObdobje_vrnePdf` | ustvarjanje PDF-ja za veljavno obdobje in stroške prijavljenega uporabnika | osnovni potek izvoza |
| `izvoziPdf_neveljavenDatumskiRazpon_vrzeNapako` | zavrnitev začetnega datuma, ki je po končnem | prepreči napačno časovno obdobje |
| `izvoziPdf_izbranaKategorija_vrnePdf` | filtriranje po kategoriji in glavo PDF odgovora | zagotovi pravilen izvoz filtriranih podatkov |
| `izvoziPdf_brezStroskov_vrzeNapako` | zavrnitev praznega poročila | uporabnik ne prejme praznega PDF-ja |

### Povezava stroškov z uporabnikom (`StrosekControllerTest`)

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `dodajStrosek_prijavljenUporabnik_povezeUporabnika` | pripis novega stroška prijavljenemu uporabniku | stroški so shranjeni pri pravem uporabniku |
| `dodajStrosek_nezaupanjaVredenVnos_povezePrijavljenegaUporabnika` | ignoriranje ID-ja in lastnika, poslanih v telesu zahteve | uporabnik ne more pripisati stroška drugemu računu |
| `dodajStrosek_neprijavljenaSeja_vrzeNapako` | zavrnitev zahteve brez prijave | prepreči shranjevanje neprijavljenih stroškov |
| `dodajStrosek_svetovalec_vrzeNapako` | zavrnitev seje z vlogo svetovalca | stroške lahko dodaja samo običajen uporabnik |

### Nasveti finančnega svetovalca (`NasvetServiceTest`)

Testi preverjajo poslovno logiko PU-08 v razredu `NasvetService`. Repozitoriji `NasvetRepository`, `OsebaRepository` in `PartnerstvoRepository` so nadomeščeni z mocki, zato testi ne potrebujejo podatkovne baze.

| Test | Kaj preverja | Zakaj je pomemben |
|---|---|---|
| `ustvariNasvet_veljavniPodatki_shraniNasvet` | v bazo se shrani očiščena vsebina (brez presledkov na robovih), pomembnost poslana z malimi črkami se pravilno prebere, nastavita se datum, prejemnik in avtor; frontendu se vrne ime svetovalca | osnovni potek dodajanja nasveta (AC-01) |
| `ustvariNasvet_praznaVsebina_vrzeNapako` | `null`, prazen niz, samo presledki in tabulator se zavrnejo z 400 in sporočilom »Vsebina nasveta je obvezna.«; nič se ne shrani | uporabnik ne sme prejeti praznega nasveta (AC-04) |
| `ustvariNasvet_dolzinaVsebine_mejniPrimeri` | mejne vrednosti dolžine: 1 in 1000 znakov se shranita, 1001 znakov se zavrne z 400 | omejitev dolžine mora delovati točno na meji (AC-04) |
| `ustvariNasvet_neveljavnaPomembnost_vrzeNapako` | manjkajoča, prazna in neznana pomembnost (`NUJNO`, `srednje`, `3`) se zavrne z 400 | v bazo smejo priti samo vrednosti NIZKA, SREDNJA, VISOKA (AC-05) |
| `ustvariNasvet_uporabnikNiStranka_vrzeNapako` | svetovalec ne more dati nasveta uporabniku, s katerim ni povezan (403) | svetovalec sme sodelovati samo s svojimi strankami (AC-06) |
| `ustvariNasvet_uporabnikNeObstaja_vrzeNapako` | neobstoječ ID in ID, ki pripada drugemu svetovalcu, vrneta 404 | nasvet ne sme nastati za neobstoječega ali napačnega prejemnika (AC-06) |
| `ustvariNasvet_prijavljenUporabnikNiSvetovalec_vrzeNapako` | navaden uporabnik ne more dodati nasveta (403); baza se sploh ne kliče | nasvete lahko piše samo finančni svetovalec (AC-07) |
| `mojiNasveti_uporabnikImaNasvete_vrneSeznam` | uporabnik dobi svoje nasvete v vrstnem redu iz baze (od najnovejšega), z vsebino, pomembnostjo in imenom svetovalca | pravilen prikaz nasvetov na uporabnikovi strani (AC-02) |
| `mojiNasveti_svetovalec_vrzeNapako` | svetovalec nima dostopa do pogleda »Moji nasveti« (403) | ločitev pogledov po vlogah |
| `izbrisiNasvet_glede_na_avtorja` | avtor nasvet izbriše; drug svetovalec dobi 404 in nič se ne izbriše | svetovalec lahko briše samo svoje nasvete (AC-08) |

Skupaj 10 testnih metod; zaradi parametriziranih testov (`@ParameterizedTest` z `@ValueSource`, `@CsvSource` in `@NullAndEmptySource`) se izvede 21 primerov.

## Analiza uspešnosti

**Odkrita napaka:** `PrijavaService.registriraj` je pri e-naslovu preverjal samo, ali vsebuje znak `@`. Zato je sprejel tudi `janez@`, `@student.si` in `janez@student`, kar je v nasprotju s kriterijem AC-02 (neveljaven e-naslov se zavrne).

**Odprava:** preverjanje `email.contains("@")` smo zamenjali z regularnim izrazom `[^@\s]+@[^@\s]+\.[^@\s]+`.

**Rezultat pred popravkom:** v testu `registriraj_neveljavenEmail_vrzeNapako` so padli 3 od 4 primerov
(`janez@`, `@student.si`, `janez@student`). Koda neveljavnega e-naslova ni zavrnila z
`IllegalArgumentException`, ampak je nadaljevala s shranjevanjem, zato se je test končal z
`NullPointerException` (lažna baza je vrnila `null`):

```text
Expected :class java.lang.IllegalArgumentException
Actual   :class java.lang.NullPointerException
```

**Rezultat po popravku:** preverjanje e-naslova v `PrijavaService.registriraj` smo zamenjali z regularnim
izrazom `[^@\s]+@[^@\s]+\.[^@\s]+`. Po popravku vsi testi uspejo: `PrijavaServiceTest` (4 testi,
skupaj 7 izvedb zaradi parametriziranega testa) in `ProracunServiceTest` (4 testi, skupaj 8 izvedb).
Vsi štirje neveljavni e-naslovi se zdaj zavrnejo z `IllegalArgumentException`, v bazo se ne shrani nič.

**Dodatni testi kontrolerja:** dodali smo 8 unit testov, po 4 za PDF izvoz in pripis stroška uporabniku.
Vsi uporabljajo mockane repozitorije oziroma storitev seje in ne potrebujejo podatkovne baze.
Celoten nabor je uspešno prestal zagon: 8 testov, 0 napak.


**Testi nasvetov (`NasvetServiceTest`):** vseh 21 izvedb uspe. Pri pisanju testov v `NasvetService` nismo odkrili napake: vsi pozitivni in negativni scenariji so se obnašali v skladu s kriteriji sprejemljivosti AC-01 do AC-08.

Da bi preverili, ali testi napako sploh zaznajo, smo v kodo začasno vnesli dve namerni napaki in teste ponovno zagnali:

| Namerna napaka v `NasvetService` | Test, ki jo je zaznal |
|---|---|
| meja dolžine `> 1000` spremenjena v `>= 1000` (nasvet s točno 1000 znaki bi bil zavrnjen) | `ustvariNasvet_dolzinaVsebine_mejniPrimeri` – primer s 1000 znaki je padel z napako 400 |
| izpuščeno preverjanje partnerstva (svetovalec bi lahko pisal komurkoli) | `ustvariNasvet_uporabnikNiStranka_vrzeNapako` – namesto napake 403 je koda nadaljevala s shranjevanjem |

Po vrnitvi izvirne kode so vsi testi znova uspeli.

**Skupni rezultat:** zagon vseh unit testov (`.\mvnw.cmd test "-Dtest=*ServiceTest,*ControllerTest,*ControllerPdfTest"`) izvede 44 primerov: 44 uspešnih, 0 neuspešnih.