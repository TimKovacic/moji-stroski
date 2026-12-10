package si.student.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import si.student.backend.repository.NasvetRepository;
import si.student.backend.repository.OsebaRepository;
import si.student.backend.repository.PartnerstvoRepository;

// Vsi trije repozitoriji so nadomeščeni z mocki, zato testi ne potrebujejo podatkovne baze.
// Testiramo samo poslovno logiko v NasvetService: preverjanje vnosa, vloge in partnerstva.
@ExtendWith(MockitoExtension.class)
class NasvetServiceTest {

    private static final Long ID_STRANKE = 1L;

    @Mock
    private NasvetRepository nasvetRepository;

    @Mock
    private OsebaRepository osebaRepository;

    @Mock
    private PartnerstvoRepository partnerstvoRepository;

    @InjectMocks
    private NasvetService nasvetService;

    private FinancniSvetovalec svetovalec;
    private Uporabnik stranka;
    private NasvetVnos vnos;

    @BeforeEach
    void pripraviPodatke() {
        svetovalec = new FinancniSvetovalec("Sara", "Horvat", "sara@test.si", "zakodirano");
        stranka = new Uporabnik("Ana", "Novak", "ana@test.si", "zakodirano");

        vnos = new NasvetVnos();
        vnos.setVsebina("Stroški za hrano so presegli proračun.");
        vnos.setPomembnost("VISOKA");
    }

    // Pomožna metoda: stranka obstaja v bazi in je povezana s svetovalcem
    private void strankaJePovezanaSSvetovalcem() {
        when(osebaRepository.findById(ID_STRANKE)).thenReturn(Optional.of(stranka));
        when(partnerstvoRepository.findByUporabnikAndSvetovalec(stranka, svetovalec))
                .thenReturn(Optional.of(new Partnerstvo()));
    }

    // Pozitivni scenarij: svetovalec doda nasvet svoji stranki.
    // Preverimo, da se v bazo shrani očiščena vsebina, pravilna pomembnost (tudi če je
    // poslana z malimi črkami), datum nastanka ter pravi prejemnik in avtor.
    @Test
    @DisplayName("Svetovalec uspešno doda nasvet svoji stranki")
    void ustvariNasvet_veljavniPodatki_shraniNasvet() {
        strankaJePovezanaSSvetovalcem();
        vnos.setVsebina("   Stroški za hrano so presegli proračun.   ");
        vnos.setPomembnost("visoka");
        when(nasvetRepository.save(any(Nasvet.class))).thenAnswer(klic -> klic.getArgument(0));

        NasvetPregled rezultat = nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos);

        // Preverimo, kaj je dejansko šlo v bazo
        ArgumentCaptor<Nasvet> shranjen = ArgumentCaptor.forClass(Nasvet.class);
        verify(nasvetRepository).save(shranjen.capture());
        Nasvet nasvet = shranjen.getValue();
        assertEquals("Stroški za hrano so presegli proračun.", nasvet.getVsebina());
        assertEquals(Pomembnost.VISOKA, nasvet.getPomembnost());
        assertSame(stranka, nasvet.getUporabnik());
        assertSame(svetovalec, nasvet.getSvetovalec());
        assertNotNull(nasvet.getDatumUstvarjanja());

