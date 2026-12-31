# Scrum v3 – Skupne finančne skupine

**Skupina:** Tim Kovačič, Luka Poprask, Klemen Kovač

## 1. Izbrana uporabniška zgodba

**Kot** uporabnik **želim** ustvariti skupne finančne skupine z drugimi uporabniki, v katerih lahko beležimo skupne stroške in določimo deleže posameznikov, **da** lahko enostavneje spremljamo dolgove in poravnavo obveznosti.

**Izhodišče v aplikaciji:** vsak strošek (`Strosek`) pripada enemu uporabniku, povezava med osebami pa obstaja samo med uporabnikom in svetovalcem (`Partnerstvo`). Nova zgodba doda skupine uporabnikov, skupne stroške z deleži, izračun stanj in beleženje poravnav. Podatkovna baza se razširi s petimi tabelami, obstoječe tabele se ne spremenijo.

**V obsegu:** več skupin na uporabnika, vabilo po e-poštnem naslovu, skupni stroški z enako ali poljubno razdelitvijo, stanja članov s predlogom plačil, beleženje poravnav, izstop iz skupine.

**Zunaj obsega:** dejansko nakazilo denarja, pošiljanje e-pošte in opomnikov, vabljenje oseb brez računa, druge valute kot EUR, razdelitev v odstotkih, ponavljajoči se stroški, brisanje skupine in odstranjevanje drugih članov. »Poravnava« pomeni, da uporabnik v aplikaciji zabeleži plačilo, ki je bilo izvedeno zunaj nje.

**Odprta vprašanja za ekipo:**

| Vprašanje | Predlog | Odločitev |
|---|---|---|
| Ali mora povabljeni uporabnik vabilo sprejeti, preden postane član? | Da, enako kot pri zahtevah za partnerstvo | _ |
| Ali se delež skupnega stroška upošteva tudi med osebnimi stroški, v proračunih in statistiki? | Ne, skupni stroški so ločeni. Uporabnik lahko svoj delež ročno vnese med osebne stroške. | _ |
| Ali svetovalec vidi skupine svoje stranke? Skupine vsebujejo tudi podatke drugih članov. | Ne | _ |
| Ali aplikacija prikaže dolgove med vsakim parom članov ali skupno stanje s predlogom plačil? | Skupno stanje člana in predlog plačil, ki vsa stanja izravna na 0 € | _ |
| Kdo lahko ureja ali izbriše skupni strošek? | Samo član, ki ga je vnesel | _ |

## 2. Sprejemni kriteriji (osnutek, pregledajte jih in popravite)

**AC-01 – Ustvarjanje skupine**
- **Given:** Uporabnik je prijavljen.
- **When:** Ustvari skupino z veljavnim nazivom.
- **Then:** Skupina se prikaže na seznamu njegovih skupin, uporabnik pa je njen prvi član. Uporabnik je lahko član več skupin.

**AC-02 – Vabilo v skupino**
- **Given:** Uporabnik je član skupine, druga oseba pa ima v aplikaciji račun z vlogo `UPORABNIK`.
- **When:** Član vnese njen e-poštni naslov, povabljena oseba pa vabilo sprejme ali zavrne.
- **Then:** Ob sprejemu povabljena oseba postane članica in vidi skupino, ob zavrnitvi pa ne. Pri neobstoječem naslovu ali naslovu svetovalca aplikacija prikaže »Uporabnik s to e-pošto ni najden.«, že povabljene osebe ali člana pa ni mogoče povabiti znova.

**AC-03 – Skupni strošek z enako razdelitvijo**
- **Given:** Skupina ima vsaj dva člana.
- **When:** Član vnese opis, znesek, datum, plačnika in udeležene člane ter izbere enako razdelitev.
- **Then:** Aplikacija shrani strošek in deleže, katerih vsota je natanko enaka znesku. Primer: 10,00 € med tremi člani se razdeli na 3,34 €, 3,33 € in 3,33 €.

**AC-04 – Skupni strošek s poljubnimi deleži**
- **Given:** Član vnaša skupni strošek.
- **When:** Za vsakega udeleženega člana vnese delež v evrih.
- **Then:** Aplikacija strošek shrani samo, če je vsota deležev enaka znesku. Sicer ne shrani ničesar in prikaže »Vsota deležev mora biti enaka znesku stroška.«

**AC-05 – Stanja in predlog plačil**
- **Given:** Skupina ima skupne stroške.
- **When:** Član odpre skupino.
- **Then:** Aplikacija za vsakega člana prikaže stanje (pozitivno: dobi denar, negativno: dolguje) in predlog plačil v obliki »kdo, komu, koliko«. Vsota vseh stanj je 0 €. Primer: Ana plača 30 € za Ano, Bojana in Cvetko v enakih deležih; stanja so +20 €, −10 € in −10 €, predlagani plačili pa Bojan → Ana 10 € in Cvetka → Ana 10 €.

