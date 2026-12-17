package si.student.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import si.student.backend.repository.OsebaRepository;
import si.student.backend.services.KategorijaStatistika;
import si.student.backend.services.MesecStatistika;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.PrimerjavaKategorije;
import si.student.backend.services.SejaService;
import si.student.backend.services.StatistikaService;
import si.student.backend.services.Uporabnik;
import si.student.backend.services.Vloga;

// Unit testi za StatistikaController (N4): prijava, preslikava napak v 400 in klic servisa.
@ExtendWith(MockitoExtension.class)
class StatistikaControllerTest {

    @Mock
    private StatistikaService statistikaService;

    @Mock
    private OsebaRepository osebaRepository;

    @Mock
    private SejaService sejaService;

    @InjectMocks
    private StatistikaController statistikaController;

    private HttpSession seja;
    private Uporabnik uporabnik;
    private PrijavljenaOseba prijavljenaOseba;

    private static final LocalDate OD = LocalDate.of(2026, 1, 1);
    private static final LocalDate DO = LocalDate.of(2026, 3, 31);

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

    // Pozitivni scenarij: kontroler vrne rezultat servisa za prijavljenega uporabnika.
    @Test
    @DisplayName("Poraba po kategorijah vrne rezultat servisa za prijavljenega uporabnika")
    void poKategorijah_prijavljenUporabnik_vrneRezultat() {
        pripraviPrijavljenegaUporabnika();
        List<KategorijaStatistika> pricakovano = List.of(new KategorijaStatistika(
                "Hrana", new BigDecimal("50.00"), 2, new BigDecimal("100.00")));
        when(statistikaService.poraboPoKategorijah(uporabnik, OD, DO)).thenReturn(pricakovano);

        List<KategorijaStatistika> rezultat = statistikaController.poKategorijah(OD, DO, seja);

        assertSame(pricakovano, rezultat);
    }

    // Pozitivni scenarij: poraba po mesecih se posreduje iz servisa.
    @Test
    @DisplayName("Poraba po mesecih vrne rezultat servisa")
    void poMesecih_prijavljenUporabnik_vrneRezultat() {
        pripraviPrijavljenegaUporabnika();
        List<MesecStatistika> pricakovano = List.of(
                new MesecStatistika(YearMonth.of(2026, 1), BigDecimal.ZERO));
        when(statistikaService.poraboPoMesecih(uporabnik, OD, DO)).thenReturn(pricakovano);

        List<MesecStatistika> rezultat = statistikaController.poMesecih(OD, DO, seja);

        assertSame(pricakovano, rezultat);
    }

    // Pozitivni scenarij: primerjava dveh mesecev se posreduje iz servisa.
    @Test
    @DisplayName("Primerjava mesecev vrne rezultat servisa")
    void primerjava_prijavljenUporabnik_vrneRezultat() {
        pripraviPrijavljenegaUporabnika();
        YearMonth jan = YearMonth.of(2026, 1);
        YearMonth feb = YearMonth.of(2026, 2);
        List<PrimerjavaKategorije> pricakovano = List.of(new PrimerjavaKategorije(
                "Hrana", BigDecimal.ZERO, new BigDecimal("10.00"), new BigDecimal("10.00"), null));
        when(statistikaService.primerjajMeseca(uporabnik, jan, feb)).thenReturn(pricakovano);

        List<PrimerjavaKategorije> rezultat = statistikaController.primerjava(jan, feb, seja);

        assertSame(pricakovano, rezultat);
    }

    // Negativni scenarij: neveljavno obdobje iz servisa se preslika v HTTP 400.
    @Test
    @DisplayName("Začetni datum za končnim vrne 400")
    void poKategorijah_napacnoObdobje_vrne400() {
        pripraviPrijavljenegaUporabnika();
        when(statistikaService.poraboPoKategorijah(uporabnik, DO, OD)).thenThrow(
                new IllegalArgumentException("Začetni datum ne sme biti za končnim datumom."));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> statistikaController.poKategorijah(DO, OD, seja));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertEquals("Začetni datum ne sme biti za končnim datumom.", napaka.getReason());
    }

    // Negativni scenarij: manjkajoč mesec se preslika v HTTP 400.
    @Test
    @DisplayName("Primerjava brez meseca vrne 400")
    void primerjava_manjkaMesec_vrne400() {
        pripraviPrijavljenegaUporabnika();
        YearMonth jan = YearMonth.of(2026, 1);
        when(statistikaService.primerjajMeseca(uporabnik, jan, null)).thenThrow(
                new IllegalArgumentException("Izbrati je treba oba meseca."));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> statistikaController.primerjava(jan, null, seja));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
    }

    // Negativni scenarij: neprijavljena seja vrne 401, servis se ne kliče.
    @Test
    @DisplayName("Neprijavljen uporabnik dobi 401")
    void poMesecih_neprijavljenaSeja_vrne401() {
        when(sejaService.pridobiPrijavljenoOsebo(seja)).thenThrow(
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Uporabnik ni prijavljen."));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> statistikaController.poMesecih(OD, DO, seja));

        assertEquals(HttpStatus.UNAUTHORIZED, napaka.getStatusCode());
        verifyNoInteractions(statistikaService);
    }

    // Negativni scenarij: svetovalec nima dostopa do statistike uporabnika (403).
    @Test
    @DisplayName("Svetovalec dobi 403")
    void poKategorijah_svetovalec_vrne403() {
        PrijavljenaOseba svetovalec = new PrijavljenaOseba(
                8L, "Tina", "Svetovalec", "tina@example.com", Vloga.SVETOVALEC);
        when(sejaService.pridobiPrijavljenoOsebo(seja)).thenReturn(svetovalec);
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Ta funkcionalnost je namenjena običajnim uporabnikom."))
                .when(sejaService).preveriAliJeUporabnik(svetovalec);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> statistikaController.poKategorijah(OD, DO, seja));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        verifyNoInteractions(statistikaService);
    }
}
