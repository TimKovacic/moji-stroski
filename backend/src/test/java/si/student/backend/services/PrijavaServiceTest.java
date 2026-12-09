package si.student.backend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import si.student.backend.repository.OsebaRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit testi za registracijo in prijavo. Baza in kodirnik gesel sta nadomeščena z mocki.
@ExtendWith(MockitoExtension.class)
class PrijavaServiceTest {

    @Mock
    private OsebaRepository osebaRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PrijavaService prijavaService;

    private PrijavaZahteva zahteva;

    // Pred vsakim testom pripravimo veljavno zahtevo za registracijo
    @BeforeEach
    void pripraviZahtevo() {
        zahteva = new PrijavaZahteva();
        zahteva.setIme("Janez");
        zahteva.setPriimek("Novak");
        zahteva.setEmail("janez@student.si");
        zahteva.setGeslo("varnogeslo123");
    }

    // Pozitivni scenarij: e-naslov se uredi, geslo zakodira, privzeta vloga je UPORABNIK
    @Test
    @DisplayName("Registracija z veljavnimi podatki shrani uporabnika")
    void registriraj_veljavniPodatki_shraniUporabnika() {
        zahteva.setEmail("  Janez@Student.SI ");
        when(passwordEncoder.encode("varnogeslo123")).thenReturn("zakodirano");
        when(osebaRepository.save(any(Oseba.class))).thenAnswer(klic -> klic.getArgument(0));

        PrijavljenaOseba rezultat = prijavaService.registriraj(zahteva);

        assertEquals("janez@student.si", rezultat.getEmail());
        assertEquals(Vloga.UPORABNIK, rezultat.getVloga());

        // Preverimo, kaj je dejansko šlo v bazo: zakodirano geslo, ne izvirno
        ArgumentCaptor<Oseba> shranjena = ArgumentCaptor.forClass(Oseba.class);
        verify(osebaRepository).save(shranjena.capture());
        assertEquals("zakodirano", shranjena.getValue().getGeslo());
        assertNotEquals("varnogeslo123", shranjena.getValue().getGeslo());
    }

    // Negativni scenarij: neveljavni e-naslovi se zavrnejo in nič se ne shrani
    @ParameterizedTest(name = "neveljaven e-naslov: {0}")
    @ValueSource(strings = {"janez.student.si", "janez@", "@student.si", "janez@student"})
    void registriraj_neveljavenEmail_vrzeNapako(String email) {
        zahteva.setEmail(email);

        assertThrows(IllegalArgumentException.class,
                () -> prijavaService.registriraj(zahteva));

        verify(osebaRepository, never()).save(any());
    }

    // Negativni scenarij: isti e-naslov se ne sme registrirati dvakrat
    @Test
    @DisplayName("Registracija z že obstoječim e-naslovom je zavrnjena")
    void registriraj_obstojecEmail_vrzeNapako() {
        when(osebaRepository.existsByEmail("janez@student.si")).thenReturn(true);

        IllegalArgumentException napaka = assertThrows(IllegalArgumentException.class,
                () -> prijavaService.registriraj(zahteva));

        assertEquals("Ta e-poštni naslov je že registriran.", napaka.getMessage());
        verify(osebaRepository, never()).save(any());
    }

    // Negativni scenarij: obstoječ uporabnik z napačnim geslom se ne more prijaviti
    @Test
    @DisplayName("Prijava z napačnim geslom je zavrnjena")
    void prijavi_napacnoGeslo_vrzeNapako() {
        Uporabnik uporabnik = new Uporabnik("Janez", "Novak", "janez@student.si", "zakodirano");
        when(osebaRepository.findByEmail("janez@student.si")).thenReturn(Optional.of(uporabnik));
        when(passwordEncoder.matches("napacno", "zakodirano")).thenReturn(false);

        IllegalArgumentException napaka = assertThrows(IllegalArgumentException.class,
                () -> prijavaService.prijavi("janez@student.si", "napacno"));

        assertEquals("Napačen e-poštni naslov ali geslo.", napaka.getMessage());
    }
}
