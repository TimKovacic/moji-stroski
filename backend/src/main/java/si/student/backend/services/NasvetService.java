package si.student.backend.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import si.student.backend.repository.NasvetRepository;
import si.student.backend.repository.OsebaRepository;
import si.student.backend.repository.PartnerstvoRepository;

// Poslovna logika za nasvete finančnega svetovalca (PU-08)
@Service
public class NasvetService {

    public static final int NAJVECJA_DOLZINA = 1000;

    private final NasvetRepository nasvetRepository;
    private final OsebaRepository osebaRepository;
    private final PartnerstvoRepository partnerstvoRepository;

    public NasvetService(
            NasvetRepository nasvetRepository,
            OsebaRepository osebaRepository,
            PartnerstvoRepository partnerstvoRepository) {
        this.nasvetRepository = nasvetRepository;
        this.osebaRepository = osebaRepository;
        this.partnerstvoRepository = partnerstvoRepository;
    }

    // Svetovalec doda nov nasvet svoji stranki
    @Transactional
    public NasvetPregled ustvariNasvet(Oseba prijavljenaOseba, Long uporabnikId, NasvetVnos vnos) {
        FinancniSvetovalec svetovalec = preveriSvetovalca(prijavljenaOseba);
        Uporabnik stranka = pridobiStranko(svetovalec, uporabnikId);
        Pomembnost pomembnost = preveriPodatke(vnos);

        Nasvet nasvet = new Nasvet();
        nasvet.setVsebina(vnos.getVsebina().trim());
        nasvet.setPomembnost(pomembnost);
        nasvet.setDatumUstvarjanja(LocalDateTime.now());
        nasvet.setUporabnik(stranka);
        nasvet.setSvetovalec(svetovalec);

        return new NasvetPregled(nasvetRepository.save(nasvet));
    }

    // Svetovalec pregleda nasvete, ki jih je dal stranki
    @Transactional(readOnly = true)
    public List<NasvetPregled> nasvetiStranke(Oseba prijavljenaOseba, Long uporabnikId) {
        FinancniSvetovalec svetovalec = preveriSvetovalca(prijavljenaOseba);
        Uporabnik stranka = pridobiStranko(svetovalec, uporabnikId);
        return pretvoriVPregled(nasvetRepository.findByUporabnikOrderByDatumUstvarjanjaDesc(stranka));
    }

    // Uporabnik vidi svoje nasvete
    @Transactional(readOnly = true)
    public List<NasvetPregled> mojiNasveti(Oseba prijavljenaOseba) {
        if (!(prijavljenaOseba instanceof Uporabnik uporabnik)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Nasveti so na voljo samo uporabnikom."
            );
        }
        return pretvoriVPregled(nasvetRepository.findByUporabnikOrderByDatumUstvarjanjaDesc(uporabnik));
    }

    // Svetovalec izbriše svoj nasvet
    @Transactional
    public void izbrisiNasvet(Oseba prijavljenaOseba, Long nasvetId) {
        FinancniSvetovalec svetovalec = preveriSvetovalca(prijavljenaOseba);
        Nasvet nasvet = nasvetRepository.findByIdAndSvetovalec(nasvetId, svetovalec)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nasvet ni najden."
                ));
        nasvetRepository.delete(nasvet);
    }

    // Preveri vsebino in pomembnost nasveta
    private Pomembnost preveriPodatke(NasvetVnos vnos) {
        if (vnos == null || vnos.getVsebina() == null || vnos.getVsebina().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vsebina nasveta je obvezna."
            );
        }

        if (vnos.getVsebina().trim().length() > NAJVECJA_DOLZINA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nasvet je lahko dolg največ " + NAJVECJA_DOLZINA + " znakov."
            );
        }

        if (vnos.getPomembnost() == null || vnos.getPomembnost().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Izberite pomembnost nasveta."
            );
        }

        try {
            return Pomembnost.valueOf(vnos.getPomembnost().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pomembnost mora biti NIZKA, SREDNJA ali VISOKA."
            );
        }
    }

    private FinancniSvetovalec preveriSvetovalca(Oseba oseba) {
        if (!(oseba instanceof FinancniSvetovalec svetovalec)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Nasvete lahko dodaja samo finančni svetovalec."
            );
        }
        return svetovalec;
    }

    // Preveri, da uporabnik obstaja in je stranka prijavljenega svetovalca
    private Uporabnik pridobiStranko(FinancniSvetovalec svetovalec, Long uporabnikId) {
        Uporabnik uporabnik = osebaRepository.findById(uporabnikId)
                .filter(Uporabnik.class::isInstance)
                .map(Uporabnik.class::cast)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Uporabnik ne obstaja več."
                ));

        if (partnerstvoRepository.findByUporabnikAndSvetovalec(uporabnik, svetovalec).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ta uporabnik ni vaša stranka."
            );
        }

        return uporabnik;
    }

    private List<NasvetPregled> pretvoriVPregled(List<Nasvet> nasveti) {
        List<NasvetPregled> rezultat = new ArrayList<>();
        for (Nasvet nasvet : nasveti) {
            rezultat.add(new NasvetPregled(nasvet));
        }
        return rezultat;
    }
}