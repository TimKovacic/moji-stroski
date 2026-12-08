
package si.student.backend.services;

//Objekti za prenos podatkov
public class PrijavaZahteva {

    private String ime;
    private String priimek;
    private String email;
    private String geslo;
    private Vloga vloga;

    public PrijavaZahteva() {
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPriimek() {
        return priimek;
    }

    public void setPriimek(String priimek) {
        this.priimek = priimek;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGeslo() {
        return geslo;
    }

    public void setGeslo(String geslo) {
        this.geslo = geslo;
    }

    public Vloga getVloga() {
        return vloga;
    }

    public void setVloga(Vloga vloga) {
        this.vloga = vloga;
    }
}
