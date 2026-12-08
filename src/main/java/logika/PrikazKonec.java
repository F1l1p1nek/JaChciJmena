package logika;

public class PrikazKonec implements IPrikaz {

    private static final String NAZEV = "konec";
    private final HerniPlan plan;

    public PrikazKonec(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        plan.setStavKonce(StavKonce.UKONCENO_HRACEM);
        return "Hra ukoncena prikazem konec.";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
