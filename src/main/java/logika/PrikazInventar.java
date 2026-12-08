package logika;

/**
 * Prikaz "inventar" - vypise obsah inventare, penezenky a drobnych.
 */
public class PrikazInventar implements IPrikaz {

    private static final String NAZEV = "inventar";
    private final HerniPlan plan;

    public PrikazInventar(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        StringBuilder sb = new StringBuilder(plan.getKosicek().vratObsahText());
        if (plan.isMaBryleNasazene()) {
            sb.append("\nBryle: nasazene na ocich.");
        }
        if (plan.maPenezenku()) {
            sb.append("\nPenize v penezence: ").append(plan.getPenizeVPenezence()).append(" Kc.");
        }
        if (plan.getDrobne() > 0) {
            sb.append("\nDrobne v kapse: ").append(plan.getDrobne()).append(" Kc.");
        }
        return sb.toString();
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
