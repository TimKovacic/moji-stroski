package si.student.backend.services;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import si.student.backend.repository.OsebaRepository;

//Poslovna logika
@Service
public class PrijavaService {

    private final OsebaRepository osebaRepository;
    private final PasswordEncoder passwordEncoder;

    public PrijavaService(
            OsebaRepository osebaRepository,
            PasswordEncoder passwordEncoder) {
        this.osebaRepository = osebaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTRACIJA
    public PrijavljenaOseba registriraj(PrijavaZahteva zahteva) {

        if (zahteva.getIme() == null || zahteva.getIme().isBlank()
                || zahteva.getPriimek() == null || zahteva.getPriimek().isBlank()
                || zahteva.getEmail() == null || zahteva.getEmail().isBlank()
                || zahteva.getGeslo() == null || zahteva.getGeslo().length() < 8) {
            throw new IllegalArgumentException("Vsi podatki morajo biti pravilno izpolnjeni. Geslo mora imeti vsaj 8 znakov.");
        }

        String email = zahteva.getEmail().trim().toLowerCase();

        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("E-poštni naslov ni veljaven.");
        }

        if (osebaRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ta e-poštni naslov je že registriran.");
        }

        String zakodiranoGeslo = passwordEncoder.encode(zahteva.getGeslo());

        Vloga vloga = zahteva.getVloga() == null
                ? Vloga.UPORABNIK
                : zahteva.getVloga();

        Oseba oseba;
        if (vloga == Vloga.SVETOVALEC) {
            oseba = new FinancniSvetovalec(
                    zahteva.getIme().trim(),
                    zahteva.getPriimek().trim(),
                    email,
                    zakodiranoGeslo
            );
        } else {
            oseba = new Uporabnik(
                    zahteva.getIme().trim(),
                    zahteva.getPriimek().trim(),
                    email,
                    zakodiranoGeslo
            );
        }


        Oseba shranjenaOseba = osebaRepository.save(oseba);

        return pretvoriVPrijavljenoOsebo(shranjenaOseba);
    }

    // PRIJAVA
    public PrijavljenaOseba prijavi(String email, String geslo) {

        if (email == null || email.isBlank()
                || geslo == null || geslo.isBlank()) {
            throw new IllegalArgumentException("Vnesite e-poštni naslov in geslo.");
        }

        Oseba oseba = osebaRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("Napačen e-poštni naslov ali geslo."));

        if (!passwordEncoder.matches(geslo, oseba.getGeslo())) {
            throw new IllegalArgumentException("Napačen e-poštni naslov ali geslo.");
        }

        return pretvoriVPrijavljenoOsebo(oseba);
    }

    // PRETVORBA V PODATKE PRIJAVLJENE OSEBE
    private PrijavljenaOseba pretvoriVPrijavljenoOsebo(Oseba oseba) {

        Vloga vloga;

        if (oseba instanceof Uporabnik) {
            vloga = Vloga.UPORABNIK;
        } else {
            vloga = Vloga.SVETOVALEC;
        }

        return new PrijavljenaOseba(
                oseba.getId(),
                oseba.getIme(),
                oseba.getPriimek(),
                oseba.getEmail(),
                vloga
        );
    }
}
