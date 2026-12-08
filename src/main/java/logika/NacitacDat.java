package logika;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Nacte staticka data sveta (lokality, predmety, NPC, pocatecni hodnoty)
 * ze souboru src/main/resources/svet.properties.
 */
public class NacitacDat {

    private static final String CESTA_K_DATUM = "/svet.properties";

    public static void nactiSvet(HerniPlan plan) {
        Properties props = new Properties();
        try (InputStream is = NacitacDat.class.getResourceAsStream(CESTA_K_DATUM)) {
            if (is == null) {
                throw new IllegalStateException("Chybi datovy soubor " + CESTA_K_DATUM);
            }
            props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Chyba pri nacitani hernich dat: " + e.getMessage(), e);
        }

        plan.setTeplo(Integer.parseInt(props.getProperty("franta.teplo", "6")));
        plan.setOpilost(Integer.parseInt(props.getProperty("franta.opilost", "3")));
        plan.setPenizeVPenezence(Integer.parseInt(props.getProperty("penezenka.penize", "200")));
        plan.setHodnotaDrobnych(Integer.parseInt(props.getProperty("drobne.hodnota", "60")));

        // 1. Vytvoreni lokalit
        Map<String, Prostor> mapaProstoru = new LinkedHashMap<>();
        String[] idProstoru = props.getProperty("prostory", "").split(",");
        for (String id : idProstoru) {
            id = id.trim();
            if (id.isEmpty()) {
                continue;
            }
            String popis = props.getProperty("prostor." + id + ".popis", "");
            String rozmazany = props.getProperty("prostor." + id + ".rozmazany", popis);
            boolean venkovni = Boolean.parseBoolean(props.getProperty("prostor." + id + ".venkovni", "false"));
            mapaProstoru.put(id, new Prostor(id, popis, rozmazany, venkovni));
        }

        // 2. Propojeni vychodu
        for (String id : mapaProstoru.keySet()) {
            Prostor prostor = mapaProstoru.get(id);
            String vychodyStr = props.getProperty("prostor." + id + ".vychody", "");
            for (String sousedId : vychodyStr.split(",")) {
                sousedId = sousedId.trim();
                Prostor soused = mapaProstoru.get(sousedId);
                if (soused != null) {
                    prostor.setVychod(soused);
                }
            }
        }

        // 3. Rozmisteni predmetu
        String[] idVeci = props.getProperty("veci", "").split(",");
        for (String id : idVeci) {
            id = id.trim();
            if (id.isEmpty()) {
                continue;
            }
            String nazev = props.getProperty("vec." + id + ".nazev", id);
            String popis = props.getProperty("vec." + id + ".popis", "");
            String prostorId = props.getProperty("vec." + id + ".prostor", "");
            TypVeci typ = TypVeci.valueOf(props.getProperty("vec." + id + ".typ", "UKOLOVA"));
            String skryta = props.getProperty("vec." + id + ".skryta", "");
            int teplo = Integer.parseInt(props.getProperty("vec." + id + ".teplo", "0"));
            int opilost = Integer.parseInt(props.getProperty("vec." + id + ".opilost", "0"));
            int cena = Integer.parseInt(props.getProperty("vec." + id + ".cena", "0"));
            boolean spotrebovatelna = Boolean.parseBoolean(
                    props.getProperty("vec." + id + ".spotrebovatelna", "false"));

            Prostor p = mapaProstoru.get(prostorId);
            if (p != null) {
                p.vlozVec(new Vec(nazev, popis, typ, skryta, teplo, opilost, cena, spotrebovatelna));
            }
        }

        // 4. Rozmisteni NPC
        String[] idPostav = props.getProperty("postavy", "").split(",");
        for (String id : idPostav) {
            id = id.trim();
            if (id.isEmpty()) {
                continue;
            }
            String popis = props.getProperty("postava." + id + ".popis", "");
            String prostorId = props.getProperty("postava." + id + ".prostor", "");
            Prostor p = mapaProstoru.get(prostorId);
            if (p != null) {
                p.vlozPostavu(new Postava(id, popis));
            }
        }

        plan.inicializujProstory(mapaProstoru, props.getProperty("franta.start", "hospoda"));
    }
}
