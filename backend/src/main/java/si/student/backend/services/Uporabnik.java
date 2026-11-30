
package si.student.backend.services;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("UPORABNIK")
public class Uporabnik extends Oseba {

    public Uporabnik() {
        super();
    }

    public Uporabnik(String ime, String priimek, String email, String geslo) {
        super(ime, priimek, email, geslo);
    }
}
