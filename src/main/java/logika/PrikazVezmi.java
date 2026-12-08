package logika;

/**
 * Prikaz "vezmi <predmet>" - sebere viditelny predmet z prostoru do kosicku.
 */
public class PrikazVezmi implements IPrikaz {

    private static final String NAZEV = "vezmi";
    private final HerniPlan plan;

    public PrikazVezmi(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Co mam sebrat?";
        }
        String nazevVeci = parametry[0];
        Prostor prostor = plan.getAktualniProstor();

        Vec vec = prostor.vyberVec(nazevVeci);
        if (vec == null) {
            return "Tento predmet tady neni.";
        }
        if (!vec.jePrenositelna()) {
            prostor.vlozVec(vec);
            return "Tento predmet se neda sebrat.";
        }

        plan.getKosicek().vloz(vec);
        if (vec.getNazev().equals("drobne")) {
            plan.setDrobne(plan.getHodnotaDrobnych());
            return "Sebral jsi drobne (" + plan.getHodnotaDrobnych() + " Kc). Ted si muzes u baru koupit dve piva!";
        }
        return "Sebral jsi " + vec.getNazev() + ".";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
