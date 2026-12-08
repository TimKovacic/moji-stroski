package si.student.backend.services;

public class ZahtevaPartnerstvaPregled {

    private Long id;
    private ProfilPartnerstva drugaOseba;
    private VrstaZahtevePartnerstva vrsta;
    private StanjeZahtevePartnerstva stanje;

    public ZahtevaPartnerstvaPregled(
            ZahtevaPartnerstva zahteva,
            Oseba drugaOseba) {
        this.id = zahteva.getId();
        this.drugaOseba = new ProfilPartnerstva(drugaOseba);
        this.vrsta = zahteva.getVrsta();
        this.stanje = zahteva.getStanje();
    }

    public Long getId() {
        return id;
    }

    public ProfilPartnerstva getDrugaOseba() {
        return drugaOseba;
    }

    public VrstaZahtevePartnerstva getVrsta() {
        return vrsta;
    }

    public StanjeZahtevePartnerstva getStanje() {
        return stanje;
    }
}
