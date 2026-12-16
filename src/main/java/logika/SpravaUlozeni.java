package logika;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Uklada a nacita pouze menici se stav hry do souboru uloziste_hry.properties.
 */
public class SpravaUlozeni {

    private static final Path SOUBOR_ULOZENI = Paths.get("uloziste_hry.properties");

    public static String ulozHru(HerniPlan plan) {
        Properties props = new Properties();
        props.setProperty("aktualniProstor", plan.getAktualniProstor().getNazev());
        props.setProperty("teplo", String.valueOf(plan.getTeplo()));
        props.setProperty("opilost", String.valueOf(plan.getOpilost()));
        props.setProperty("penizeVPenezence", String.valueOf(plan.getPenizeVPenezence()));
        props.setProperty("drobne", String.valueOf(plan.getDrobne()));
        props.setProperty("pocetTahu", String.valueOf(plan.getPocetTahu()));
        props.setProperty("pocetVenkovnichTahu", String.valueOf(plan.getPocetVenkovnichTahu()));
        props.setProperty("cekaniNaAutobus", String.valueOf(plan.getCekaniNaAutobus()));
        props.setProperty("hledaniVTrni", String.valueOf(plan.getHledaniVTrni()));
        props.setProperty("odevzdanePullitry", String.valueOf(plan.getOdevzdanePullitry()));

        props.setProperty("maBryleNasazene", String.valueOf(plan.isMaBryleNasazene()));
        props.setProperty("dvereHospodyOdemcene", String.valueOf(plan.isDvereHospodyOdemcene()));
        props.setProperty("odeselOknem", String.valueOf(plan.isOdeselOknem()));
        props.setProperty("radaPoradil", String.valueOf(plan.isRadaPoradil()));
        props.setProperty("mirekVyresen", String.valueOf(plan.isMirekVyresen()));
        props.setProperty("penezenkaVracena", String.valueOf(plan.isPenezenkaVracena()));
        props.setProperty("brutusUklidnen", String.valueOf(plan.isBrutusUklidnen()));
        props.setProperty("vencaSplnen", String.valueOf(plan.isVencaSplnen()));
        props.setProperty("ukolPullitryAktivni", String.valueOf(plan.isUkolPullitryAktivni()));
        props.setProperty("ukolVencaAktivni", String.valueOf(plan.isUkolVencaAktivni()));
        props.setProperty("dvereDomuOdemcene", String.valueOf(plan.isDvereDomuOdemcene()));

        List<String> nazvyInventare = new ArrayList<>();
        for (Vec v : plan.getKosicek().getVeci()) {
            nazvyInventare.add(v.getNazev());
        }
        props.setProperty("inventar", String.join(",", nazvyInventare));

        for (Prostor p : plan.getVsechnyProstory().values()) {
            List<String> veciVProstoru = new ArrayList<>();
            for (Vec v : p.getVeci()) {
                veciVProstoru.add(v.getNazev() + ":" + (v.isSkryta() ? v.getSkrytaVMiste() : ""));
            }
            props.setProperty("prostor." + p.getNazev() + ".veci", String.join(",", veciVProstoru));
        }

        try (OutputStream os = Files.newOutputStream(SOUBOR_ULOZENI)) {
            props.store(os, "Ulozeny stav hry Posledni pullitr");
            return "Hra byla uspesne ulozena.";
        } catch (IOException e) {
            return "Chyba pri ukladani hry: " + e.getMessage();
        }
    }

