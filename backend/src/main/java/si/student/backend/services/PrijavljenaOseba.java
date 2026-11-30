package si.student.backend.services;

public class PrijavljenaOseba {

    private Long id;
    private String ime;
    private String priimek;
    private String email;
    private Vloga vloga;

    public PrijavljenaOseba() {
    }

    public PrijavljenaOseba(Long id, String ime, String priimek, String email, Vloga vloga) {
        this.id = id;
        this.ime = ime;
        this.priimek = priimek;
        this.email = email;
        this.vloga = vloga;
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

    public Vloga getVloga() {
        return vloga;
    }
}
