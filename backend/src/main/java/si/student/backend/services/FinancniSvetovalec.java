
package si.student.backend.services;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SVETOVALEC")
public class FinancniSvetovalec extends Oseba {

    public FinancniSvetovalec() {
        super();
    }

    public FinancniSvetovalec(String ime, String priimek, String email, String geslo) {
        super(ime, priimek, email, geslo);
    }
}
