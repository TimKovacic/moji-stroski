package si.student.backend.services;

import java.time.LocalDateTime;

// Podatki nasveta, ki jih backend vrne frontendu (skupaj z imenom avtorja)
public class NasvetPregled {

    private Long id;
    private String vsebina;
    private Pomembnost pomembnost;
    private LocalDateTime datumUstvarjanja;
    private String svetovalec;

    public NasvetPregled(Nasvet nasvet) {
        this.id = nasvet.getId();
        this.vsebina = nasvet.getVsebina();
        this.pomembnost = nasvet.getPomembnost();
        this.datumUstvarjanja = nasvet.getDatumUstvarjanja();
        this.svetovalec = nasvet.getSvetovalec().getIme() + " " + nasvet.getSvetovalec().getPriimek();
    }

    public Long getId() {
        return id;
    }

    public String getVsebina() {
        return vsebina;
    }

    public Pomembnost getPomembnost() {
        return pomembnost;
    }

    public LocalDateTime getDatumUstvarjanja() {
        return datumUstvarjanja;
    }

    public String getSvetovalec() {
        return svetovalec;
    }
}