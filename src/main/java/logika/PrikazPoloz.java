package logika;

/**
 * Prikaz "poloz <predmet>" - odlozi predmet z inventare do aktualni lokace.
 */
public class PrikazPoloz implements IPrikaz {

    private static final String NAZEV = "poloz";
    private final HerniPlan plan;

    public PrikazPoloz(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Co mam polozit?";
        }
        String nazevVeci = parametry[0];
        Vec vec = plan.getKosicek().odeber(nazevVeci);
        if (vec == null) {
            return "Tento predmet nemas u sebe.";
        }
        if (nazevVeci.equals("drobne")) {
            plan.setDrobne(0);
        }
        plan.getAktualniProstor().vlozVec(vec);
        return "Polozil jsi " + vec.getNazev() + ".";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
