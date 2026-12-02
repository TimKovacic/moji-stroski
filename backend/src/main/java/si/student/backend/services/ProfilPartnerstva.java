package si.student.backend.services;

public class ProfilPartnerstva {

    private Long id;
    private String ime;
    private String priimek;
    private String email;
    private Vloga vloga;

    public ProfilPartnerstva(Oseba oseba) {
        this.id = oseba.getId();
        this.ime = oseba.getIme();
        this.priimek = oseba.getPriimek();
        this.email = oseba.getEmail();
        this.vloga = oseba instanceof FinancniSvetovalec
                ? Vloga.SVETOVALEC
                : Vloga.UPORABNIK;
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
