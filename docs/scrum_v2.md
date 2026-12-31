# Scrum v2 – Bančni računi in uvoz transakcij

**Skupina:** Tim Kovačič, Luka Poprask, Klemen Kovač

## 1. Izbrana uporabniška zgodba

**Kot** uporabnik **želim** povezati več bančnih računov oziroma ročno uvoziti bančne transakcije, **da** lahko spremljam vse svoje prihodke in odhodke na enem mestu.

**Izhodišče v aplikaciji:** aplikacija pozna samo ročno vnesene stroške (`Strosek`), prihodkov in bančnih računov še ne. Nova zgodba doda bančne račune, uvoz izpiska CSV in skupen pregled prihodkov in odhodkov. Podatkovna baza se razširi z dvema tabelama in dvema neobveznima stolpcema pri stroških.

**V obsegu:** več računov na uporabnika, uvoz izpiska CSV, skupen pregled prihodkov in odhodkov.

**Zunaj obsega:** samodejna povezava z banko (zahteva licenco PSD2 ali plačljivega posrednika), druge valute kot EUR, samodejno določanje kategorij, ročni vnos prihodkov. »Povezati račun« pomeni, da ga uporabnik doda v aplikacijo in vanj uvaža izpiske.

**Odprta vprašanja za ekipo:**

| Vprašanje | Predlog | Odločitev |
|---|---|---|
| Ali »povezava računa« pomeni uvoz CSV brez neposredne povezave z banko? | Da | _ |
| Ali potrjen svetovalec vidi tudi uvožene stroške stranke? Že zdaj vidi vse njene stroške, z uvozom pa bi videl tudi opise bančnih odhodkov. | Da, uporabnika na to opozorimo pred uvozom (dodatek k N7) | _ |
| Ali dobijo uvoženi odhodki kategorijo »Drugo«? Do prerazporeditve povečajo porabo v proračunu »Drugo«. | Da | _ |

## 2. Sprejemni kriteriji (osnutek, pregledajte jih in popravite)

**AC-01 – Upravljanje računov**
- **Given:** Uporabnik je prijavljen.
- **When:** Doda bančni račun z veljavnim nazivom.
- **Then:** Račun se prikaže na seznamu njegovih računov. Uporabnik lahko doda več računov, vsakega pa lahko uredi ali izbriše.

**AC-02 – Predogled uvoza**
- **Given:** Uporabnik ima vsaj en račun in izpisek v obliki CSV.
- **When:** Izbere račun, datoteko in pomen stolpcev.
- **Then:** Aplikacija prikaže vse vrstice z oznako nova, dvojnik ali napaka in v bazo še ne shrani ničesar.

**AC-03 – Potrditev uvoza**
- **Given:** Uporabnik vidi predogled z vsaj eno novo vrstico.
- **When:** Po želji izloči posamezne vrstice in klikne »Uvozi«.
- **Then:** Aplikacija izbrane odhodke shrani med stroške, prihodke med prihodke in prikaže število shranjenih in preskočenih vrstic.

**AC-04 – Ponovni uvoz**
- **Given:** Uporabnik je izpisek že v celoti uvozil v izbrani račun.
- **When:** Isto datoteko znova uvozi v isti račun.
- **Then:** Vse vrstice so označene kot dvojniki in shrani se 0 transakcij.

**AC-05 – Skupen pregled**
- **Given:** Uporabnik ima prihodke in odhodke na več računih.
- **When:** Odpre zavihek »Transakcije« in izbere obdobje.
- **Then:** Aplikacija prikaže transakcije vseh računov in ročno vnesene stroške, od najnovejših naprej, ter skupne prihodke, skupne odhodke in razliko. Pregled lahko omeji na en račun.

**AC-06 – Obdobje brez transakcij**
- **Given:** Uporabnik v izbranem obdobju nima transakcij.
- **When:** Odpre skupen pregled.
- **Then:** Aplikacija prikaže sporočilo »Za izbrano obdobje ni transakcij.« in vsote 0 €.

