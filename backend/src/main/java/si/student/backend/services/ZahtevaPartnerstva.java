package si.student.backend.services;

import jakarta.persistence.*;

@Entity
@Table(name = "zahteve_partnerstva")
public class ZahtevaPartnerstva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posiljatelj_id", nullable = false)
    private Oseba posiljatelj;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prejemnik_id", nullable = false)
    private Oseba prejemnik;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VrstaZahtevePartnerstva vrsta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StanjeZahtevePartnerstva stanje;

    public ZahtevaPartnerstva() {
    }

    public Long getId() {
        return id;
    }

    public Oseba getPosiljatelj() {
        return posiljatelj;
    }

    public void setPosiljatelj(Oseba posiljatelj) {
        this.posiljatelj = posiljatelj;
    }

    public Oseba getPrejemnik() {
        return prejemnik;
    }

    public void setPrejemnik(Oseba prejemnik) {
        this.prejemnik = prejemnik;
    }

    public VrstaZahtevePartnerstva getVrsta() {
        return vrsta;
    }

    public void setVrsta(VrstaZahtevePartnerstva vrsta) {
        this.vrsta = vrsta;
    }

    public StanjeZahtevePartnerstva getStanje() {
        return stanje;
    }

    public void setStanje(StanjeZahtevePartnerstva stanje) {
        this.stanje = stanje;
    }
}
