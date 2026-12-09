package si.student.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

import si.student.backend.repository.OsebaRepository;
import si.student.backend.repository.StrosekRepository;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.SejaService;
import si.student.backend.services.Strosek;
import si.student.backend.services.Uporabnik;
import si.student.backend.services.Vloga;

// Unit testi za izvoz PDF poročila in povezavo stroška s prijavljenim uporabnikom.
@ExtendWith(MockitoExtension.class)
class StrosekControllerTest {

    private static final LocalDate OD = LocalDate.of(2026, 1, 1);
    private static final LocalDate DO = LocalDate.of(2026, 1, 31);

    @Mock
    private StrosekRepository strosekRepository;

    @Mock
    private OsebaRepository osebaRepository;

    @Mock
    private SejaService sejaService;

    @InjectMocks
    private StrosekController strosekController;

    private HttpSession seja;
    private Uporabnik uporabnik;
    private PrijavljenaOseba prijavljenaOseba;

    // Pred vsakim testom pripravimo sejo in identiteto uporabnika.
    @BeforeEach
    void pripraviSejo() {
        seja = mock(HttpSession.class);
        uporabnik = new Uporabnik("Ana", "Novak", "ana@example.com", "geslo");
        prijavljenaOseba = new PrijavljenaOseba(
                7L, "Ana", "Novak", "ana@example.com", Vloga.UPORABNIK);
    }

    private void pripraviPrijavljenegaUporabnika() {
        when(sejaService.pridobiPrijavljenoOsebo(seja)).thenReturn(prijavljenaOseba);
        when(osebaRepository.findById(7L)).thenReturn(Optional.of(uporabnik));
    }

    // Pozitivni scenarij: veljavno obdobje in stroški ustvarijo PDF poročilo za uporabnika.
    @Test
    @DisplayName("Izvoz PDF za veljavno obdobje vrne PDF")
    void izvoziPdf_veljavnoObdobje_vrnePdf() {
        // Arrange: prijavljeni uporabnik ima strošek znotraj veljavnega obdobja.
        pripraviPrijavljenegaUporabnika();
        when(strosekRepository.findByUporabnikAndDatumBetween(uporabnik, OD, DO))
                .thenReturn(List.of(new Strosek(
                        "Živila", new BigDecimal("12.50"), "Hrana", OD)));

        // Act: izvozimo poročilo za vse kategorije.
        var odgovor = strosekController.izvoziPdf(OD, DO, null, seja);

        // Assert: odgovor vsebuje PDF in stroški so bili iskani za tega uporabnika.
        assertEquals(MediaType.APPLICATION_PDF, odgovor.getHeaders().getContentType());
        ByteArrayResource telo = odgovor.getBody();
        assertNotNull(telo);
        assertEquals("%PDF", new String(telo.getByteArray(), 0, 4,
                java.nio.charset.StandardCharsets.US_ASCII));
        verify(strosekRepository).findByUporabnikAndDatumBetween(uporabnik, OD, DO);
    }

    // Negativni scenarij: začetni datum po končnem datumu vrže HTTP 400.
    @Test
    @DisplayName("Izvoz PDF zavrne neveljaven datumski razpon")
    void izvoziPdf_neveljavenDatumskiRazpon_vrzeNapako() {
        // Arrange: začetni datum je kasnejši od končnega.
        pripraviPrijavljenegaUporabnika();

        // Act: poskus izvoza mora sprožiti HTTP 400.
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> strosekController.izvoziPdf(DO, OD, null, seja));

        // Assert: napačen razpon ne sproži poizvedbe za stroške.
        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verifyNoInteractions(strosekRepository);
    }

    // Pozitivni scenarij: nov strošek se shrani s povezavo na prijavljenega uporabnika.
    @Test
    @DisplayName("Dodajanje stroška ga poveže s prijavljenim uporabnikom")
    void dodajStrosek_prijavljenUporabnik_povezeUporabnika() {
        // Arrange: pripravi prijavljenega uporabnika in nov strošek brez lastnika.
        pripraviPrijavljenegaUporabnika();
        Strosek vnos = new Strosek(
                "Kava", new BigDecimal("2.40"), "Hrana", LocalDate.of(2026, 3, 5));
        when(strosekRepository.save(vnos)).thenAnswer(klic -> klic.getArgument(0));

        // Act: dodaj strošek prek kontrolerja.
        Strosek rezultat = strosekController.dodajStrosek(vnos, seja);

        // Assert: strošek pripada prijavljenemu uporabniku in je bil shranjen.
        assertSame(uporabnik, rezultat.getUporabnik());
        assertNull(rezultat.getId());
        verify(strosekRepository).save(vnos);
    }

    // Negativni scenarij: neprijavljena seja vrže HTTP 401 in strošek se ne shrani.
    @Test
    @DisplayName("Dodajanje stroška zavrne neprijavljeno sejo")
    void dodajStrosek_neprijavljenaSeja_vrzeNapako() {
        // Arrange: sejaService zavrne sejo brez prijavljene osebe.
        when(sejaService.pridobiPrijavljenoOsebo(seja)).thenThrow(
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Uporabnik ni prijavljen."));

        // Act: poskus dodajanja stroška mora sprožiti HTTP 401.
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> strosekController.dodajStrosek(new Strosek(), seja));

        // Assert: strošek se pri neprijavljeni seji ne shrani.
        assertEquals(HttpStatus.UNAUTHORIZED, napaka.getStatusCode());
        verifyNoInteractions(strosekRepository);
    }
}
