package si.student.backend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.student.backend.repository.ProracunRepository;
import si.student.backend.repository.StrosekRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Unit testi za proračune po kategorijah. Repozitorija sta nadomeščena z mockoma.
@ExtendWith(MockitoExtension.class)
class ProracunServiceTest {

    private static final LocalDate ZACETEK = LocalDate.of(2026, 12, 1);
    private static final LocalDate KONEC = LocalDate.of(2026, 12, 31);

    @Mock
    private ProracunRepository proracunRepository;

    @Mock
    private StrosekRepository strosekRepository;

    @InjectMocks
    private ProracunService proracunService;

    private Uporabnik uporabnik;
    private Proracun proracun;

    // Pred vsakim testom pripravimo veljaven proračun za 100 €
    @BeforeEach
    void pripraviProracun() {
        uporabnik = new Uporabnik("Janez", "Novak", "janez@student.si", "zakodirano");
        proracun = new Proracun();
        proracun.setKategorija("Hrana");
        proracun.setZnesek(new BigDecimal("100"));
        proracun.setDatumZacetka(ZACETEK);
        proracun.setDatumKonca(KONEC);
    }

    // Pozitivni scenarij: veljaven proračun se shrani in pripada prijavljenemu uporabniku
    @Test
    @DisplayName("Veljaven proračun se shrani")
    void ustvariProracun_veljavniPodatki_shrani() {
        when(proracunRepository.save(proracun)).thenReturn(proracun);

        Proracun rezultat = proracunService.ustvariProracun(proracun, uporabnik);

        assertSame(uporabnik, rezultat.getUporabnik());
        verify(proracunRepository).save(proracun);
    }

    // Negativni scenarij: znesek 0 ali manj ni dovoljen
    @ParameterizedTest(name = "neveljaven znesek: {0}")
    @ValueSource(strings = {"0", "-50"})
    void ustvariProracun_neveljavenZnesek_vrzeNapako(String znesek) {
        proracun.setZnesek(new BigDecimal(znesek));

        assertThrows(IllegalArgumentException.class,
                () -> proracunService.ustvariProracun(proracun, uporabnik));

        verify(proracunRepository, never()).save(any());
    }

    // Negativni scenarij: obdobji iste kategorije se ne smeta prekrivati
    @Test
    @DisplayName("Prekrivajoč proračun je zavrnjen")
    void ustvariProracun_prekrivanje_vrzeNapako() {
        // Repozitorij sporoči, da proračun v tem obdobju že obstaja
        when(proracunRepository
                .existsByUporabnikAndKategorijaAndDatumZacetkaLessThanEqualAndDatumKoncaGreaterThanEqual(
                        uporabnik, "Hrana", KONEC, ZACETEK))
                .thenReturn(true);

        IllegalArgumentException napaka = assertThrows(IllegalArgumentException.class,
                () -> proracunService.ustvariProracun(proracun, uporabnik));

        assertEquals("Za to kategorijo že obstaja proračun v izbranem obdobju.", napaka.getMessage());
        verify(proracunRepository, never()).save(any());
    }

    // Mejne vrednosti: pod 80 % ni opozorila, od 80 % opozorilo, od 100 % preseženo
    @ParameterizedTest(name = "poraba {0} € od 100 €")
    @CsvSource({
            "79.99,",
            "80.00, Pozor!",
            "100.00, Proračun je presežen!",
            "120.00, Proračun je presežen!"
    })
    void pridobiOpozorilo_glede_na_porabo(String poraba, String pricakovanZacetek) {
        proracun.setUporabnik(uporabnik);
        when(strosekRepository.izracunajSkupnoPorabo(uporabnik, "Hrana", ZACETEK, KONEC))
                .thenReturn(new BigDecimal(poraba));

        String opozorilo = proracunService.pridobiOpozorilo(proracun);

        if (pricakovanZacetek == null) {
            assertNull(opozorilo);
        } else {
            assertTrue(opozorilo.startsWith(pricakovanZacetek));
        }
    }
}
