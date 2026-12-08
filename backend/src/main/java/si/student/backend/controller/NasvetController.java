package si.student.backend.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.student.backend.repository.OsebaRepository;
import si.student.backend.services.NasvetPregled;
import si.student.backend.services.NasvetService;
import si.student.backend.services.NasvetVnos;
import si.student.backend.services.Oseba;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.SejaService;

// REST API za nasvete finančnega svetovalca (PU-08)
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/nasveti")
public class NasvetController {

    private final NasvetService nasvetService;
    private final SejaService sejaService;
    private final OsebaRepository osebaRepository;

    public NasvetController(
            NasvetService nasvetService,
            SejaService sejaService,
            OsebaRepository osebaRepository) {
        this.nasvetService = nasvetService;
        this.sejaService = sejaService;
        this.osebaRepository = osebaRepository;
    }

    // Uporabnik: pridobi vse svoje nasvete
    @GetMapping("/moji")
    public List<NasvetPregled> mojiNasveti(HttpSession session) {
        return nasvetService.mojiNasveti(pridobiPrijavljenoOsebo(session));
    }

    // Svetovalec: pridobi nasvete izbrane stranke
    @GetMapping("/stranke/{uporabnikId}")
    public List<NasvetPregled> nasvetiStranke(
            @PathVariable Long uporabnikId,
            HttpSession session) {
        return nasvetService.nasvetiStranke(pridobiPrijavljenoOsebo(session), uporabnikId);
    }

    // Svetovalec: doda nov nasvet stranki
    @PostMapping("/stranke/{uporabnikId}")
    @ResponseStatus(HttpStatus.CREATED)
    public NasvetPregled dodajNasvet(
            @PathVariable Long uporabnikId,
            @RequestBody NasvetVnos vnos,
            HttpSession session) {
        return nasvetService.ustvariNasvet(pridobiPrijavljenoOsebo(session), uporabnikId, vnos);
    }

    // Svetovalec: izbriše svoj nasvet
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void izbrisiNasvet(@PathVariable Long id, HttpSession session) {
        nasvetService.izbrisiNasvet(pridobiPrijavljenoOsebo(session), id);
    }

    // Iz seje ugotovi, kdo je prijavljen, in ga poišče v bazi
    private Oseba pridobiPrijavljenoOsebo(HttpSession session) {
        PrijavljenaOseba podatkiSeje = sejaService.pridobiPrijavljenoOsebo(session);

        return osebaRepository.findById(podatkiSeje.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Prijavljeni račun ni več na voljo."
                ));
    }
}