**AC-06 – Poravnava obveznosti**
- **Given:** Član A ima negativno stanje, član B pa pozitivno.
- **When:** Eden od njiju zabeleži plačilo člana A članu B.
- **Then:** Plačilo se prikaže med poravnavami, stanji obeh pa se približata 0 € za plačani znesek. Znesek, ki presega dolg člana A ali terjatev člana B, aplikacija zavrne.

**AC-07 – Skupina brez obveznosti**
- **Given:** Skupina nima skupnih stroškov ali so vse obveznosti poravnane.
- **When:** Član odpre skupino.
- **Then:** Aplikacija prikaže sporočilo »Vse obveznosti so poravnane.«, stanja 0 € in nobenega predloga plačil.

**AC-08 – Izstop iz skupine**
- **Given:** Uporabnik je član skupine.
- **When:** Izbere »Zapusti skupino«.
- **Then:** Pri stanju 0 € izstopi in skupine ne vidi več, njegovi pretekli stroški pa ostanejo vidni preostalim članom. Pri drugačnem stanju aplikacija izstop zavrne in prikaže »Pred izstopom poravnajte obveznosti.«

**AC-09 – Samo lastne skupine**
- **Given:** V bazi so skupine več uporabnikov.
- **When:** Uporabnik poskusi dostopati do skupine, katere član ni, ali do njenih stroškov in poravnav.
- **Then:** Dobi napako 404. Neprijavljen uporabnik dobi napako 401, svetovalec pa 403.

## 3. Razdelitev na naloge

Povsod velja: ocena (poker) in odgovorni član se vpišeta po izvedenem pokru. Podrobni kriteriji, definition of ready in implementacija vsake naloge se vpišejo v razdelek 6.

| ID | Naloga | Kdaj je končana (merljivo) | Odvisnost |
|---|---|---|---|
| N1 | **Backend:** podatkovni model – `Skupina`, `ClanSkupine`, `SkupniStrosek`, `DelezStroska`, `Poravnava` | obstoječi podatki se ohranijo; baza zavrne podvojeno članstvo iste osebe v isti skupini in podvojen delež istega člana pri istem strošku | – |
| N2 | **Backend:** API za skupine, vabila in izstop | ustvarjanje, pregled, vabilo, sprejem, zavrnitev in izstop delujejo; 400 pri neveljavnem vnosu, 404 pri tuji skupini, 409 pri podvojenem vabilu in izstopu z neporavnanim stanjem | N1, N4 |
| N3 | **Backend:** API za skupne stroške in deleže | dodajanje, pregled, urejanje in brisanje delujejo; vsota deležev je vedno enaka znesku; 400 pri napačni vsoti ali udeležencu, ki ni član; 409 pri spreminjanju stroška, v katerem je udeležen nekdanji član | N1 |
| N4 | **Backend:** izračun stanj in predlog plačil | vsota stanj je 0 €; predlagana plačila izravnajo vsa stanja na 0 €; unit testi pokrijejo primera iz AC-03 in AC-05, delno poravnavo in skupino brez stroškov | N1 |
| N5 | **Backend:** API za poravnave | plačilo spremeni stanji obeh članov; 400 pri prevelikem znesku; 403, če plačilo beleži nekdo tretji; vnašalec lahko napačen vnos izbriše | N1, N4 |
| N6 | **Frontend:** zavihek »Skupine« | uporabnik ustvari skupino, povabi osebo, odgovori na vabilo in zapusti skupino brez osvežitve strani | N2 |
| N7 | **Frontend:** vnos in seznam skupnih stroškov | enaka in poljubna razdelitev delujeta v brskalniku; pred shranjevanjem je vidna razlika med vsoto deležev in zneskom | N3, N6 |
| N8 | **Frontend:** stanja in poravnave | prikazani so podatki iz AC-05 in AC-07; plačilo iz predloga je mogoče zabeležiti | N4, N5, N6 |
| N9 | **Preizkus in dokumentacija** | izveden je celoten scenarij s tremi uporabniki od ustvarjanja skupine do stanj 0 €; README opisuje vsak nov endpoint | N1–N8 |

Najprej se začne N1. Po N1 lahko vzporedno tečeta N3 in N4, po N4 pa še N2 in N5.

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
| N2 | _ – API za skupine, vabila in izstop | _ | _ |
| N3 | _ – API za skupne stroške in deleže | _ | _ |
| N4 | _ – Izračun stanj in predlog plačil | _ | _ |
| N5 | _ – API za poravnave | _ | _ |
| N6 | _ – Zavihek »Skupine« | _ | _ |
| N7 | _ – Vnos in seznam skupnih stroškov | _ | _ |
| N8 | _ – Stanja in poravnave | _ | _ |
| N9 | _ – Preizkus in dokumentacija | _ | _ |

**Skupaj po članih:** Tim Kovačič _ SP, Luka Poprask _ SP, Klemen Kovač _ SP.

## 6. Podrobnosti implementacije
