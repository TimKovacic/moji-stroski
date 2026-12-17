package si.student.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.student.backend.repository.StrosekRepository;

// Unit testi za statistične analize porabe (N5). Repozitorij stroškov je nadomeščen z mockom.
@ExtendWith(MockitoExtension.class)
class StatistikaServiceTest {

    private static final LocalDate OD = LocalDate.of(2026, 1, 1);
    private static final LocalDate DO = LocalDate.of(2026, 3, 31);
    private static final YearMonth JANUAR = YearMonth.of(2026, 1);
    private static final YearMonth FEBRUAR = YearMonth.of(2026, 2);

    @Mock
    private StrosekRepository strosekRepository;

    @InjectMocks
    private StatistikaService statistikaService;

    private Uporabnik uporabnik;

    @BeforeEach
    void pripraviUporabnika() {
        uporabnik = new Uporabnik("Ana", "Novak", "ana@example.com", "geslo");
    }

    private static Strosek strosek(String znesek, String kategorija, LocalDate datum) {
        return new Strosek("Test", znesek == null ? null : new BigDecimal(znesek), kategorija, datum);
    }

    private static BigDecimal bd(String vrednost) {
        return new BigDecimal(vrednost);
    }

    // ---------- N1: poraba po kategorijah ----------

    // Pozitivni scenarij: vsote, število stroškov in delež, urejeno padajoče po porabi (AC-01)
    @Test
    @DisplayName("Poraba po kategorijah vrne vsote, število in delež, urejeno padajoče")
    void poraboPoKategorijah_vecKategorij_vrneUrejenSeznam() {
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, OD, DO)).thenReturn(List.of(
                strosek("10.00", "Hrana", LocalDate.of(2026, 1, 5)),
                strosek("30.00", "Hrana", LocalDate.of(2026, 1, 20)),
                strosek("20.00", "Prevoz", LocalDate.of(2026, 2, 1)),
                strosek("40.00", "Najemnina", LocalDate.of(2026, 3, 1))));

        List<KategorijaStatistika> rezultat = statistikaService.poraboPoKategorijah(uporabnik, OD, DO);

        assertEquals(3, rezultat.size());
        // Hrana in Najemnina imata enako porabo (40 €), zato odloča abeceda
        assertEquals("Hrana", rezultat.get(0).getKategorija());
        assertEquals("Najemnina", rezultat.get(1).getKategorija());
        assertEquals("Prevoz", rezultat.get(2).getKategorija());

        KategorijaStatistika hrana = rezultat.get(0);
        assertEquals(0, bd("40.00").compareTo(hrana.getSkupaj()));
        assertEquals(2, hrana.getSteviloStroskov());
        assertEquals(bd("40.00"), hrana.getDelez());
        assertEquals(bd("20.00"), rezultat.get(2).getDelez());
    }

    // Robni scenarij: delež se zaokroži na 2 decimalki (HALF_UP)
    @Test
    @DisplayName("Delež se zaokroži na dve decimalki")
    void poraboPoKategorijah_tretjine_zaokrozi() {
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, OD, DO)).thenReturn(List.of(
                strosek("10.00", "A", LocalDate.of(2026, 1, 1)),
                strosek("10.00", "B", LocalDate.of(2026, 1, 2)),
                strosek("10.00", "C", LocalDate.of(2026, 1, 3))));

        List<KategorijaStatistika> rezultat = statistikaService.poraboPoKategorijah(uporabnik, OD, DO);

        rezultat.forEach(k -> assertEquals(bd("33.33"), k.getDelez()));
    }

    // Robni scenarij: stroški brez kategorije se združijo, stroški brez zneska se preskočijo
    @Test
    @DisplayName("Stroški brez kategorije so pod »Brez kategorije«, brez zneska pa preskočeni")
    void poraboPoKategorijah_brezKategorijeInZneska_obravnava() {
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, OD, DO)).thenReturn(List.of(
                strosek("5.00", null, LocalDate.of(2026, 1, 1)),
                strosek("5.00", "  ", LocalDate.of(2026, 1, 2)),
                strosek(null, "Hrana", LocalDate.of(2026, 1, 3))));

        List<KategorijaStatistika> rezultat = statistikaService.poraboPoKategorijah(uporabnik, OD, DO);

        assertEquals(1, rezultat.size());
        assertEquals(StatistikaService.BREZ_KATEGORIJE, rezultat.get(0).getKategorija());
        assertEquals(2, rezultat.get(0).getSteviloStroskov());
        assertEquals(0, bd("10.00").compareTo(rezultat.get(0).getSkupaj()));
        assertEquals(bd("100.00"), rezultat.get(0).getDelez());
    }

    // Robni scenarij: obdobje brez stroškov vrne prazen seznam, ne napake (AC-04)
    @Test
    @DisplayName("Prazno obdobje vrne prazen seznam")
    void poraboPoKategorijah_praznoObdobje_vrnePrazenSeznam() {
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, OD, DO)).thenReturn(List.of());

        assertTrue(statistikaService.poraboPoKategorijah(uporabnik, OD, DO).isEmpty());
    }

    // Negativni scenarij: začetni datum za končnim vrže napako, baza se ne kliče (AC-05)
    @Test
    @DisplayName("Začetni datum za končnim vrže IllegalArgumentException")
    void poraboPoKategorijah_odZaDo_vrzeNapako() {
        IllegalArgumentException napaka = assertThrows(IllegalArgumentException.class,
                () -> statistikaService.poraboPoKategorijah(uporabnik, DO, OD));

        assertEquals("Začetni datum ne sme biti za končnim datumom.", napaka.getMessage());
        verifyNoInteractions(strosekRepository);
    }

    // ---------- N2: poraba po mesecih ----------

    // Pozitivni scenarij: vsak mesec v obdobju, tudi meseci brez stroškov z 0 € (AC-02)
    @Test
    @DisplayName("Poraba po mesecih vključi tudi mesece brez stroškov")
    void poraboPoMesecih_mesecBrezStroskov_vrneNic() {
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, OD, DO)).thenReturn(List.of(
                strosek("10.00", "Hrana", LocalDate.of(2026, 1, 31)),
                strosek("5.50", "Hrana", LocalDate.of(2026, 1, 1)),
                strosek("7.00", "Prevoz", LocalDate.of(2026, 3, 1))));

        List<MesecStatistika> rezultat = statistikaService.poraboPoMesecih(uporabnik, OD, DO);

        assertEquals(3, rezultat.size());
        assertEquals(JANUAR, rezultat.get(0).getMesec());
        assertEquals(0, bd("15.50").compareTo(rezultat.get(0).getSkupaj()));
        assertEquals(FEBRUAR, rezultat.get(1).getMesec());
        assertEquals(0, BigDecimal.ZERO.compareTo(rezultat.get(1).getSkupaj()));
        assertEquals(YearMonth.of(2026, 3), rezultat.get(2).getMesec());
        assertEquals(0, bd("7.00").compareTo(rezultat.get(2).getSkupaj()));
    }

    // Robni scenarij: obdobje čez prelom leta vrne mesece naraščajoče
    @Test
    @DisplayName("Obdobje čez novo leto vrne mesece po vrsti")
    void poraboPoMesecih_cezNovoLeto_vrneNarascajoce() {
        LocalDate od = LocalDate.of(2025, 11, 15);
        LocalDate doDatuma = LocalDate.of(2026, 1, 10);
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, od, doDatuma)).thenReturn(List.of());

        List<MesecStatistika> rezultat = statistikaService.poraboPoMesecih(uporabnik, od, doDatuma);

        assertEquals(List.of(YearMonth.of(2025, 11), YearMonth.of(2025, 12), YearMonth.of(2026, 1)),
                rezultat.stream().map(MesecStatistika::getMesec).toList());
    }

    // Negativni scenarij: manjkajoč datum vrže napako (AC-05)
    @Test
    @DisplayName("Manjkajoč datum vrže IllegalArgumentException")
    void poraboPoMesecih_manjkaDatum_vrzeNapako() {
        IllegalArgumentException napaka = assertThrows(IllegalArgumentException.class,
                () -> statistikaService.poraboPoMesecih(uporabnik, null, DO));

        assertEquals("Začetni in končni datum sta obvezna.", napaka.getMessage());
        verifyNoInteractions(strosekRepository);
    }

    // ---------- N3: primerjava dveh mesecev ----------

    // Pozitivni scenarij: poraba v obeh mesecih, razlika in sprememba v %; pri 0 € je % null (AC-03)
    @Test
    @DisplayName("Primerjava mesecev izračuna razliko in % spremembo")
    void primerjajMeseca_dvaMeseca_vrneRazlikoInSpremembo() {
        when(strosekRepository.findByUporabnikAndDatumBetween(
                uporabnik, JANUAR.atDay(1), JANUAR.atEndOfMonth())).thenReturn(List.of(
                strosek("40.00", "Hrana", LocalDate.of(2026, 1, 5)),
                strosek("20.00", "Prevoz", LocalDate.of(2026, 1, 10))));
        when(strosekRepository.findByUporabnikAndDatumBetween(
                uporabnik, FEBRUAR.atDay(1), FEBRUAR.atEndOfMonth())).thenReturn(List.of(
                strosek("15.00", "Hrana", LocalDate.of(2026, 2, 3)),
                strosek("12.50", "Zabava", LocalDate.of(2026, 2, 14))));

        List<PrimerjavaKategorije> rezultat = statistikaService.primerjajMeseca(uporabnik, JANUAR, FEBRUAR);

        assertEquals(List.of("Hrana", "Prevoz", "Zabava"),
                rezultat.stream().map(PrimerjavaKategorije::getKategorija).toList());

        PrimerjavaKategorije hrana = rezultat.get(0);
        assertEquals(0, bd("-25.00").compareTo(hrana.getRazlika()));
        assertEquals(bd("-62.50"), hrana.getSpremembaOdstotek());

        PrimerjavaKategorije prevoz = rezultat.get(1);
        assertEquals(0, BigDecimal.ZERO.compareTo(prevoz.getPorabaDrugiMesec()));
        assertEquals(bd("-100.00"), prevoz.getSpremembaOdstotek());

        PrimerjavaKategorije zabava = rezultat.get(2);
        assertEquals(0, BigDecimal.ZERO.compareTo(zabava.getPorabaPrviMesec()));
        assertEquals(0, bd("12.50").compareTo(zabava.getRazlika()));
        assertNull(zabava.getSpremembaOdstotek());
    }

    // Robni scenarij: oba meseca brez stroškov vrneta prazen seznam (AC-04)
    @Test
    @DisplayName("Primerjava brez stroškov vrne prazen seznam")
    void primerjajMeseca_brezStroskov_vrnePrazenSeznam() {
        when(strosekRepository.findByUporabnikAndDatumBetween(
                uporabnik, JANUAR.atDay(1), JANUAR.atEndOfMonth())).thenReturn(List.of());
        when(strosekRepository.findByUporabnikAndDatumBetween(
                uporabnik, FEBRUAR.atDay(1), FEBRUAR.atEndOfMonth())).thenReturn(List.of());

        assertTrue(statistikaService.primerjajMeseca(uporabnik, JANUAR, FEBRUAR).isEmpty());
    }

    // Negativni scenarij: manjkajoč mesec vrže napako (AC-05)
    @Test
    @DisplayName("Manjkajoč mesec vrže IllegalArgumentException")
    void primerjajMeseca_manjkaMesec_vrzeNapako() {
        IllegalArgumentException napaka = assertThrows(IllegalArgumentException.class,
                () -> statistikaService.primerjajMeseca(uporabnik, JANUAR, null));

        assertEquals("Izbrati je treba oba meseca.", napaka.getMessage());
        verifyNoInteractions(strosekRepository);
    }
}