**AC-07 – Neveljavna datoteka**
- **Given:** Uporabnik je v postopku uvoza.
- **When:** Izbere datoteko brez transakcij ali datoteko, večjo od 1 MB.
- **Then:** Aplikacija ne shrani ničesar in prikaže razlog. Pri datoteki brez transakcij je to »Datoteka ne vsebuje transakcij.«

**AC-08 – Samo lastni podatki**
- **Given:** V bazi so računi in transakcije več uporabnikov.
- **When:** Uporabnik poskusi dostopati do tujega računa ali prihodka.
- **Then:** Dobi napako 404. Neprijavljen uporabnik dobi napako 401, svetovalec pa 403.

## 3. Razdelitev na naloge

Povsod velja: ocena (poker) in odgovorni član se vpišeta po izvedenem pokru. Podrobni kriteriji, definition of ready in implementacija vsake naloge so v razdelku 7.

| ID | Naloga | Kdaj je končana (merljivo) | Odvisnost |
|---|---|---|---|
| N1 | **Backend:** podatkovni model – `BancniRacun`, `Prihodek`, razširitev `Strosek` | obstoječi stroški se ohranijo; baza zavrne dve transakciji z istim računom in odtisom | – |
| N2 | **Backend:** API za bančne račune | dodajanje, pregled, urejanje in brisanje delujejo; 400 pri neveljavnem vnosu, 404 pri tujem računu | N1 |
| N3 | **Backend:** razčlenjevalnik CSV | prebere vsaj 2 anonimizirana izpiska različnih bank; neveljavna vrstica ne ustavi ostalih | – |
| N4 | **Backend:** predogled in potrditev uvoza | predogled ne piše v bazo; ponovni uvoz iste datoteke shrani 0 transakcij | N1, N3 |
| N5 | **Backend:** skupen pregled transakcij | vrne prihodke, odhodke in tri vsote za obdobje in izbran račun | N1 |
| N6 | **Frontend:** zavihek »Računi« | uporabnik doda, uredi in izbriše račun brez osvežitve strani | N2 |
| N7 | **Frontend:** uvoz izpiska | celoten postopek od datoteke do povzetka deluje v brskalniku | N4, N6 |
| N8 | **Frontend:** zavihek »Transakcije« | prikazani so podatki iz AC-05 in AC-06 | N2, N5 |
| N9 | **Preizkus in dokumentacija** | izveden je celoten scenarij z dvema računoma; README opisuje vsak nov endpoint | N1–N8 |

Takoj se lahko začneta N1 in N3. Po N1 lahko vzporedno tečeta N2 in N5, po N1 in N3 pa še N4.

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
| N1 | _ / _ / _ | _ / _ / _ | _ |
| N2 | _ / _ / _ | _ / _ / _ | _ |
| N3 | _ / _ / _ | _ / _ / _ | _ |
| N4 | _ / _ / _ | _ / _ / _ | _ |
| N5 | _ / _ / _ | _ / _ / _ | _ |
| N6 | _ / _ / _ | _ / _ / _ | _ |
| N7 | _ / _ / _ | _ / _ / _ | _ |
| N8 | _ / _ / _ | _ / _ / _ | _ |
| N9 | _ / _ / _ | _ / _ / _ | _ |

_ (povzetek razprave in razlogov za spremembe ocen)

**Skupaj:** _ story points

## 5. GitHub Issues in odgovorni člani

GitHub Project: _ (stolpci Todo, Doing, Done).

| ID | Issue | Odgovoren | Ocena (SP) |
|---|---|---|---|
| N1 | _ – Podatkovni model | _ | _ |
| N2 | _ – API za bančne račune | _ | _ |
| N3 | _ – Razčlenjevalnik CSV | _ | _ |
| N4 | _ – Predogled in potrditev uvoza | _ | _ |
| N5 | _ – Skupen pregled transakcij | _ | _ |
| N6 | _ – Zavihek »Računi« | _ | _ |
| N7 | _ – Uvoz izpiska | _ | _ |
| N8 | _ – Zavihek »Transakcije« | _ | _ |
| N9 | _ – Preizkus in dokumentacija | _ | _ |

**Skupaj po članih:** Tim Kovačič _ SP, Luka Poprask _ SP, Klemen Kovač _ SP.

## 6. Podrobnosti implementacije