        // Preverimo še, kaj se vrne frontendu (ime avtorja namesto celotne entitete)
        assertEquals("Sara Horvat", rezultat.getSvetovalec());
        assertEquals(Pomembnost.VISOKA, rezultat.getPomembnost());
    }

    // Negativni scenarij: prazna vsebina (null, "", samo presledki ali tabulator) se zavrne.
    // Nasvet se ne sme shraniti, uporabnik dobi napako 400 z jasnim sporočilom.
    @ParameterizedTest(name = "neveljavna vsebina: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void ustvariNasvet_praznaVsebina_vrzeNapako(String vsebina) {
        strankaJePovezanaSSvetovalcem();
        vnos.setVsebina(vsebina);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals("Vsebina nasveta je obvezna.", napaka.getReason());
        verify(nasvetRepository, never()).save(any());
    }

    // Mejni primeri dolžine: 1000 znakov je še dovoljenih, 1001 ne več.
    // Pri dovoljeni dolžini se nasvet shrani, pri predolgi pa vrne napako 400.
    @ParameterizedTest(name = "dolžina {0} znakov -> dovoljeno: {1}")
    @CsvSource({
            "1, true",
            "1000, true",
            "1001, false"
    })
    void ustvariNasvet_dolzinaVsebine_mejniPrimeri(int dolzina, boolean dovoljeno) {
        strankaJePovezanaSSvetovalcem();
        vnos.setVsebina("a".repeat(dolzina));

        if (dovoljeno) {
            when(nasvetRepository.save(any(Nasvet.class))).thenAnswer(klic -> klic.getArgument(0));

            NasvetPregled rezultat = nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos);

            assertEquals(dolzina, rezultat.getVsebina().length());
        } else {
            ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                    () -> nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos));

            assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
            verify(nasvetRepository, never()).save(any());
        }
    }

    // Negativni scenarij: manjkajoča ali neznana pomembnost se zavrne z napako 400.
    // Dovoljene so samo vrednosti NIZKA, SREDNJA in VISOKA.
    @ParameterizedTest(name = "neveljavna pomembnost: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"NUJNO", "srednje", "3"})
    void ustvariNasvet_neveljavnaPomembnost_vrzeNapako(String pomembnost) {
        strankaJePovezanaSSvetovalcem();
        vnos.setPomembnost(pomembnost);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verify(nasvetRepository, never()).save(any());
    }

    // Negativni scenarij: svetovalec ne sme dati nasveta uporabniku, ki ni njegova stranka.
    // Pričakujemo napako 403 in nobenega zapisa v bazo.
    @Test
    @DisplayName("Nasvet uporabniku, ki ni stranka svetovalca, je zavrnjen")
    void ustvariNasvet_uporabnikNiStranka_vrzeNapako() {
        when(osebaRepository.findById(ID_STRANKE)).thenReturn(Optional.of(stranka));
        when(partnerstvoRepository.findByUporabnikAndSvetovalec(stranka, svetovalec))
                .thenReturn(Optional.empty());

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        assertEquals("Ta uporabnik ni vaša stranka.", napaka.getReason());
        verify(nasvetRepository, never()).save(any());
    }

    // Negativni scenarij: nasvet za uporabnika, ki ne obstaja (več), vrne napako 404.
    // Tudi če ID pripada drugemu svetovalcu (ne uporabniku), ga obravnavamo kot neobstoječega.
    @ParameterizedTest(name = "oseba z ID-jem ni uporabnik: {0}")
    @ValueSource(booleans = {true, false})
    void ustvariNasvet_uporabnikNeObstaja_vrzeNapako(boolean idPripadaSvetovalcu) {
        Optional<Oseba> najdena = idPripadaSvetovalcu
                ? Optional.of(new FinancniSvetovalec("Marko", "Golob", "marko@test.si", "x"))
                : Optional.empty();
        when(osebaRepository.findById(ID_STRANKE)).thenReturn(najdena);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> nasvetService.ustvariNasvet(svetovalec, ID_STRANKE, vnos));

        assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
        assertEquals("Uporabnik ne obstaja več.", napaka.getReason());
        verify(nasvetRepository, never()).save(any());
    }

    // Negativni scenarij: navaden uporabnik ne sme dodajati nasvetov (napaka 403).
    // Preverjanje vloge se zgodi pred vsem ostalim, zato se baza sploh ne kliče.
    @Test
    @DisplayName("Navaden uporabnik ne more dodati nasveta")
    void ustvariNasvet_prijavljenUporabnikNiSvetovalec_vrzeNapako() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> nasvetService.ustvariNasvet(stranka, ID_STRANKE, vnos));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        verify(osebaRepository, never()).findById(any());
        verify(nasvetRepository, never()).save(any());
    }

    // Pozitivni scenarij: uporabnik vidi svoje nasvete v vrstnem redu, ki ga vrne baza
    // (od najnovejšega naprej), vsak z imenom avtorja.
    @Test
    @DisplayName("Uporabnik vidi svoje nasvete z imenom svetovalca")
    void mojiNasveti_uporabnikImaNasvete_vrneSeznam() {
        Nasvet novejsi = ustvariNasvet("Varčuj 10 % plače.", Pomembnost.SREDNJA,
                LocalDateTime.of(2026, 12, 3, 11, 0));
        Nasvet starejsi = ustvariNasvet("Razmisli o letni vozovnici.", Pomembnost.NIZKA,
                LocalDateTime.of(2026, 11, 26, 9, 0));
        when(nasvetRepository.findByUporabnikOrderByDatumUstvarjanjaDesc(stranka))
                .thenReturn(List.of(novejsi, starejsi));

        List<NasvetPregled> rezultat = nasvetService.mojiNasveti(stranka);

        assertEquals(2, rezultat.size());
        assertEquals("Varčuj 10 % plače.", rezultat.get(0).getVsebina());
        assertEquals(Pomembnost.NIZKA, rezultat.get(1).getPomembnost());
        assertEquals("Sara Horvat", rezultat.get(0).getSvetovalec());
    }

    // Negativni scenarij: svetovalec ne more brati "mojih nasvetov" (to je pogled uporabnika).
    @Test
    @DisplayName("Svetovalec nima dostopa do pogleda Moji nasveti")
    void mojiNasveti_svetovalec_vrzeNapako() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> nasvetService.mojiNasveti(svetovalec));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
    }

    // Pozitivni in negativni scenarij brisanja: svetovalec lahko izbriše samo svoj nasvet.
    // Če nasvet ni njegov, ga repozitorij ne najde -> napaka 404 in nič se ne izbriše.
    @ParameterizedTest(name = "nasvet je od tega svetovalca: {0}")
    @ValueSource(booleans = {true, false})
    void izbrisiNasvet_glede_na_avtorja(boolean jeAvtor) {
        Nasvet nasvet = ustvariNasvet("Nasvet", Pomembnost.NIZKA, LocalDateTime.now());
        when(nasvetRepository.findByIdAndSvetovalec(7L, svetovalec))
                .thenReturn(jeAvtor ? Optional.of(nasvet) : Optional.empty());

        if (jeAvtor) {
            nasvetService.izbrisiNasvet(svetovalec, 7L);

            verify(nasvetRepository).delete(nasvet);
        } else {
            ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                    () -> nasvetService.izbrisiNasvet(svetovalec, 7L));

            assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
            verify(nasvetRepository, never()).delete(any());
        }
    }

    // Pomožna metoda za pripravo nasveta, ki ga je stranki napisala svetovalka Sara
    private Nasvet ustvariNasvet(String vsebina, Pomembnost pomembnost, LocalDateTime datum) {
        Nasvet nasvet = new Nasvet();
        nasvet.setVsebina(vsebina);
        nasvet.setPomembnost(pomembnost);
        nasvet.setDatumUstvarjanja(datum);
        nasvet.setUporabnik(stranka);
        nasvet.setSvetovalec(svetovalec);
        return nasvet;
    }
}