package logika;

/**
 * Prikaz "mluv <postava>" - zahaji rozhovor s NPC v aktualnim prostoru.
 */
public class PrikazMluv implements IPrikaz {

    private static final String NAZEV = "mluv";
    private final HerniPlan plan;

    public PrikazMluv(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "S kym mam mluvit?";
        }
        return DialogManager.zahajDialog(plan, parametry[0]);
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
