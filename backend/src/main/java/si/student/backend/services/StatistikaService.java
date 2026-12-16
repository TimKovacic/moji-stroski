package si.student.backend.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import org.springframework.stereotype.Service;

import si.student.backend.repository.StrosekRepository;

// Poslovna logika za statistične analize porabe (kategorije, meseci, primerjava)
@Service
public class StatistikaService {

    // Stroški brez kategorije se združijo pod to oznako
    public static final String BREZ_KATEGORIJE = "Brez kategorije";

    private static final BigDecimal STO = BigDecimal.valueOf(100);

    private final StrosekRepository strosekRepository;

    public StatistikaService(StrosekRepository strosekRepository) {
        this.strosekRepository = strosekRepository;
    }

    // N1: poraba po kategorijah v obdobju (vsota, število stroškov, delež v %)
    public List<KategorijaStatistika> poraboPoKategorijah(
            Uporabnik uporabnik, LocalDate od, LocalDate doDatuma) {

        preveriObdobje(od, doDatuma);

        List<Strosek> stroski = strosekRepository
                .findByUporabnikAndDatumBetween(uporabnik, od, doDatuma);

        Map<String, BigDecimal> vsote = vsotePoKategorijah(stroski);
        Map<String, Integer> stevila = new HashMap<>();
        BigDecimal skupnaPoraba = BigDecimal.ZERO;

        for (Strosek strosek : stroski) {
            if (strosek.getZnesek() == null) {
                continue;
            }
            stevila.merge(imeKategorije(strosek), 1, Integer::sum);
            skupnaPoraba = skupnaPoraba.add(strosek.getZnesek());
        }

        List<KategorijaStatistika> rezultat = new ArrayList<>();

        for (Map.Entry<String, BigDecimal> vnos : vsote.entrySet()) {
            BigDecimal delez = skupnaPoraba.signum() == 0
                    ? BigDecimal.ZERO.setScale(2)
                    : vnos.getValue()
                            .multiply(STO)
                            .divide(skupnaPoraba, 2, RoundingMode.HALF_UP);

            rezultat.add(new KategorijaStatistika(
                    vnos.getKey(),
                    vnos.getValue(),
                    stevila.get(vnos.getKey()),
                    delez
            ));
        }

        // Največja poraba prva; pri enaki porabi po abecedi (da je vrstni red vedno enak)
        rezultat.sort(Comparator
                .comparing(KategorijaStatistika::getSkupaj).reversed()
                .thenComparing(KategorijaStatistika::getKategorija));

        return rezultat;
    }

    // N2: skupna poraba za vsak mesec v obdobju (tudi meseci brez stroškov, poraba 0 €)
    public List<MesecStatistika> poraboPoMesecih(
            Uporabnik uporabnik, LocalDate od, LocalDate doDatuma) {

        preveriObdobje(od, doDatuma);

        List<Strosek> stroski = strosekRepository
                .findByUporabnikAndDatumBetween(uporabnik, od, doDatuma);

        // Najprej vsi meseci z 0 €, nato dodamo stroške
        Map<YearMonth, BigDecimal> vsote = new TreeMap<>();
        YearMonth zadnji = YearMonth.from(doDatuma);
        for (YearMonth mesec = YearMonth.from(od); !mesec.isAfter(zadnji); mesec = mesec.plusMonths(1)) {
            vsote.put(mesec, BigDecimal.ZERO);
        }

        for (Strosek strosek : stroski) {
            if (strosek.getZnesek() == null || strosek.getDatum() == null) {
                continue;
            }
            vsote.merge(YearMonth.from(strosek.getDatum()), strosek.getZnesek(), BigDecimal::add);
        }

        List<MesecStatistika> rezultat = new ArrayList<>();
        for (Map.Entry<YearMonth, BigDecimal> vnos : vsote.entrySet()) {
            rezultat.add(new MesecStatistika(vnos.getKey(), vnos.getValue()));
        }

        return rezultat;
    }

    // N3: primerjava dveh mesecev po kategorijah (razlika = drugi mesec minus prvi mesec)
    public List<PrimerjavaKategorije> primerjajMeseca(
            Uporabnik uporabnik, YearMonth prviMesec, YearMonth drugiMesec) {

        if (prviMesec == null || drugiMesec == null) {
            throw new IllegalArgumentException("Izbrati je treba oba meseca.");
        }

        Map<String, BigDecimal> prvi = vsotePoKategorijah(
                strosekRepository.findByUporabnikAndDatumBetween(
                        uporabnik, prviMesec.atDay(1), prviMesec.atEndOfMonth()));

        Map<String, BigDecimal> drugi = vsotePoKategorijah(
                strosekRepository.findByUporabnikAndDatumBetween(
                        uporabnik, drugiMesec.atDay(1), drugiMesec.atEndOfMonth()));

        // Vse kategorije iz obeh mesecev, po abecedi
        TreeSet<String> kategorije = new TreeSet<>(prvi.keySet());
        kategorije.addAll(drugi.keySet());

        List<PrimerjavaKategorije> rezultat = new ArrayList<>();

        for (String kategorija : kategorije) {
            BigDecimal poraba1 = prvi.getOrDefault(kategorija, BigDecimal.ZERO);
            BigDecimal poraba2 = drugi.getOrDefault(kategorija, BigDecimal.ZERO);
            BigDecimal razlika = poraba2.subtract(poraba1);

            // Pri porabi 0 € v prvem mesecu odstotka ni mogoče izračunati
            BigDecimal sprememba = poraba1.signum() == 0
                    ? null
                    : razlika.multiply(STO).divide(poraba1, 2, RoundingMode.HALF_UP);

            rezultat.add(new PrimerjavaKategorije(kategorija, poraba1, poraba2, razlika, sprememba));
        }

        return rezultat;
    }

    // Vsota zneskov po kategorijah (stroški brez zneska se preskočijo)
    private Map<String, BigDecimal> vsotePoKategorijah(List<Strosek> stroski) {
        Map<String, BigDecimal> vsote = new HashMap<>();

        for (Strosek strosek : stroski) {
            if (strosek.getZnesek() == null) {
                continue;
            }
            vsote.merge(imeKategorije(strosek), strosek.getZnesek(), BigDecimal::add);
        }

        return vsote;
    }

    private String imeKategorije(Strosek strosek) {
        String kategorija = strosek.getKategorija();
        return (kategorija == null || kategorija.isBlank()) ? BREZ_KATEGORIJE : kategorija;
    }

    private void preveriObdobje(LocalDate od, LocalDate doDatuma) {
        if (od == null || doDatuma == null) {
            throw new IllegalArgumentException("Začetni in končni datum sta obvezna.");
        }

        if (od.isAfter(doDatuma)) {
            throw new IllegalArgumentException("Začetni datum ne sme biti za končnim datumom.");
        }
    }
}
