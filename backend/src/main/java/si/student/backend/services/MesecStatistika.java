package si.student.backend.services;

import java.math.BigDecimal;
import java.time.YearMonth;

// Skupna poraba v enem mesecu (N2)
public class MesecStatistika {

    private final YearMonth mesec;
    private final BigDecimal skupaj;

    public MesecStatistika(YearMonth mesec, BigDecimal skupaj) {
        this.mesec = mesec;
        this.skupaj = skupaj;
    }

    public YearMonth getMesec() {
        return mesec;
    }

    public BigDecimal getSkupaj() {
        return skupaj;
    }
}
