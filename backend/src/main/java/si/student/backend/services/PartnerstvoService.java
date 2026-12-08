package si.student.backend.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import si.student.backend.repository.OsebaRepository;
import si.student.backend.repository.PartnerstvoRepository;
import si.student.backend.repository.StrosekRepository;
import si.student.backend.repository.ZahtevaPartnerstvaRepository;

@Service
public class PartnerstvoService {

    private final OsebaRepository osebaRepository;
    private final PartnerstvoRepository partnerstvoRepository;
    private final ZahtevaPartnerstvaRepository zahtevaRepository;
    private final StrosekRepository strosekRepository;
    private final ProracunService proracunService;

    public PartnerstvoService(
            OsebaRepository osebaRepository,
            PartnerstvoRepository partnerstvoRepository,
            ZahtevaPartnerstvaRepository zahtevaRepository,
            StrosekRepository strosekRepository,
            ProracunService proracunService) {
        this.osebaRepository = osebaRepository;
        this.partnerstvoRepository = partnerstvoRepository;
        this.zahtevaRepository = zahtevaRepository;
        this.strosekRepository = strosekRepository;
        this.proracunService = proracunService;
    }

    @Transactional(readOnly = true)
    public ProfilPartnerstva poisciPartnerja(Oseba prijavljenaOseba, String email) {
        preveriVlogo(prijavljenaOseba);
        preveriUporabnikNimaSvetovalca(prijavljenaOseba);

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vnesi e-poštni naslov za iskanje."
            );
        }

        Oseba najdenaOseba = osebaRepository
                .findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(oseba -> staNasprotniVlogi(prijavljenaOseba, oseba))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oseba s to e-pošto ni najdena."
                ));

        if (najdenaOseba instanceof Uporabnik uporabnik
                && partnerstvoRepository.existsByUporabnik(uporabnik)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ta uporabnik že ima dodeljenega svetovalca."
            );
        }

        return new ProfilPartnerstva(najdenaOseba);
    }

    @Transactional
    public void posljiZahtevoZaPovezavo(Oseba posiljatelj, String email) {
        ProfilPartnerstva profil = poisciPartnerja(posiljatelj, email);
        Oseba prejemnik = osebaRepository.findById(profil.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oseba ni več na voljo."
                ));

        preveriUporabnikNimaSvetovalca(posiljatelj);
        preveriUporabnikNimaSvetovalca(prejemnik);
        preveriNiCakajoceZahteve(
                posiljatelj,
                prejemnik,
                VrstaZahtevePartnerstva.POVEZAVA
        );

        ZahtevaPartnerstva zahteva = new ZahtevaPartnerstva();
        zahteva.setPosiljatelj(posiljatelj);
        zahteva.setPrejemnik(prejemnik);
        zahteva.setVrsta(VrstaZahtevePartnerstva.POVEZAVA);
        zahteva.setStanje(StanjeZahtevePartnerstva.CAKA);
        zahtevaRepository.save(zahteva);
    }

    @Transactional
    public void posljiZahtevoZaPrekinitev(Oseba posiljatelj, String email) {
        preveriVlogo(posiljatelj);

        Oseba prejemnik = poisciNasprotnoVlogo(posiljatelj, email);
        pridobiObstojecePartnerstvo(posiljatelj, prejemnik);
        preveriNiCakajoceZahteve(
                posiljatelj,
                prejemnik,
                VrstaZahtevePartnerstva.PREKINITEV
        );

        ZahtevaPartnerstva zahteva = new ZahtevaPartnerstva();
        zahteva.setPosiljatelj(posiljatelj);
        zahteva.setPrejemnik(prejemnik);
        zahteva.setVrsta(VrstaZahtevePartnerstva.PREKINITEV);
        zahteva.setStanje(StanjeZahtevePartnerstva.CAKA);
        zahtevaRepository.save(zahteva);
    }

    @Transactional
    public void sprejmiZahtevo(Long zahtevaId, Oseba prejemnik) {
        ZahtevaPartnerstva zahteva = pridobiCakajocoZahtevo(zahtevaId, prejemnik);
        Oseba posiljateljZahteve = pridobiOseboPoId(zahteva.getPosiljatelj().getId());
        Oseba prejemnikZahteve = pridobiOseboPoId(zahteva.getPrejemnik().getId());

        if (zahteva.getVrsta() == VrstaZahtevePartnerstva.POVEZAVA) {
            Uporabnik uporabnik = pridobiUporabnika(posiljateljZahteve, prejemnikZahteve);
            FinancniSvetovalec svetovalec = pridobiSvetovalca(posiljateljZahteve, prejemnikZahteve);

            if (partnerstvoRepository.existsByUporabnik(uporabnik)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Uporabnik ima medtem že dodeljenega svetovalca."
                );
            }

            Partnerstvo partnerstvo = new Partnerstvo();
            partnerstvo.setUporabnik(uporabnik);
            partnerstvo.setSvetovalec(svetovalec);
            partnerstvoRepository.save(partnerstvo);
        } else {
            Uporabnik uporabnik = pridobiUporabnika(posiljateljZahteve, prejemnikZahteve);
            FinancniSvetovalec svetovalec = pridobiSvetovalca(posiljateljZahteve, prejemnikZahteve);
            Partnerstvo partnerstvo = partnerstvoRepository
                    .findByUporabnikAndSvetovalec(uporabnik, svetovalec)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Partnerstvo ne obstaja več."
                    ));
            partnerstvoRepository.delete(partnerstvo);
        }

        zahteva.setStanje(StanjeZahtevePartnerstva.SPREJETA);
        zahtevaRepository.save(zahteva);
    }

    @Transactional
    public void zavrniZahtevo(Long zahtevaId, Oseba prejemnik) {
        ZahtevaPartnerstva zahteva = pridobiCakajocoZahtevo(zahtevaId, prejemnik);
        zahteva.setStanje(StanjeZahtevePartnerstva.ZAVRNJENA);
        zahtevaRepository.save(zahteva);
    }

    @Transactional(readOnly = true)
    public List<ZahtevaPartnerstvaPregled> prejeteZahteve(Oseba oseba) {
        List<ZahtevaPartnerstvaPregled> rezultat = new ArrayList<>();
        for (ZahtevaPartnerstva zahteva : zahtevaRepository
                .findByPrejemnikAndStanjeOrderByIdDesc(
                        oseba,
                        StanjeZahtevePartnerstva.CAKA)) {
            rezultat.add(new ZahtevaPartnerstvaPregled(
                    zahteva,
                    pridobiOseboPoId(zahteva.getPosiljatelj().getId())
            ));
        }
        return rezultat;
    }

    @Transactional(readOnly = true)
    public List<ZahtevaPartnerstvaPregled> poslaneZahteve(Oseba oseba) {
        List<ZahtevaPartnerstvaPregled> rezultat = new ArrayList<>();
        for (ZahtevaPartnerstva zahteva : zahtevaRepository
                .findByPosiljateljOrderByIdDesc(oseba)) {
            rezultat.add(new ZahtevaPartnerstvaPregled(
                    zahteva,
                    pridobiOseboPoId(zahteva.getPrejemnik().getId())
            ));
        }
        return rezultat;
    }

    @Transactional(readOnly = true)
    public List<ProfilPartnerstva> partnerji(Oseba oseba) {
        preveriVlogo(oseba);
        List<ProfilPartnerstva> rezultat = new ArrayList<>();

        if (oseba instanceof Uporabnik uporabnik) {
            partnerstvoRepository.findByUporabnik(uporabnik)
                    .ifPresent(partnerstvo -> rezultat.add(
                            new ProfilPartnerstva(partnerstvo.getSvetovalec())
                    ));
        } else if (oseba instanceof FinancniSvetovalec svetovalec) {
            for (Partnerstvo partnerstvo : partnerstvoRepository.findBySvetovalec(svetovalec)) {
                rezultat.add(new ProfilPartnerstva(partnerstvo.getUporabnik()));
            }
        }

        return rezultat;
    }

    @Transactional(readOnly = true)
    public List<Strosek> stroskiStranke(Oseba prijavljeniSvetovalec, Long uporabnikId) {
        Uporabnik stranka = pridobiStrankoSvetovalca(prijavljeniSvetovalec, uporabnikId);
        return strosekRepository.findByUporabnik(stranka);
    }

    @Transactional(readOnly = true)
    public List<ProracunPregled> proracuniStranke(
            Oseba prijavljeniSvetovalec,
            Long uporabnikId) {
        Uporabnik stranka = pridobiStrankoSvetovalca(prijavljeniSvetovalec, uporabnikId);
        return proracunService.pridobiPregledProracunov(stranka);
    }

    private ZahtevaPartnerstva pridobiCakajocoZahtevo(Long id, Oseba prejemnik) {
        return zahtevaRepository.findByIdAndPrejemnikAndStanje(
                        id,
                        prejemnik,
                        StanjeZahtevePartnerstva.CAKA)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Čakajoča zahteva ni najdena."
                ));
    }

    private Oseba pridobiOseboPoId(Long id) {
        Oseba oseba = osebaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oseba iz zahteve ni več na voljo."
                ));
        return (Oseba) Hibernate.unproxy(oseba);
    }

    private Uporabnik pridobiStrankoSvetovalca(Oseba prijavljenaOseba, Long uporabnikId) {
        if (!(prijavljenaOseba instanceof FinancniSvetovalec svetovalec)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ta pregled je namenjen finančnim svetovalcem."
            );
        }

        Uporabnik uporabnik = osebaRepository.findById(uporabnikId)
                .filter(Uporabnik.class::isInstance)
                .map(Uporabnik.class::cast)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stranka ni najdena."
                ));

        partnerstvoRepository.findByUporabnikAndSvetovalec(uporabnik, svetovalec)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ta oseba ni vaša stranka."
                ));

        return uporabnik;
    }

    private Oseba poisciNasprotnoVlogo(Oseba oseba, String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "E-poštni naslov je obvezen."
            );
        }

        return osebaRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(najdena -> staNasprotniVlogi(oseba, najdena))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oseba ustrezne vloge s to e-pošto ni najdena."
                ));
    }

    private boolean staNasprotniVlogi(Oseba prva, Oseba druga) {
        return (prva instanceof Uporabnik && druga instanceof FinancniSvetovalec)
                || (prva instanceof FinancniSvetovalec && druga instanceof Uporabnik);
    }

    private void preveriVlogo(Oseba oseba) {
        if (!(oseba instanceof Uporabnik) && !(oseba instanceof FinancniSvetovalec)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ta funkcionalnost je namenjena uporabnikom in svetovalcem."
            );
        }
    }

    private void preveriUporabnikNimaSvetovalca(Oseba oseba) {
        if (oseba instanceof Uporabnik uporabnik
                && partnerstvoRepository.existsByUporabnik(uporabnik)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Uporabnik že ima dodeljenega svetovalca."
            );
        }
    }

    private void preveriNiCakajoceZahteve(
            Oseba prva,
            Oseba druga,
            VrstaZahtevePartnerstva vrsta) {
        if (zahtevaRepository.obstajaCakajocaZahtevaMedOsebama(
                prva,
                druga,
                vrsta,
                StanjeZahtevePartnerstva.CAKA)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Med tema osebama za to dejanje že obstaja čakajoča zahteva."
            );
        }
    }

    private Partnerstvo pridobiObstojecePartnerstvo(Oseba prva, Oseba druga) {
        Uporabnik uporabnik = pridobiUporabnika(prva, druga);
        FinancniSvetovalec svetovalec = pridobiSvetovalca(prva, druga);
        return partnerstvoRepository.findByUporabnikAndSvetovalec(uporabnik, svetovalec)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Med tema osebama ni aktivnega partnerstva."
                ));
    }

    private Uporabnik pridobiUporabnika(Oseba prva, Oseba druga) {
        if (prva instanceof Uporabnik uporabnik) {
            return uporabnik;
        }
        if (druga instanceof Uporabnik uporabnik) {
            return uporabnik;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "V zahtevi manjka uporabnik.");
    }

    private FinancniSvetovalec pridobiSvetovalca(Oseba prva, Oseba druga) {
        if (prva instanceof FinancniSvetovalec svetovalec) {
            return svetovalec;
        }
        if (druga instanceof FinancniSvetovalec svetovalec) {
            return svetovalec;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "V zahtevi manjka svetovalec.");
    }
}
