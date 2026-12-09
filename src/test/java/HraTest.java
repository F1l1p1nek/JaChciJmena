import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import logika.HerniPlan;
import logika.Hra;
import logika.StavKonce;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HraTest {

    @AfterEach
    public void uklidPoTestech() throws IOException {
        Files.deleteIfExists(Paths.get("uloziste_hry.properties"));
    }

    @Test
    public void testStartHry() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertFalse(hra.konecHry());
        assertEquals("hospoda", plan.getAktualniProstor().getNazev());
        assertEquals(6, plan.getTeplo());
        assertEquals(3, plan.getOpilost());
        assertFalse(plan.isMaBryleNasazene());
    }

    @Test
    public void testCelyPruchodDobryKonec() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        // 1. Najit a nasadit bryle v hospode
        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        hra.zpracujPrikaz("pouzij bryle");
        assertTrue(plan.isMaBryleNasazene());

        // 2. Ukol pullitry pro Pepu -> odemceni dveri a slivovice
        hra.zpracujPrikaz("vezmi pullitr");
        hra.zpracujPrikaz("vezmi pullitr");
        hra.zpracujPrikaz("vezmi pullitr");
        hra.zpracujPrikaz("mluv pepa");
        hra.zpracujPrikaz("1");
        assertTrue(plan.isDvereHospodyOdemcene());
        assertTrue(plan.getKosicek().obsahuje("slivovice"));

        // 3. Park: prohledat kos (opilost 3) -> klice, Mirek -> uvolnit cestu
        hra.zpracujPrikaz("jdi park");
        hra.zpracujPrikaz("prohledni kos");
        hra.zpracujPrikaz("vezmi klice");
        assertTrue(plan.getKosicek().obsahuje("klice"));

        hra.zpracujPrikaz("mluv mirek");
        hra.zpracujPrikaz("1");
        assertTrue(plan.isMirekVyresen());

        // 4. Pres kebab k domu sefa (po 3. tahu klesne opilost na 2), sebrat bundu
        hra.zpracujPrikaz("jdi kebab");
        hra.zpracujPrikaz("jdi dum_sefa");
        assertEquals(2, plan.getOpilost());
        hra.zpracujPrikaz("vezmi bunda");
        assertTrue(plan.maBundu());

        // 5. Zpet do parku za Mirkem ziskat penezenku (opilost <= 2)
        hra.zpracujPrikaz("jdi kebab");
        hra.zpracujPrikaz("jdi park");
        hra.zpracujPrikaz("mluv mirek");
        hra.zpracujPrikaz("3");
        assertTrue(plan.maPenezenku());
        assertEquals(200, plan.getPenizeVPenezence());

        // 6. Koupit a snist kebab pro doplneni tepla a dojit az domu
        hra.zpracujPrikaz("jdi kebab");
        hra.zpracujPrikaz("kup kebab");
        hra.zpracujPrikaz("pouzij kebab");
        hra.zpracujPrikaz("jdi dum_sefa");
        hra.zpracujPrikaz("jdi domov");
        assertEquals("domov", plan.getAktualniProstor().getNazev());

        // 7. Odemknout dvere klici s nasazenymi brylemi a penezenkou -> DOBRY_KONEC
        hra.zpracujPrikaz("pouzij klice dvere");
        assertTrue(hra.konecHry());
        assertEquals(StavKonce.DOBRY_KONEC, plan.getStavKonce());
    }

    @Test
    public void testNeuhranyKonecBezPenezenky() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        hra.zpracujPrikaz("pouzij bryle");
        hra.zpracujPrikaz("jdi okno");
        hra.zpracujPrikaz("prohledni kos");
        hra.zpracujPrikaz("vezmi klice");

        // Opiti s Mirkem uvolni cestu bez vraceni penezenky
        plan.setOpilost(2);
        hra.zpracujPrikaz("mluv mirek");
        hra.zpracujPrikaz("2");
        assertFalse(plan.maPenezenku());
        plan.setOpilost(3); // zabrani 30% nahodnemu zamotani pri opilosti >= 4

        hra.zpracujPrikaz("jdi kebab");
        hra.zpracujPrikaz("jdi dum_sefa");
        hra.zpracujPrikaz("jdi domov");
        hra.zpracujPrikaz("pouzij klice dvere");

        assertTrue(hra.konecHry());
        assertEquals(StavKonce.NEUPLNY_KONEC, plan.getStavKonce());
    }

    @Test
    public void testSpatnyAutobusBezBryli() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        hra.zpracujPrikaz("jdi okno");
        plan.setMirekVyresen(true);
        hra.zpracujPrikaz("jdi zastavka");
        hra.zpracujPrikaz("cekej");
        hra.zpracujPrikaz("cekej");
        hra.zpracujPrikaz("cekej");
        hra.zpracujPrikaz("jdi domov");

        assertTrue(hra.konecHry());
        assertEquals(StavKonce.SPATNY_AUTOBUS, plan.getStavKonce());
    }

    @Test
    public void testPodchlazeniAOmdleni() {
        Hra hraPodchlazeni = new Hra();
        hraPodchlazeni.getHerniPlan().setTeplo(1);
        hraPodchlazeni.zpracujPrikaz("jdi okno");
        assertTrue(hraPodchlazeni.konecHry());
        assertEquals(StavKonce.PODCHLAZENI, hraPodchlazeni.getHerniPlan().getStavKonce());

        Hra hraOmdleni = new Hra();
        hraOmdleni.zpracujPrikaz("prohledni zem");
        hraOmdleni.zpracujPrikaz("vezmi drobne");
        hraOmdleni.zpracujPrikaz("kup pivo");
        hraOmdleni.zpracujPrikaz("kup pivo");
        hraOmdleni.zpracujPrikaz("pouzij pivo");
        hraOmdleni.zpracujPrikaz("pouzij pivo");
        assertTrue(hraOmdleni.konecHry());
        assertEquals(StavKonce.OMDLENI, hraOmdleni.getHerniPlan().getStavKonce());
    }

    @Test
    public void testUlozeniANacteniHry() {
        Hra hra = new Hra();
        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        hra.zpracujPrikaz("pouzij bryle");
        hra.zpracujPrikaz("uloz");

        Hra novaHra = new Hra();
        assertFalse(novaHra.getHerniPlan().isMaBryleNasazene());
        novaHra.zpracujPrikaz("nacti");
        assertTrue(novaHra.getHerniPlan().isMaBryleNasazene());
        assertTrue(novaHra.getHerniPlan().getKosicek().obsahuje("bryle"));
    }
}
