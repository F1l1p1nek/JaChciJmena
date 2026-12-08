package logika;

public class PrikazNacti implements IPrikaz {

    private static final String NAZEV = "nacti";
    private final HerniPlan plan;

    public PrikazNacti(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        return SpravaUlozeni.nactiHru(plan);
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
