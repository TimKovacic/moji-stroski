package si.student.backend.services;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Nasvet, ki ga finančni svetovalec napiše svoji stranki (PU-08)
@Entity
@Table(name = "nasveti")
public class Nasvet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String vsebina;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pomembnost pomembnost;

    @Column(nullable = false)
    private LocalDateTime datumUstvarjanja;

    // prejemnik nasveta
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uporabnik_id", nullable = false)
    @JsonIgnore
    private Uporabnik uporabnik;

    // avtor nasveta
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "svetovalec_id", nullable = false)
    @JsonIgnore
    private FinancniSvetovalec svetovalec;

    public Nasvet() {
    }

    public Long getId() {
        return id;
    }

    public String getVsebina() {
        return vsebina;
    }

    public void setVsebina(String vsebina) {
        this.vsebina = vsebina;
    }

    public Pomembnost getPomembnost() {
        return pomembnost;
    }

    public void setPomembnost(Pomembnost pomembnost) {
        this.pomembnost = pomembnost;
    }

    public LocalDateTime getDatumUstvarjanja() {
        return datumUstvarjanja;
    }

    public void setDatumUstvarjanja(LocalDateTime datumUstvarjanja) {
        this.datumUstvarjanja = datumUstvarjanja;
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