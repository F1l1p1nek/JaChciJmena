package logika;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Sdruzena trida pro vsech 16 hernich prikazu implementujici rozhrani IPrikaz.
 */
public class Prikazy implements IPrikaz {

    private final String nazev;
    private final Function<String[], String> akce;

    private Prikazy(String nazev, Function<String[], String> akce) {
        this.nazev = nazev;
        this.akce = akce;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        return akce.apply(parametry);
    }

    @Override
    public String getNazev() {
        return nazev;
    }

    /** Zaregistruje vsech 16 prikazu do SeznamPrikazu. */
    public static void zaregistrujVse(SeznamPrikazu seznam, HerniPlan plan) {
        seznam.vlozPrikaz(new Prikazy("jdi", p -> jdi(plan, p)));
        seznam.vlozPrikaz(new Prikazy("prohledni", p -> prohledni(plan, p)));
        seznam.vlozPrikaz(new Prikazy("vezmi", p -> vezmi(plan, p)));
        seznam.vlozPrikaz(new Prikazy("poloz", p -> poloz(plan, p)));
        seznam.vlozPrikaz(new Prikazy("mluv", p -> mluv(plan, p)));
        seznam.vlozPrikaz(new Prikazy("pouzij", p -> pouzij(plan, p)));
        seznam.vlozPrikaz(new Prikazy("dej", p -> dej(plan, p)));
        seznam.vlozPrikaz(new Prikazy("kup", p -> kup(plan, p)));
        seznam.vlozPrikaz(new Prikazy("cekej", p -> cekej(plan)));
        seznam.vlozPrikaz(new Prikazy("inventar", p -> inventar(plan)));
        seznam.vlozPrikaz(new Prikazy("stav", p -> stav(plan)));
        seznam.vlozPrikaz(new Prikazy("ukoly", p -> ukoly(plan)));
        seznam.vlozPrikaz(new Prikazy("napoveda", p -> napoveda(seznam)));
        seznam.vlozPrikaz(new Prikazy("uloz", p -> SpravaUlozeni.ulozHru(plan)));
        seznam.vlozPrikaz(new Prikazy("nacti", p -> SpravaUlozeni.nactiHru(plan)));
        seznam.vlozPrikaz(new Prikazy("konec", p -> {
            plan.setStavKonce(StavKonce.UKONCENO_HRACEM);
            return "Hra ukoncena prikazem konec.";
        }));
    }

