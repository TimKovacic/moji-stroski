package si.student.backend.services;

import jakarta.persistence.*;

//Podatkovni model oseb
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vrsta_osebe")
public abstract class Oseba {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ime;
    private String priimek;
    private String email;
    private String geslo;

    public Oseba() {
    }

    public Oseba(String ime, String priimek, String email, String geslo) {
        this.ime = ime;
        this.priimek = priimek;
        this.email = email;
        this.geslo = geslo;
    }

    public Long getId() {
        return id;
    }

    public String getIme() {
        return ime;
    }

    public String getPriimek() {
        return priimek;
    }

    public String getEmail() {
        return email;
    }

    public String getGeslo() {
        return geslo;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public void setPriimek(String priimek) {
        this.priimek = priimek;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setGeslo(String geslo) {
        this.geslo = geslo;
    }
}
