package si.student.backend.services;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import si.student.backend.services.Vloga;

//Za prijavljeno osebo, vrne njen objekt PrijavljenaOseba (ID, ime, priimek, e-pošto, vlogo)
//Ce ni noben prijavljen vrne napako 401
//Prijavna seja in preverjanje uporabnika
@Service
public class SejaService {

    public PrijavljenaOseba pridobiPrijavljenoOsebo(HttpSession session) {
        PrijavljenaOseba oseba =
                (PrijavljenaOseba) session.getAttribute("prijavljenaOseba");

        if (oseba == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Uporabnik ni prijavljen."
            );
        }

        return oseba;
    }

    public void preveriAliJeSvetovalec(PrijavljenaOseba oseba) {
        if (oseba.getVloga() != Vloga.SVETOVALEC) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Za dostop do te funkcionalnosti morate biti finančni svetovalec."
            );
        }
    }

    public void preveriAliJeUporabnik(PrijavljenaOseba oseba) {
        if (oseba.getVloga() != Vloga.UPORABNIK) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ta funkcionalnost je namenjena običajnim uporabnikom."
            );
        }
    }

}