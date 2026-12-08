package si.student.backend.services;

import jakarta.persistence.*;

@Entity
@Table(name = "partnerstva")
public class Partnerstvo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uporabnik_id", nullable = false, unique = true)
    private Uporabnik uporabnik;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "svetovalec_id", nullable = false)
    private FinancniSvetovalec svetovalec;

    public Partnerstvo() {
    }

    public Long getId() {
        return id;
    }

    public Uporabnik getUporabnik() {
        return uporabnik;
    }

    public void setUporabnik(Uporabnik uporabnik) {
        this.uporabnik = uporabnik;
    }

    public FinancniSvetovalec getSvetovalec() {
        return svetovalec;
    }

    public void setSvetovalec(FinancniSvetovalec svetovalec) {
        this.svetovalec = svetovalec;
    }
}