    private static String jdi(HerniPlan plan, String... parametry) {
        if (parametry.length == 0) {
            plan.setCekajiciPrikaz("jdi");
            return "Kam mam jit?";
        }
        String cilNazev = parametry[0];
        Prostor aktualni = plan.getAktualniProstor();

        if (aktualni.getNazev().equals("hospoda") && cilNazev.equals("okno")) {
            if (plan.getOpilost() < 3) {
                return "Jsi moc strizlivy na to, abys lezl oknem (potrebujes opilost alespon 3).";
            }
            Prostor park = plan.getProstor("park");
            plan.setOdeselOknem(true);
            plan.setAktualniProstor(park);
            String tahInfo = plan.zpracujTah(true, 1);
            return "Vylezl jsi oknem ven do mrazive noci!\n"
                    + (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                    + park.dlouhyPopis(plan.isMaBryleNasazene());
        }

        Prostor soused = aktualni.vratSousedniProstor(cilNazev);
        if (soused == null) {
            return "Timto smerem cesta nevede.";
        }

        if (plan.getOpilost() >= 4 && aktualni.getVychody().size() > 1 && plan.getRandom().nextInt(100) < 30) {
            List<Prostor> moznosti = new ArrayList<>(aktualni.getVychody());
            soused = moznosti.get(plan.getRandom().nextInt(moznosti.size()));
            cilNazev = soused.getNazev();
        }

        if (aktualni.getNazev().equals("hospoda") && cilNazev.equals("park") && !plan.isDvereHospodyOdemcene()) {
            return "Tudy zatim nemuzes projit. Hlavni dvere jsou zamcene (zkus okno, pokud mas opilost alespon 3).";
        }
        if (aktualni.getNazev().equals("park") && cilNazev.equals("hospoda") && !plan.isDvereHospodyOdemcene()) {
            return "Tudy zatim nemuzes projit. Dvere hospody jsou zamcene a oknem zpatky nevylezes.";
        }
        if (aktualni.getNazev().equals("park") && !cilNazev.equals("hospoda") && !plan.isMirekVyresen()) {
            return "Tudy zatim nemuzes projit. Bezdomovec Mirek sedi primo v ceste (promluv si s nim).";
        }
        if (cilNazev.equals("zkratka") && plan.getOpilost() < 3) {
            return "Tudy zatim nemuzes projit. Strizlivy by ses takovym trnim nikdy neprodiral (vyzaduje opilost alespon 3).";
        }

        if (aktualni.getNazev().equals("zastavka") && cilNazev.equals("domov")) {
            if (plan.getCekaniNaAutobus() < 3) {
                return "Autobus c. 14 tu jeste neni. Pockej na nej prikazem 'cekej'.";
            }
            if (!plan.isMaBryleNasazene()) {
                plan.setStavKonce(StavKonce.SPATNY_AUTOBUS);
                return "Bez bryli jsi neprecetl cislo linky a nastoupil do spatneho autobusu...";
            }
            if (!plan.zaplatZPenazenky(30)) {
                return "Nemas na jizdenku (potrebujes penezenku a 30 Kc).";
            }
            plan.setCekaniNaAutobus(0);
            plan.setAktualniProstor(soused);
            return "Nastoupil jsi do spravneho autobusu c. 14 (zaplaceno 30 Kc) a dojel az pred dum!\n"
                    + soused.dlouhyPopis(plan.isMaBryleNasazene());
        }

        String udalostSef = "";
        if (aktualni.getNazev().equals("dum_sefa") && cilNazev.equals("domov") && !plan.isBrutusUklidnen()) {
            if (plan.getOpilost() >= 3) {
                plan.zmenTeplo(-2);
                plan.zmenOpilost(-1);
                udalostSef = "Pes Brutus zacal hlasite stekat! Vybehl rozespaly sef a dal ti poradne kazani (-2 teplo, -1 opilost leknutim).\n";
            } else {
                plan.zmenTeplo(-1);
                udalostSef = "Pes Brutus zastekal a vzbudil sefa. Ten jen zavrcel: \"Zitra v osm v praci.\" (-1 teplo).\n";
            }
            if (plan.getStavKonce() == StavKonce.PODCHLAZENI) {
                return udalostSef;
            }
        }

        plan.setCekaniNaAutobus(0);
        plan.setAktualniProstor(soused);
        int ztrataTepla = cilNazev.equals("zkratka") ? 2 : (soused.isVenkovni() ? 1 : 0);
        String tahInfo = plan.zpracujTah(soused.isVenkovni(), ztrataTepla);

        return udalostSef
                + (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                + soused.dlouhyPopis(plan.isMaBryleNasazene());
    }

    private static String prohledni(HerniPlan plan, String... parametry) {
        Prostor prostor = plan.getAktualniProstor();
        if (parametry.length == 0 || parametry[0].equals("mistnost") || parametry[0].equals(prostor.getNazev())) {
            return prostor.dlouhyPopis(plan.isMaBryleNasazene());
        }

        String misto = String.join("_", parametry);

        if (prostor.getNazev().equals("hospoda") && (misto.equals("lavice") || misto.equals("zem"))) {
            List<Vec> nalezene = prostor.odkryjVeciVMiste(misto);
            if (!nalezene.isEmpty()) {
                return "Nahmatal jsi: " + nalezene.get(0).getNazev()
                        + ". (Sebrat muzes prikazem 'vezmi " + nalezene.get(0).getNazev() + "')";
            }
            return "Tady uz nic neni.";
        }

        if (prostor.getNazev().equals("park") && misto.equals("kos")) {
            if (plan.getOpilost() < 3) {
                return "Do kose se hrabat nebudes. (Na tohle bys musel byt vic opily.)";
            }
            List<Vec> nalezene = prostor.odkryjVeciVMiste("kos");
            if (!nalezene.isEmpty()) {
                return "Pohrabal ses v odpadkovem kosi a nasel jsi svoje klice od domu! ('vezmi klice')";
            }
            return "V kosi uz nic dalsiho neni.";
        }

        if (prostor.getNazev().equals("zastavka") && (misto.equals("rad") || misto.equals("jizdni_rad"))) {
            if (!plan.isMaBryleNasazene()) {
                return "Bez bryli pismena na jizdnim radu vubec neprectes.";
            }
            return "Jizdni rad: Linka c. 14 jede primo smer Domov (jizdenka stoji 30 Kc). Pockej prikazem 'cekej'.";
        }

        if (prostor.getNazev().equals("zkratka") && misto.equals("trni")) {
            String tahInfo = plan.zpracujTah(true, 1);
            if (!plan.isMaBryleNasazene()) {
                return (tahInfo.isEmpty() ? "" : tahInfo + "\n") + "Bez bryli jsi nahmatal jen trni a blato.";
            }
            plan.setHledaniVTrni(plan.getHledaniVTrni() + 1);
            if (plan.getHledaniVTrni() >= 2) {
                List<Vec> nalezene = prostor.odkryjVeciVMiste("trni");
                if (!nalezene.isEmpty()) {
                    return (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                            + "V hustem trni se neco zalesklo - nasel jsi vencovy_klice! ('vezmi vencovy_klice')";
                }
            }
            return (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                    + "Prohledavas trni, ale zatim jsi nasel jen vetvicky. Zkus to jeste jednou.";
        }

        return "Na tomto miste nic zvlastniho neni.";
    }

    private static String vezmi(HerniPlan plan, String... parametry) {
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

    private static String poloz(HerniPlan plan, String... parametry) {
        if (parametry.length == 0) {
            return "Co mam polozit?";
        }
        String nazevVeci = parametry[0];
        if (nazevVeci.equals("drobne") && plan.getKosicek().obsahuje("drobne")) {
            return "Drobne si radsi nech u sebe, jeste se budou hodit.";
        }
        Vec vec = plan.getKosicek().odeber(nazevVeci);
        if (vec == null) {
            return "Tento predmet nemas u sebe.";
        }
        plan.getAktualniProstor().vlozVec(vec);
        if (nazevVeci.equals("bryle")) {
            plan.setMaBryleNasazene(false);
            return "Sundal sis bryle a polozil je. Svet se ti zase rozmazal.";
        }
        return "Polozil jsi " + vec.getNazev() + ".";
    }

    private static String mluv(HerniPlan plan, String... parametry) {
        if (parametry.length == 0) {
            return "S kym mam mluvit?";
        }
        return DialogManager.zahajDialog(plan, parametry[0]);
    }

    private static String pouzij(HerniPlan plan, String... parametry) {
        if (parametry.length == 0) {
            return "Jaky predmet chces pouzit?";
        }

        String nazevVeci = parametry[0];
        String objekt = parametry.length > 1 ? parametry[1] : "";
        Vec vec = plan.getKosicek().vratVec(nazevVeci);

        if (vec == null) {
            return "Tento predmet nemas u sebe.";
        }

        if (nazevVeci.equals("bryle")) {
            if (plan.isMaBryleNasazene()) {
                return "Bryle uz mas nasazene.";
            }
            plan.setMaBryleNasazene(true);
            return "Nasadil sis bryle. Svet kolem tebe se konecne zaostril!";
        }

        if (nazevVeci.equals("klice")) {
            if (!plan.getAktualniProstor().getNazev().equals("domov")
                    || (!objekt.isEmpty() && !objekt.equals("dvere"))) {
                return "Tento predmet zde nemuzes pouzit.";
            }
            if (!plan.isMaBryleNasazene()) {
                return "Bez bryli v te tme netrefis zamek!";
            }
            plan.setDvereDomuOdemcene(true);
            plan.setStavKonce(plan.maPenezenku() ? StavKonce.DOBRY_KONEC : StavKonce.NEUPLNY_KONEC);
            return "Odemkl jsi dvere sveho domu a vstoupil dovnitr!";
        }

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

    private static String dej(HerniPlan plan, String... parametry) {
        if (parametry.length < 2) {
            return "Pouziti: dej <predmet> <postava>";
        }
        String nazevVeci = parametry[0];
        if (nazevVeci.equals("klobasu")) {
            nazevVeci = "klobasa";
        } else if (nazevVeci.equals("slivovici")) {
            nazevVeci = "slivovice";
        }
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
            if (!plan.isMaBryleNasazene()) {
                return "Pepa: \"Bez bryli s tebou o dverich mluvit nebudu, ani nevidis na cestu!\"";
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

    static String kup(HerniPlan plan, String... parametry) {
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

    private static String cekej(HerniPlan plan) {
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

    private static String inventar(HerniPlan plan) {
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

    private static String stav(HerniPlan plan) {
        int opilost = plan.getOpilost();
        String popisOpilosti = opilost <= 1 ? "strizlivy" : (opilost <= 3 ? "opily" : "hodne opily");
        String teploText = opilost >= 3
                ? "Je ti docela fajn. (Opily nevnimas skutecny mraz.)"
                : plan.getTeplo() + "/10";

        return "Teplo: " + teploText + "\nOpilost: " + opilost + "/5 (" + popisOpilosti + ")";
    }

    private static String ukoly(HerniPlan plan) {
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

    private static String napoveda(SeznamPrikazu platnePrikazy) {
        StringBuilder typy = new StringBuilder();
        for (TypVeci typ : TypVeci.values()) {
            typy.append(typ.getCeskyNazev()).append(" ");
        }
        return "Cil hry: Dostat se z hospody domu, najit bryle, klice a penezenku a odemknout dvere.\n"
                + "Muzes zadat tyto prikazy: " + platnePrikazy.vratNazvyPrikazu() + "\n"
                + "Typy veci: " + typy.toString().trim();
    }

    private static String formatDelta(int d) {
        return d >= 0 ? "+" + d : String.valueOf(d);
    }
}