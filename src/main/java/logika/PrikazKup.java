package logika;

/**
 * Prikaz "kup <predmet>" - nakup piva v hospode nebo jidla u Aliho.
 */
public class PrikazKup implements IPrikaz {

    private static final String NAZEV = "kup";
    private final HerniPlan plan;

    public PrikazKup(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Co chces koupit?";
        }
        String zbozi = parametry[0];
        String prostor = plan.getAktualniProstor().getNazev();

        if (prostor.equals("hospoda") && zbozi.equals("pivo")) {
            if (!plan.zaplatZDrobnych(30)) {
                return "Nemas dostatek penez (potrebujes drobne ze zeme, 1 pivo stoji 30 Kc).";
            }
            plan.getKosicek().vloz(Vec.vytvorPivo());
            return "Koupil jsi pivo za 30 Kc z drobnych.";
        }

        if (prostor.equals("kebab") && zbozi.equals("kebab")) {
            if (!plan.zaplatZPenazenky(60)) {
                return "Nemas dostatek penez (potrebujes penezenku a 60 Kc).";
            }
            plan.getKosicek().vloz(Vec.vytvorKebab());
            return "Koupil jsi horky kebab za 60 Kc (zustatek v penezence: " + plan.getPenizeVPenezence() + " Kc).";
        }

        if (prostor.equals("kebab") && (zbozi.equals("klobasa") || zbozi.equals("klobasu"))) {
            if (!plan.zaplatZPenazenky(20)) {
                return "Nemas dostatek penez (potrebujes penezenku a 20 Kc).";
            }
            plan.getKosicek().vloz(Vec.vytvorKlobasu());
            return "Koupil jsi klobasu za 20 Kc (zustatek v penezence: " + plan.getPenizeVPenezence() + " Kc).";
        }

        return "Tady nic takoveho nekoupis.";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
