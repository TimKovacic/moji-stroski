package si.student.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpSession;

import si.student.backend.repository.OsebaRepository;
import si.student.backend.services.SejaService;
import si.student.backend.services.Uporabnik;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.Proracun;
import si.student.backend.services.ProracunPregled;
import si.student.backend.services.ProracunService;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/proracuni")
public class ProracunController {

    private final ProracunService service;
    private final SejaService sejaService;
    private final OsebaRepository osebaRepository;

    public ProracunController(ProracunService service,  SejaService sejaService, OsebaRepository osebaRepository) {
        this.service = service;
        this.sejaService = sejaService;
        this.osebaRepository = osebaRepository;
    }

    // Pridobi vse proračune skupaj s porabo in opozorili
    @GetMapping
    public List<ProracunPregled> vsiProracuni(HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);
        return service.pridobiPregledProracunov(uporabnik);
    }

    // Ustvari nov proračun
    @PostMapping
    public Proracun dodajProracun(
            @RequestBody Proracun proracun,
            HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);
        proracun.setId(null);

        try {
            return service.ustvariProracun(proracun, uporabnik);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage()
            );
        }
    }

    // Uredi obstoječi proračun
    @PutMapping("/{id}")
    public Proracun posodobiProracun(
            @PathVariable Long id,
            @RequestBody Proracun podatki,
            HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);

        try {
            return service.urediProracun(id, podatki, uporabnik);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage()
            );
        }
    }

    // Izbriši proračun
    @DeleteMapping("/{id}")
    public void izbrisiProracun(@PathVariable Long id, HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);

        try {
            service.izbrisiProracun(id, uporabnik);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, e.getMessage()
            );
        }
    }

    // Pridobi prijavljenega uporabnika
    private Uporabnik pridobiPrijavljenegaUporabnika(HttpSession session) {
        PrijavljenaOseba prijavljenaOseba =
                sejaService.pridobiPrijavljenoOsebo(session);

        sejaService.preveriAliJeUporabnik(prijavljenaOseba);

        return osebaRepository.findById(prijavljenaOseba.getId())
                .filter(Uporabnik.class::isInstance)
                .map(Uporabnik.class::cast)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Uporabnik ni najden."
                ));
    }
}