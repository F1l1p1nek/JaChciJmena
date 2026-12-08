package logika;

/**
 * Prikaz "stav" - zobrazi teplo a opilost Franty.
 */
public class PrikazStav implements IPrikaz {

    private static final String NAZEV = "stav";
    private final HerniPlan plan;

    public PrikazStav(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        int opilost = plan.getOpilost();
        String popisOpilosti;
        if (opilost <= 1) {
            popisOpilosti = "strizlivy";
        } else if (opilost <= 3) {
            popisOpilosti = "opily";
        } else {
            popisOpilosti = "hodne opily";
        }

        String teploText = opilost >= 3
                ? "Je ti docela fajn. (Opily nevnimas skutecny mraz.)"
                : plan.getTeplo() + "/10";

        return "Teplo: " + teploText + "\n"
                + "Opilost: " + opilost + "/5 (" + popisOpilosti + ")";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
