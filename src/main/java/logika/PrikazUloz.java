package logika;

public class PrikazUloz implements IPrikaz {

    private static final String NAZEV = "uloz";
    private final HerniPlan plan;

    public PrikazUloz(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        return SpravaUlozeni.ulozHru(plan);
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
