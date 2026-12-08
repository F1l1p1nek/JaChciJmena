package logika;

import java.util.List;

/**
 * Prikaz "prohledni <misto>" - prohledavani hmatem i zrakem.
 */
public class PrikazProhledni implements IPrikaz {

    private static final String NAZEV = "prohledni";
    private final HerniPlan plan;

    public PrikazProhledni(HerniPlan plan) {
        this.plan = plan;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        Prostor prostor = plan.getAktualniProstor();
        if (parametry.length == 0 || parametry[0].equals("mistnost") || parametry[0].equals(prostor.getNazev())) {
            return prostor.dlouhyPopis(plan.isMaBryleNasazene());
        }

        String misto = String.join("_", parametry);

        // Hospoda: lavice (bryle hmatem) a zem (drobne)
        if (prostor.getNazev().equals("hospoda") && (misto.equals("lavice") || misto.equals("zem"))) {
            List<Vec> nalezene = prostor.odkryjVeciVMiste(misto);
            if (!nalezene.isEmpty()) {
                return "Nahmatal jsi: " + nalezene.get(0).getNazev()
                        + ". (Sebrat muzes prikazem 'vezmi " + nalezene.get(0).getNazev() + "')";
            }
            return "Tady uz nic neni.";
        }

        // Park: kos (klice od domu, jen s opilosti >= 3)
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

        // Zastavka: jizdni rad (jen s nasazenymi brylemi)
        if (prostor.getNazev().equals("zastavka") && (misto.equals("rad") || misto.equals("jizdni_rad"))) {
            if (!plan.isMaBryleNasazene()) {
                return "Bez bryli pismena na jizdnim radu vubec neprectes.";
            }
            return "Jizdni rad: Linka c. 14 jede primo smer Domov (jizdenka stoji 30 Kc). Pockej prikazem 'cekej'.";
        }

        // Zkratka houstim: trni (2x prohledni s brylemi -> Vencovy klice)
        if (prostor.getNazev().equals("zkratka") && misto.equals("trni")) {
            String tahInfo = plan.zpracujTah(true, 1);
            if (!plan.isMaBryleNasazene()) {
                return (tahInfo.isEmpty() ? "" : tahInfo + "\n")
                        + "Bez bryli jsi nahmatal jen trni a blato.";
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

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