    public static String nactiHru(HerniPlan plan) {
        if (!Files.exists(SOUBOR_ULOZENI)) {
            return "Zadna ulozena hra nebyla nalezena.";
        }
        Properties props = new Properties();
        try (InputStream is = Files.newInputStream(SOUBOR_ULOZENI)) {
            props.load(is);
        } catch (IOException e) {
            return "Chyba pri nacitani hry: " + e.getMessage();
        }

        plan.resetujSvetZeSouboru();

        Prostor cil = plan.getProstor(props.getProperty("aktualniProstor", "hospoda"));
        if (cil != null) {
            plan.setAktualniProstor(cil);
        }
        try {
            plan.setTeplo(Integer.parseInt(props.getProperty("teplo", "6")));
            plan.setOpilost(Integer.parseInt(props.getProperty("opilost", "3")));
            plan.setPenizeVPenezence(Integer.parseInt(props.getProperty("penizeVPenezence", "200")));
            plan.setDrobne(Integer.parseInt(props.getProperty("drobne", "0")));
            plan.setPocetTahu(Integer.parseInt(props.getProperty("pocetTahu", "0")));
            plan.setPocetVenkovnichTahu(Integer.parseInt(props.getProperty("pocetVenkovnichTahu", "0")));
            plan.setCekaniNaAutobus(Integer.parseInt(props.getProperty("cekaniNaAutobus", "0")));
            plan.setHledaniVTrni(Integer.parseInt(props.getProperty("hledaniVTrni", "0")));
            plan.setOdevzdanePullitry(Integer.parseInt(props.getProperty("odevzdanePullitry", "0")));
        } catch (NumberFormatException e) {
            return "Soubor s ulozenou hrou je poskozeny.";
        }
        plan.setMaBryleNasazene(Boolean.parseBoolean(props.getProperty("maBryleNasazene", "false")));
        plan.setDvereHospodyOdemcene(Boolean.parseBoolean(props.getProperty("dvereHospodyOdemcene", "false")));
        plan.setOdeselOknem(Boolean.parseBoolean(props.getProperty("odeselOknem", "false")));
        plan.setRadaPoradil(Boolean.parseBoolean(props.getProperty("radaPoradil", "false")));
        plan.setMirekVyresen(Boolean.parseBoolean(props.getProperty("mirekVyresen", "false")));
        plan.setPenezenkaVracena(Boolean.parseBoolean(props.getProperty("penezenkaVracena", "false")));
        plan.setBrutusUklidnen(Boolean.parseBoolean(props.getProperty("brutusUklidnen", "false")));
        plan.setVencaSplnen(Boolean.parseBoolean(props.getProperty("vencaSplnen", "false")));
        plan.setUkolPullitryAktivni(Boolean.parseBoolean(props.getProperty("ukolPullitryAktivni", "false")));
        plan.setUkolVencaAktivni(Boolean.parseBoolean(props.getProperty("ukolVencaAktivni", "false")));
        plan.setDvereDomuOdemcene(Boolean.parseBoolean(props.getProperty("dvereDomuOdemcene", "false")));

        for (Prostor p : plan.getVsechnyProstory().values()) {
            p.getVeci().clear();
            String zaznam = props.getProperty("prostor." + p.getNazev() + ".veci", "");
            if (!zaznam.isBlank()) {
                for (String polozka : zaznam.split(",")) {
                    String[] casti = polozka.split(":", -1);
                    Vec v = vytvorVecPodleNazvu(casti[0]);
                    if (v != null) {
                        if (casti.length > 1 && !casti[1].isBlank()) {
                            v = new Vec(v.getNazev(), v.getPopis(), v.getTyp(), casti[1],
                                    v.getZmenaTepla(), v.getZmenaOpilosti(), v.getCena(), v.isSpotrebovatelna());
                        } else {
                            v.odkryj();
                        }
                        p.vlozVec(v);
                    }
                }
            }
        }

        plan.getKosicek().vymazVse();
        String inv = props.getProperty("inventar", "");
        if (!inv.isBlank()) {
            for (String nazev : inv.split(",")) {
                Vec v = vytvorVecPodleNazvu(nazev.trim());
                if (v != null) {
                    v.odkryj();
                    plan.getKosicek().vloz(v);
                }
            }
        }

        return "Hra byla nactena.\n\n" + plan.getAktualniProstor().dlouhyPopis(plan.isMaBryleNasazene());
    }

    private static Vec vytvorVecPodleNazvu(String nazev) {
        switch (nazev) {
            case "bryle": return new Vec("bryle", "Tvoje dioptricke bryle.", TypVeci.OBLECENI, null, 0, 0, 0, false);
            case "pullitr": return new Vec("pullitr", "Prazdny pivni pullitr.", TypVeci.UKOLOVA, null, 0, 0, 0, true);
            case "drobne": return new Vec("drobne", "Drobne na pivo.", TypVeci.PENIZE, null, 0, 0, 0, true);
            case "klice": return new Vec("klice", "Klice od domu.", TypVeci.KLIC, null, 0, 0, 0, false);
            case "bunda": return new Vec("bunda", "Tepla zimni bunda.", TypVeci.OBLECENI, null, 0, 0, 0, false);
            case "vencovy_klice": return new Vec("vencovy_klice", "Vencovy klice od auta.", TypVeci.UKOLOVA, null, 0, 0, 0, true);
            case "pivo": return Vec.vytvorPivo();
            case "slivovice": return Vec.vytvorSlivovici();
            case "penezenka": return Vec.vytvorPenezenku();
            case "kebab": return Vec.vytvorKebab();
            case "klobasa": return Vec.vytvorKlobasu();
            case "termoska": return Vec.vytvorTermosku();
            default: return null;
        }
    }
}
