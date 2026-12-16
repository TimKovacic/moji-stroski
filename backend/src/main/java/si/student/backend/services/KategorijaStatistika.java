package si.student.backend.services;

import java.math.BigDecimal;

// Poraba v eni kategoriji v izbranem obdobju (N1)
public class KategorijaStatistika {

    private final String kategorija;
    private final BigDecimal skupaj;
    private final int steviloStroskov;
    private final BigDecimal delez; // delež v % glede na skupno porabo v obdobju

    public KategorijaStatistika(String kategorija,
                                BigDecimal skupaj,
                                int steviloStroskov,
                                BigDecimal delez) {
        this.kategorija = kategorija;
        this.skupaj = skupaj;
        this.steviloStroskov = steviloStroskov;
        this.delez = delez;
    }

    public String getKategorija() {
        return kategorija;
    }

    public BigDecimal getSkupaj() {
        return skupaj;
    }

    public int getSteviloStroskov() {
        return steviloStroskov;
    }

    public BigDecimal getDelez() {
        return delez;
    }
}
