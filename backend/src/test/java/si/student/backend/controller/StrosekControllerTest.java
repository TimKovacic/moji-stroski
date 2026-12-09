package si.student.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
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
import si.student.backend.repository.StrosekRepository;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.SejaService;
import si.student.backend.services.Strosek;
import si.student.backend.services.Uporabnik;
import si.student.backend.services.Vloga;

// Unit testi za povezovanje stroška s prijavljenim uporabnikom.
@ExtendWith(MockitoExtension.class)
class StrosekControllerTest {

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

    // Pozitivni robni scenarij: ID in lastnik iz vnosa se zamenjata s prijavljenim uporabnikom.
    @Test
    @DisplayName("Dodajanje stroška prezre ID in lastnika iz vnosa")
    void dodajStrosek_nezaupanjaVredenVnos_povezePrijavljenegaUporabnika() {
        // Arrange: vnos vsebuje ponarejen ID in drugega lastnika.
        pripraviPrijavljenegaUporabnika();
        Uporabnik drugUporabnik = new Uporabnik("Miha", "Kovač", "miha@example.com", "geslo");
        Strosek vnos = new Strosek(
                "Kava", new BigDecimal("2.40"), "Hrana", LocalDate.of(2026, 3, 5));
        vnos.setId(99L);
        vnos.setUporabnik(drugUporabnik);
        when(strosekRepository.save(vnos)).thenAnswer(klic -> klic.getArgument(0));

        // Act: shrani strošek v uporabnikovo sejo.
        Strosek rezultat = strosekController.dodajStrosek(vnos, seja);

        // Assert: kontroler odstrani vhodni ID in pripne prijavljenega uporabnika.
        assertNull(rezultat.getId());
        assertSame(uporabnik, rezultat.getUporabnik());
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

    // Negativni scenarij: seja svetovalca ne sme dodajati stroška kot običajen uporabnik.
    @Test
    @DisplayName("Dodajanje stroška zavrne prijavljenega svetovalca")
    void dodajStrosek_svetovalec_vrzeNapako() {
        // Arrange: seja predstavlja svetovalca, ki nima uporabniške vloge.
        PrijavljenaOseba svetovalec = new PrijavljenaOseba(
                8L, "Tina", "Svetovalec", "tina@example.com", Vloga.SVETOVALEC);
        when(sejaService.pridobiPrijavljenoOsebo(seja)).thenReturn(svetovalec);
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Ta funkcionalnost je namenjena običajnim uporabnikom."))
                .when(sejaService).preveriAliJeUporabnik(svetovalec);

        // Act: poskus dodajanja stroška mora biti zavrnjen.
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> strosekController.dodajStrosek(new Strosek(), seja));

        // Assert: svetovalčev strošek se ne shrani.
        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        verifyNoInteractions(strosekRepository);
    }
}
