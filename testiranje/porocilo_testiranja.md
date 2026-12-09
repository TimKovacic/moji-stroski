# Poročilo o testiranju – Moji stroški

## Člani skupine in odgovornosti

| Član | Testi |
|---|---|
| Tim Kovačič | `PrijavaServiceTest`, `ProracunServiceTest` |
| Luka Poprask | `StrosekControllerPdfTest`, `StrosekControllerTest` |
| Klemen Kovač | (dopolni) |

Testi so v `backend/src/test/java/si/student/backend/services/` in `backend/src/test/java/si/student/backend/controller/`. Uporabljata se JUnit in Mockito; testi storitev in kontrolerjev zunanje odvisnosti izolirajo z mocki.

Uporabljene anotacije: `@Test`, `@ParameterizedTest`, `@ValueSource`, `@CsvSource`, `@BeforeEach`, `@DisplayName`, `@Mock`, `@InjectMocks`, `@ExtendWith`.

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