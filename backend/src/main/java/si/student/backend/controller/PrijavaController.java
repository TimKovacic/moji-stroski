package si.student.backend.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import si.student.backend.services.PrijavaService;
import si.student.backend.services.PrijavaZahteva;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.SejaService;

//API in komunikacija s frontendom
@RestController
@RequestMapping("/api/prijava")
public class PrijavaController {

    private final PrijavaService prijavaService;
    private final SejaService sejaService;

    public PrijavaController(PrijavaService prijavaService,
                             SejaService sejaService) {
        this.prijavaService = prijavaService;
        this.sejaService = sejaService;
    }

    // REGISTRACIJA
    @PostMapping("/registracija")
    public PrijavljenaOseba registracija(
            @RequestBody PrijavaZahteva zahteva) {

        try {
            return prijavaService.registriraj(zahteva);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // PRIJAVA
    @PostMapping("/prijava")
    public PrijavljenaOseba prijava(
            @RequestBody PrijavaZahteva zahteva,
            HttpSession session) {

        try {
            PrijavljenaOseba oseba = prijavaService.prijavi(
                    zahteva.getEmail(),
                    zahteva.getGeslo()
            );

            //shrani prijavljeno osebo v sejo
            session.setAttribute("prijavljenaOseba", oseba);

            return oseba; //vrnemo frontendu

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    // ODJAVA
    @PostMapping("/odjava")
    public String odjava(HttpSession session) {

        session.invalidate();

        return "Uspešno ste se odjavili.";
    }

    // PODATKI O TRENUTNO PRIJAVLJENI OSEBI
    @GetMapping("/trenutna")
    public PrijavljenaOseba trenutnaOseba(HttpSession session) {
        return sejaService.pridobiPrijavljenoOsebo(session);
    }
}