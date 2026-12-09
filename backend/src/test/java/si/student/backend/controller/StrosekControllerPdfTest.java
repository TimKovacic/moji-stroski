package si.student.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

// Unit testi za izvoz stroškovnega poročila v PDF.
@ExtendWith(MockitoExtension.class)
class StrosekControllerPdfTest {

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

    // Pozitivni scenarij: izbrana kategorija vrne PDF in ustrezno priponko.
    @Test
    @DisplayName("Izvoz PDF filtrira stroške po kategoriji")
    void izvoziPdf_izbranaKategorija_vrnePdf() {
        // Arrange: za uporabnika je v obdobju najden strošek iz kategorije Hrana.
        pripraviPrijavljenegaUporabnika();
        when(strosekRepository.findByUporabnikAndDatumBetweenAndKategorija(
                uporabnik, OD, DO, "Hrana"))
                .thenReturn(List.of(new Strosek(
                        "Živila", new BigDecimal("12.50"), "Hrana", OD)));

        // Act: izvozimo PDF za kategorijo Hrana.
        var odgovor = strosekController.izvoziPdf(OD, DO, "Hrana", seja);

        // Assert: PDF ima pričakovano vrsto in ime datoteke; uporabljena je kategorijska poizvedba.
        assertEquals(MediaType.APPLICATION_PDF, odgovor.getHeaders().getContentType());
        assertEquals("attachment; filename=porocilo-o-stroskih.pdf",
                odgovor.getHeaders().getFirst("Content-Disposition"));
        assertNotNull(odgovor.getBody());
        verify(strosekRepository).findByUporabnikAndDatumBetweenAndKategorija(
                uporabnik, OD, DO, "Hrana");
    }

    // Negativni scenarij: brez stroškov v obdobju poročila ni mogoče ustvariti.
    @Test
    @DisplayName("Izvoz PDF zavrne prazno poročilo")
    void izvoziPdf_brezStroskov_vrzeNapako() {
        // Arrange: prijavljeni uporabnik v izbrani kategoriji nima stroškov.
        pripraviPrijavljenegaUporabnika();
        when(strosekRepository.findByUporabnikAndDatumBetweenAndKategorija(
                uporabnik, OD, DO, "Hrana")).thenReturn(List.of());

        // Act: poskusimo izvoziti prazno poročilo.
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> strosekController.izvoziPdf(OD, DO, "Hrana", seja));

        // Assert: vrne HTTP 400, ker rezultat ne vsebuje stroškov.
        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verify(strosekRepository).findByUporabnikAndDatumBetweenAndKategorija(
                uporabnik, OD, DO, "Hrana");
    }
}
