package logika;

/**
 * Prikaz "cekej" - posune cas, na zastavce po 3 cekani prijede autobus c. 14.
 */
public class PrikazCekej implements IPrikaz {

    private static final String NAZEV = "cekej";
    private final HerniPlan plan;

    public PrikazCekej(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        Prostor prostor = plan.getAktualniProstor();
        boolean venku = prostor.isVenkovni();
        String tahInfo = plan.zpracujTah(venku, venku ? 1 : 0);

        if (prostor.getNazev().equals("zastavka")) {
            plan.setCekaniNaAutobus(plan.getCekaniNaAutobus() + 1);
            if (plan.getCekaniNaAutobus() >= 3) {
                return (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                        + "K zastavce prave prijel autobus! Nastup prikazem 'jdi domov'.";
            }
            return (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                    + "Cekas na zastavce v mrazu (" + plan.getCekaniNaAutobus() + "/3)...";
        }

        return (tahInfo.isEmpty() ? "" : tahInfo + "\n") + "Chvili jsi pockal.";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
