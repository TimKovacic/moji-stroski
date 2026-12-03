package si.student.backend.services;

// Podatki, ki jih frontend pošlje ob dodajanju nasveta
public class NasvetVnos {

    private String vsebina;
    private String pomembnost;

    public NasvetVnos() {
    }

    public String getVsebina() {
        return vsebina;
    }

    public void setVsebina(String vsebina) {
        this.vsebina = vsebina;
    }

    public String getPomembnost() {
        return pomembnost;
    }

    public void setPomembnost(String pomembnost) {
        this.pomembnost = pomembnost;
    }
}