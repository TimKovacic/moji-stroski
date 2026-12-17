package si.student.backend.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Supplier;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;
import si.student.backend.repository.OsebaRepository;
import si.student.backend.services.KategorijaStatistika;
import si.student.backend.services.MesecStatistika;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.PrimerjavaKategorije;
import si.student.backend.services.SejaService;
import si.student.backend.services.StatistikaService;
import si.student.backend.services.Uporabnik;

// N4: REST endpointi za statistične analize porabe prijavljenega uporabnika
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/statistika")
public class StatistikaController {

    private final StatistikaService service;
    private final SejaService sejaService;
    private final OsebaRepository osebaRepository;

    public StatistikaController(StatistikaService service,
                                SejaService sejaService,
                                OsebaRepository osebaRepository) {
        this.service = service;
        this.sejaService = sejaService;
        this.osebaRepository = osebaRepository;
    }

    // Poraba po kategorijah v obdobju (AC-01)
    // Primer: GET /api/statistika/kategorije?od=2026-01-01&do=2026-03-31
    @GetMapping("/kategorije")
    public List<KategorijaStatistika> poKategorijah(
            @RequestParam("od") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam("do") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma,
            HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);
        return izracunaj(() -> service.poraboPoKategorijah(uporabnik, od, doDatuma));
    }

    // Poraba po mesecih v obdobju, tudi meseci brez stroškov (AC-02)
    // Primer: GET /api/statistika/meseci?od=2026-01-01&do=2026-06-30
    @GetMapping("/meseci")
    public List<MesecStatistika> poMesecih(
            @RequestParam("od") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam("do") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma,
            HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);
        return izracunaj(() -> service.poraboPoMesecih(uporabnik, od, doDatuma));
    }

    // Primerjava dveh mesecev po kategorijah (AC-03)
    // Primer: GET /api/statistika/primerjava?prviMesec=2026-01&drugiMesec=2026-02
    @GetMapping("/primerjava")
    public List<PrimerjavaKategorije> primerjava(
            @RequestParam("prviMesec") @DateTimeFormat(pattern = "yyyy-MM") YearMonth prviMesec,
            @RequestParam("drugiMesec") @DateTimeFormat(pattern = "yyyy-MM") YearMonth drugiMesec,
            HttpSession session) {
        Uporabnik uporabnik = pridobiPrijavljenegaUporabnika(session);
        return izracunaj(() -> service.primerjajMeseca(uporabnik, prviMesec, drugiMesec));
    }

    // Neveljaven vnos iz servisa (IllegalArgumentException) preslika v HTTP 400 (AC-05)
    private <T> T izracunaj(Supplier<T> izracun) {
        try {
            return izracun.get();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // Pridobi prijavljenega uporabnika (401 brez prijave, 403 za svetovalca) (AC-06)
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
