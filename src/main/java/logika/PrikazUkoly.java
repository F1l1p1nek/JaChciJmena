package logika;

/**
 * Prikaz "ukoly" - vypise hlavni a vedlejsi ukoly a jejich stav.
 */
public class PrikazUkoly implements IPrikaz {

    private static final String NAZEV = "ukoly";
    private final HerniPlan plan;

    public PrikazUkoly(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        StringBuilder sb = new StringBuilder("AKTIVNI UKOLY:\n");
        sb.append("- Hlavni ukol (Dostat se domu): ")
                .append("bryle [").append(plan.getKosicek().obsahuje("bryle") ? "SPLNENO" : "NESPLNENO").append("], ")
                .append("klice [").append(plan.getKosicek().obsahuje("klice") ? "SPLNENO" : "NESPLNENO").append("], ")
                .append("penezenka [").append(plan.maPenezenku() ? "SPLNENO" : "NESPLNENO").append("]\n");

        if (plan.isUkolPullitryAktivni() || plan.isDvereHospodyOdemcene()) {
            sb.append("- Vedlejsi ukol (Pullitry pro Pepu): ")
                    .append(plan.isDvereHospodyOdemcene() ? "SPLNENO" : "NESPLNENO (" + plan.getOdevzdanePullitry() + "/3)")
                    .append("\n");
        }
        if (plan.isUkolVencaAktivni() || plan.isVencaSplnen()) {
            sb.append("- Vedlejsi ukol (Vencovy klice): ")
                    .append(plan.isVencaSplnen() ? "SPLNENO" : "NESPLNENO")
                    .append("\n");
        }
        return sb.toString().trim();
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
