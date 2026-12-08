package logika;

/**
 * Prikaz "pouzij <predmet> [objekt]" - pouziti nebo spotrebovani predmetu.
 */
public class PrikazPouzij implements IPrikaz {

    private static final String NAZEV = "pouzij";
    private final HerniPlan plan;

    public PrikazPouzij(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Jaky predmet chces pouzit?";
        }
        String nazevVeci = parametry[0];
        String objekt = parametry.length > 1 ? parametry[1] : "";

        Vec vec = plan.getKosicek().vratVec(nazevVeci);
        if (vec == null) {
            return "Tento predmet nemas u sebe.";
        }

        // Nasazeni bryli
        if (nazevVeci.equals("bryle")) {
            if (plan.isMaBryleNasazene()) {
                return "Bryle uz mas nasazene.";
            }
            plan.setMaBryleNasazene(true);
            return "Nasadil sis bryle. Svet kolem tebe se konecne zaostril!";
        }

        // Odemceni dveri domu klici
        if (nazevVeci.equals("klice")) {
            if (!plan.getAktualniProstor().getNazev().equals("domov")
                    || (!objekt.isEmpty() && !objekt.equals("dvere"))) {
                return "Tento predmet zde nemuzes pouzit.";
            }
            if (!plan.isMaBryleNasazene()) {
                return "Bez bryli v te tme netrefis zamek!";
            }
            plan.setDvereDomuOdemcene(true);
            if (plan.maPenezenku()) {
                plan.setStavKonce(StavKonce.DOBRY_KONEC);
            } else {
                plan.setStavKonce(StavKonce.NEUPLNY_KONEC);
            }
            return "Odemkl jsi dvere sveho domu a vstoupil dovnitr!";
        }

        // Jidlo a napoje
        if (vec.isSpotrebovatelna() && (vec.getTyp() == TypVeci.JIDLO || vec.getTyp() == TypVeci.NAPOJ)) {
            if (nazevVeci.equals("klobasa")) {
                return "Klobasu radsi schovej pro psa Brutuse ('dej klobasa brutus').";
            }
            plan.getKosicek().odeber(nazevVeci);
            plan.zmenTeplo(vec.getZmenaTepla());
            plan.zmenOpilost(vec.getZmenaOpilosti());
            return "Spotreboval jsi " + nazevVeci + " (teplo " + formatDelta(vec.getZmenaTepla())
                    + ", opilost " + formatDelta(vec.getZmenaOpilosti()) + ").";
        }

        if (nazevVeci.equals("bunda")) {
            return "Teplou bundu uz mas na sobe, venku ti ted bude ubyvat teplo jen kazdy druhy tah.";
        }

        return "Tento predmet nelze pouzit.";
    }

    private String formatDelta(int d) {
        return d >= 0 ? "+" + d : String.valueOf(d);
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
