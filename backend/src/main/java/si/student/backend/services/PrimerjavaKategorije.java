package si.student.backend.services;

import java.math.BigDecimal;

// Primerjava porabe ene kategorije med dvema mesecema (N3)
public class PrimerjavaKategorije {

    private final String kategorija;
    private final BigDecimal porabaPrviMesec;
    private final BigDecimal porabaDrugiMesec;
    private final BigDecimal razlika;            // drugi mesec minus prvi mesec (v €)
    private final BigDecimal spremembaOdstotek;  // null, če je poraba v prvem mesecu 0 €

    public PrimerjavaKategorije(String kategorija,
                                BigDecimal porabaPrviMesec,
                                BigDecimal porabaDrugiMesec,
                                BigDecimal razlika,
                                BigDecimal spremembaOdstotek) {
        this.kategorija = kategorija;
        this.porabaPrviMesec = porabaPrviMesec;
        this.porabaDrugiMesec = porabaDrugiMesec;
        this.razlika = razlika;
        this.spremembaOdstotek = spremembaOdstotek;
    }

    public String getKategorija() {
        return kategorija;
    }

    public BigDecimal getPorabaPrviMesec() {
        return porabaPrviMesec;
    }

    public BigDecimal getPorabaDrugiMesec() {
        return porabaDrugiMesec;
    }

    public BigDecimal getRazlika() {
        return razlika;
    }

    public BigDecimal getSpremembaOdstotek() {
        return spremembaOdstotek;
    }
}
