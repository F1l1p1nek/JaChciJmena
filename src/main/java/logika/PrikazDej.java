package logika;

/**
 * Prikaz "dej <predmet> <postava>" - predani predmetu NPC postave.
 */
public class PrikazDej implements IPrikaz {

    private static final String NAZEV = "dej";
    private final HerniPlan plan;

    public PrikazDej(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length < 2) {
            return "Pouziti: dej <predmet> <postava>";
        }
        String nazevVeci = parametry[0].equals("klobasu") ? "klobasa" : parametry[0];
        String jmenoPostavy = parametry[1];

        if (!plan.getKosicek().obsahuje(nazevVeci)) {
            return "Tento predmet nemas u sebe.";
        }
        if (plan.getAktualniProstor().najdiPostavu(jmenoPostavy) == null) {
            return "Nikdo takovy tu neni.";
        }

        if (nazevVeci.equals("pullitr") && jmenoPostavy.equals("pepa")) {
            if (plan.isOdeselOknem()) {
                return "Pepa: \"Vylezl jsi oknem, ted uz mi nic nenos.\"";
            }
            plan.getKosicek().odeber("pullitr");
            plan.setOdevzdanePullitry(plan.getOdevzdanePullitry() + 1);
            if (plan.getOdevzdanePullitry() >= 3) {
                plan.setDvereHospodyOdemcene(true);
                plan.getKosicek().vloz(Vec.vytvorSlivovici());
                return "Dal jsi Pepovi posledni pullitr! Odemkl hlavni dvere a dal ti slivovici na cestu.";
            }
            return "Dal jsi Pepovi pullitr (" + plan.getOdevzdanePullitry() + "/3).";
        }

        if (nazevVeci.equals("pivo") && jmenoPostavy.equals("rada")) {
            if (plan.getKosicek().spocitej("pivo") < 2) {
                return "Rada: \"Kup dve piva, jedno pro me a jedno pro sebe, at si muzeme pripit!\"";
            }
            if (plan.getOpilost() + 1 >= 5) {
                return "Rada: \"Tohle uz bys neprezil.\"";
            }
            plan.getKosicek().odeber("pivo");
            plan.getKosicek().odeber("pivo");
            plan.zmenOpilost(1);
            plan.zmenTeplo(1);
            plan.setRadaPoradil(true);
            return "Dal jsi Radovi pivo a pripili jste si (+1 opilost, +1 teplo). Rada poradil: "
                    + "klice jsou v parku v kosi (musis byt opily) a Mirek vrati penezenku jen strizlivejsimu.";
        }

        if (nazevVeci.equals("slivovice") && jmenoPostavy.equals("mirek")) {
            plan.getKosicek().odeber("slivovice");
            plan.setMirekVyresen(true);
            if (plan.getOpilost() <= 2 && !plan.isPenezenkaVracena()) {
                plan.setPenezenkaVracena(true);
                plan.getKosicek().vloz(Vec.vytvorPenezenku());
                return "Dal jsi Mirkovi slivovici. Uvolnil ti cestu a vratil ti tvoji penezenku (200 Kc)!";
            }
            return "Dal jsi Mirkovi slivovici a on ti uvolnil cesty z parku.";
        }

        if (nazevVeci.equals("klobasa") && jmenoPostavy.equals("brutus")) {
            plan.getKosicek().odeber("klobasa");
            if (plan.getOpilost() >= 3) {
                return "Hodil jsi Brutusovi klobasu, ale protoze jsi moc opily, pes te vycitil a stejne zacal stekat!";
            }
            plan.setBrutusUklidnen(true);
            return "Pes Brutus s chuti zhltl klobasu, zavrtel ocasem a necha te v klidu projit.";
        }

        if (nazevVeci.equals("vencovy_klice") && jmenoPostavy.equals("venca")) {
            plan.getKosicek().odeber("vencovy_klice");
            plan.setVencaSplnen(true);
            plan.getKosicek().vloz(Vec.vytvorTermosku());
            return "Dal jsi Vencovi jeho klice! Z vdecnosti ti venoval termosku s horkym cajem (+3 teplo, -1 opilost).";
        }

        return jmenoPostavy + " tento predmet nechce.";
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
