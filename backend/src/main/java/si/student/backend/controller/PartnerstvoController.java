package si.student.backend.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.student.backend.repository.OsebaRepository;
import si.student.backend.services.FinancniSvetovalec;
import si.student.backend.services.Oseba;
import si.student.backend.services.PartnerstvoService;
import si.student.backend.services.PrijavljenaOseba;
import si.student.backend.services.ProfilPartnerstva;
import si.student.backend.services.ProracunPregled;
import si.student.backend.services.SejaService;
import si.student.backend.services.Strosek;
import si.student.backend.services.Uporabnik;
import si.student.backend.services.Vloga;
import si.student.backend.services.ZahtevaPartnerstvaPregled;
import si.student.backend.services.ZahtevaPartnerstvaVnos;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/partnerstva")
public class PartnerstvoController {

    private final PartnerstvoService partnerstvoService;
    private final SejaService sejaService;
    private final OsebaRepository osebaRepository;

    public PartnerstvoController(
            PartnerstvoService partnerstvoService,
            SejaService sejaService,
            OsebaRepository osebaRepository) {
        this.partnerstvoService = partnerstvoService;
        this.sejaService = sejaService;
        this.osebaRepository = osebaRepository;
    }

    @GetMapping("/iskanje")
    public ProfilPartnerstva poisciPartnerja(
            @RequestParam String email,
            HttpSession session) {
        return partnerstvoService.poisciPartnerja(pridobiPrijavljenoOsebo(session), email);
    }

    @GetMapping
    public List<ProfilPartnerstva> partnerji(HttpSession session) {
        return partnerstvoService.partnerji(pridobiPrijavljenoOsebo(session));
    }

    @GetMapping("/stranke/{uporabnikId}/stroski")
    public List<Strosek> stroskiStranke(
            @PathVariable Long uporabnikId,
            HttpSession session) {
        return partnerstvoService.stroskiStranke(
                pridobiPrijavljenoOsebo(session),
                uporabnikId
        );
    }

    @GetMapping("/stranke/{uporabnikId}/proracuni")
    public List<ProracunPregled> proracuniStranke(
            @PathVariable Long uporabnikId,
            HttpSession session) {
        return partnerstvoService.proracuniStranke(
                pridobiPrijavljenoOsebo(session),
                uporabnikId
        );
    }

    @GetMapping("/zahteve/prejete")
    public List<ZahtevaPartnerstvaPregled> prejeteZahteve(HttpSession session) {
        return partnerstvoService.prejeteZahteve(pridobiPrijavljenoOsebo(session));
    }

    @GetMapping("/zahteve/poslane")
    public List<ZahtevaPartnerstvaPregled> poslaneZahteve(HttpSession session) {
        return partnerstvoService.poslaneZahteve(pridobiPrijavljenoOsebo(session));
    }

    @PostMapping("/zahteve")
    @ResponseStatus(HttpStatus.CREATED)
    public void posljiZahtevoZaPovezavo(
            @RequestBody ZahtevaPartnerstvaVnos zahteva,
            HttpSession session) {
        partnerstvoService.posljiZahtevoZaPovezavo(
                pridobiPrijavljenoOsebo(session),
                zahteva.getEmail()
        );
    }

    @PostMapping("/prekinitve")
    @ResponseStatus(HttpStatus.CREATED)
    public void posljiZahtevoZaPrekinitev(
            @RequestBody ZahtevaPartnerstvaVnos zahteva,
            HttpSession session) {
        partnerstvoService.posljiZahtevoZaPrekinitev(
                pridobiPrijavljenoOsebo(session),
                zahteva.getEmail()
        );
    }

    @PostMapping("/zahteve/{id}/sprejmi")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sprejmiZahtevo(@PathVariable Long id, HttpSession session) {
        partnerstvoService.sprejmiZahtevo(id, pridobiPrijavljenoOsebo(session));
    }

    @PostMapping("/zahteve/{id}/zavrni")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void zavrniZahtevo(@PathVariable Long id, HttpSession session) {
        partnerstvoService.zavrniZahtevo(id, pridobiPrijavljenoOsebo(session));
    }

    private Oseba pridobiPrijavljenoOsebo(HttpSession session) {
        PrijavljenaOseba podatkiSeje = sejaService.pridobiPrijavljenoOsebo(session);

        Oseba oseba = osebaRepository.findById(podatkiSeje.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Prijavljeni račun ni več na voljo."
                ));

        boolean jeSvetovalec = oseba instanceof FinancniSvetovalec;
        boolean vlogaSejeUstreza = jeSvetovalec
                ? podatkiSeje.getVloga() == Vloga.SVETOVALEC
                : oseba instanceof Uporabnik
                    && podatkiSeje.getVloga() == Vloga.UPORABNIK;

        if (!vlogaSejeUstreza) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vloga prijavljenega računa ni veljavna."
            );
        }

        return oseba;
    }
}
