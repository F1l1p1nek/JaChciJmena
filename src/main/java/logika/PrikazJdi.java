package logika;

import java.util.ArrayList;
import java.util.List;

/**
 * Prikaz "jdi <lokace>" - presun mezi lokalitami se vsemi hernimi podminkami.
 */
public class PrikazJdi implements IPrikaz {

    private static final String NAZEV = "jdi";
    private final HerniPlan plan;

    public PrikazJdi(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            plan.setCekajiciPrikaz(NAZEV);
            return "Kam mam jit?";
        }
        String cilNazev = parametry[0];
        Prostor aktualni = plan.getAktualniProstor();

        // Specialni pruchod oknem z hospody do parku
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

        // Motani pri opilosti >= 4: 30 % sance, ze skonci v jine sousedni lokalite
        if (plan.getOpilost() >= 4 && aktualni.getVychody().size() > 1 && plan.getRandom().nextInt(100) < 30) {
            List<Prostor> moznosti = new ArrayList<>(aktualni.getVychody());
            soused = moznosti.get(plan.getRandom().nextInt(moznosti.size()));
            cilNazev = soused.getNazev();
        }

        // Podminka 1: Hospoda -> Park dvermi
        if (aktualni.getNazev().equals("hospoda") && cilNazev.equals("park")) {
            if (!plan.isDvereHospodyOdemcene()) {
                return "Tudy zatim nemuzes projit. Hlavni dvere jsou zamcene (zkus okno, pokud mas opilost alespon 3).";
            }
        }

        // Podminka 2: Park -> Hospoda (jen pokud Pepa odemkl)
        if (aktualni.getNazev().equals("park") && cilNazev.equals("hospoda")) {
            if (!plan.isDvereHospodyOdemcene()) {
                return "Tudy zatim nemuzes projit. Dvere hospody jsou zamcene a oknem zpatky nevylezes.";
            }
        }

        // Podminka 3: Park -> ostatni cesty (Mirek blokuje)
        if (aktualni.getNazev().equals("park") && !cilNazev.equals("hospoda")) {
            if (!plan.isMirekVyresen()) {
                return "Tudy zatim nemuzes projit. Bezdomovec Mirek sedi primo v ceste (promluv si s nim).";
            }
        }

        // Podminka 4: Vstup do zkratky houstim jen s opilosti >= 3
        if (cilNazev.equals("zkratka") && plan.getOpilost() < 3) {
            return "Tudy zatim nemuzes projit. Strizlivy by ses takovym trnim nikdy neprodiral (vyzaduje opilost alespon 3).";
        }

        // Podminka 5: Zastavka -> Domov autobusem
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

        // Podminka 6: Dum sefa -> pes Brutus a sef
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

        // Presun a vyhodnoceni tahu
        plan.setCekaniNaAutobus(0);
        plan.setAktualniProstor(soused);
        int ztrataTepla = cilNazev.equals("zkratka") ? 2 : (soused.isVenkovni() ? 1 : 0);
        String tahInfo = plan.zpracujTah(soused.isVenkovni(), ztrataTepla);

        return udalostSef
                + (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                + soused.dlouhyPopis(plan.isMaBryleNasazene());
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
