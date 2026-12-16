import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import logika.HerniPlan;
import logika.Hra;
import logika.Prostor;
import logika.StavKonce;
import logika.TypVeci;
import logika.Vec;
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

    @Test
    public void testPrikazJdi() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertEquals("Kam mam jit?", hra.zpracujPrikaz("jdi"));
        assertEquals("Timto smerem cesta nevede.", hra.zpracujPrikaz("jdi sever"));

        // Zamcene hlavni dvere hospody
        assertTrue(hra.zpracujPrikaz("jdi park").contains("Hlavni dvere jsou zamcene"));

        // Okno bez dostatecne opilosti
        plan.setOpilost(2);
        assertTrue(hra.zpracujPrikaz("jdi okno").contains("Jsi moc strizlivy"));

        // Okno s opilosti >= 3
        plan.setOpilost(3);
        String vystupOkno = hra.zpracujPrikaz("jdi okno");
        assertTrue(vystupOkno.contains("Vylezl jsi oknem"));
        assertTrue(plan.isOdeselOknem());
        assertEquals("park", plan.getAktualniProstor().getNazev());

        // Cesta z parku blokovana Mirkem
        assertTrue(hra.zpracujPrikaz("jdi kebab").contains("Mirek sedi primo v ceste"));
    }

    @Test
    public void testPrikazProhledni() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        // Prohledani mistnosti
        assertEquals(plan.getAktualniProstor().dlouhyPopis(false), hra.zpracujPrikaz("prohledni"));
        assertEquals("Na tomto miste nic zvlastniho neni.", hra.zpracujPrikaz("prohledni strop"));

        // Skryte bryle pod lavici
        assertTrue(hra.zpracujPrikaz("prohledni lavice").contains("bryle"));
        assertEquals("Tady uz nic neni.", hra.zpracujPrikaz("prohledni lavice"));

        // Kos v parku - nejdriv moc strizlivy, pak s opilosti 3
        plan.setAktualniProstor(plan.getProstor("park"));
        plan.setOpilost(2);
        assertTrue(hra.zpracujPrikaz("prohledni kos").contains("Do kose se hrabat nebudes"));
        plan.setOpilost(3);
        assertTrue(hra.zpracujPrikaz("prohledni kos").contains("klice"));

        // Jizdni rad na zastavce bez bryli a s brylemi
        plan.setAktualniProstor(plan.getProstor("zastavka"));
        assertTrue(hra.zpracujPrikaz("prohledni rad").contains("Bez bryli"));
        plan.setMaBryleNasazene(true);
        assertTrue(hra.zpracujPrikaz("prohledni rad").contains("Linka c. 14"));

        // Trni ve zkratce (vyzaduje bryle a 2x prohledat)
        plan.setAktualniProstor(plan.getProstor("zkratka"));
        assertTrue(hra.zpracujPrikaz("prohledni trni").contains("jen vetvicky"));
        assertTrue(hra.zpracujPrikaz("prohledni trni").contains("vencovy_klice"));
    }

    @Test
    public void testPrikazVezmiAPoloz() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertEquals("Co mam sebrat?", hra.zpracujPrikaz("vezmi"));
        assertEquals("Tento predmet tady neni.", hra.zpracujPrikaz("vezmi neexistujici"));

        // Neprenositelny predmet (NABYTEK)
        Prostor hospoda = plan.getAktualniProstor();
        hospoda.vlozVec(new Vec("stul", "Tezky dubovy stul.", TypVeci.NABYTEK, null, 0, 0, 0, false));
        assertEquals("Tento predmet se neda sebrat.", hra.zpracujPrikaz("vezmi stul"));

        // Sebrani a polozeni drobnych
        hra.zpracujPrikaz("prohledni zem");
        assertTrue(hra.zpracujPrikaz("vezmi drobne").contains("Sebral jsi drobne"));
        assertTrue(plan.getKosicek().obsahuje("drobne"));
        assertEquals(60, plan.getDrobne());

        assertEquals("Co mam polozit?", hra.zpracujPrikaz("poloz"));
        assertEquals("Tento predmet nemas u sebe.", hra.zpracujPrikaz("poloz klice"));
        assertEquals("Drobne si radsi nech u sebe, jeste se budou hodit.", hra.zpracujPrikaz("poloz drobne"));
        assertTrue(plan.getKosicek().obsahuje("drobne"));
        assertEquals(60, plan.getDrobne());
    }

    @Test
    public void testPrikazMluv() {
        Hra hra = new Hra();

        assertEquals("S kym mam mluvit?", hra.zpracujPrikaz("mluv"));
        assertEquals("Nikdo takovy tu neni.", hra.zpracujPrikaz("mluv duch"));

        // Pepa bez bryli odmita mluvit
        assertTrue(hra.zpracujPrikaz("mluv pepa").contains("Bez bryli"));

        // Zahajeni a ukonceni rozhovoru s Radou (volba 0)
        assertTrue(hra.zpracujPrikaz("mluv rada").contains("Rada sedi u baru"));
        assertEquals("Ukoncil jsi rozhovor.", hra.zpracujPrikaz("0"));
    }


    @Test
    public void testPrikazPouzij() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertEquals("Jaky predmet chces pouzit?", hra.zpracujPrikaz("pouzij"));
        assertEquals("Tento predmet nemas u sebe.", hra.zpracujPrikaz("pouzij bryle"));

        // Nasazeni bryli
        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        assertTrue(hra.zpracujPrikaz("pouzij bryle").contains("Nasadil sis bryle"));
        assertEquals("Bryle uz mas nasazene.", hra.zpracujPrikaz("pouzij bryle"));

        // Klobasa nejde snist, patri psovi
        plan.getKosicek().vloz(Vec.vytvorKlobasu());
        assertTrue(hra.zpracujPrikaz("pouzij klobasa").contains("Brutuse"));

        // Klice mimo domov nefunguji
        plan.getKosicek().vloz(new Vec("klice", "Klice od domu.", TypVeci.KLIC, null, 0, 0, 0, false));
        assertEquals("Tento predmet zde nemuzes pouzit.", hra.zpracujPrikaz("pouzij klice dvere"));
    }

    @Test
    public void testPrikazDej() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertEquals("Pouziti: dej <predmet> <postava>", hra.zpracujPrikaz("dej"));
        assertEquals("Tento predmet nemas u sebe.", hra.zpracujPrikaz("dej pullitr pepa"));

        hra.zpracujPrikaz("vezmi pullitr");
        assertEquals("Nikdo takovy tu neni.", hra.zpracujPrikaz("dej pullitr mirek"));

        // Pepa nechce bryle
        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        assertEquals("pepa tento predmet nechce.", hra.zpracujPrikaz("dej bryle pepa"));
        hra.zpracujPrikaz("pouzij bryle");
        // Predani 3 pullitru Pepovi odemkne dvere a prida slivovici
        assertTrue(hra.zpracujPrikaz("dej pullitr pepa").contains("1/3"));
        hra.zpracujPrikaz("vezmi pullitr");
        assertTrue(hra.zpracujPrikaz("dej pullitr pepa").contains("2/3"));
        hra.zpracujPrikaz("vezmi pullitr");
        assertTrue(hra.zpracujPrikaz("dej pullitr pepa").contains("Odemkl hlavni dvere"));
        assertTrue(plan.isDvereHospodyOdemcene());
        assertTrue(plan.getKosicek().obsahuje("slivovice"));

        // Predani klobasy psovi Brutusovi (pri opilosti < 3 ho uklidni)
        plan.setAktualniProstor(plan.getProstor("dum_sefa"));
        plan.setOpilost(2);
        plan.getKosicek().vloz(Vec.vytvorKlobasu());
        assertTrue(hra.zpracujPrikaz("dej klobasa brutus").contains("zavrtel ocasem"));
        assertTrue(plan.isBrutusUklidnen());
    }

    @Test
    public void testPrikazKup() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertEquals("Co chces koupit?", hra.zpracujPrikaz("kup"));
        assertEquals("Tady nic takoveho nekoupis.", hra.zpracujPrikaz("kup kebab"));

        // Nakup piva v hospode z drobnych
        assertTrue(hra.zpracujPrikaz("kup pivo").contains("Nemas dostatek penez"));
        hra.zpracujPrikaz("prohledni zem");
        hra.zpracujPrikaz("vezmi drobne");
        assertTrue(hra.zpracujPrikaz("kup pivo").contains("Koupil jsi pivo"));
        assertEquals(30, plan.getDrobne());

        // Nakup kebabu a klobasy u stanku z penezenky
        plan.setAktualniProstor(plan.getProstor("kebab"));
        assertTrue(hra.zpracujPrikaz("kup kebab").contains("Nemas dostatek penez"));
        plan.getKosicek().vloz(Vec.vytvorPenezenku());
        assertTrue(hra.zpracujPrikaz("kup kebab").contains("Koupil jsi horky kebab"));
        assertTrue(hra.zpracujPrikaz("kup klobasa").contains("Koupil jsi klobasu"));
        assertEquals(120, plan.getPenizeVPenezence());
    }

    @Test
    public void testPrikazCekej() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        // Cekani uvnitr hospody
        assertEquals("Chvili jsi pockal.", hra.zpracujPrikaz("cekej"));

        // Cekani na autobus na zastavce (3x)
        plan.setAktualniProstor(plan.getProstor("zastavka"));
        assertTrue(hra.zpracujPrikaz("cekej").contains("1/3"));
        assertTrue(hra.zpracujPrikaz("cekej").contains("2/3"));
        assertTrue(hra.zpracujPrikaz("cekej").contains("prave prijel autobus"));
    }


    @Test
    public void testInformacniPrikazyInventarStavUkolyNapoveda() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        hra.zpracujPrikaz("pouzij bryle");

        // inventar
        String inv = hra.zpracujPrikaz("inventar");
        assertTrue(inv.contains("bryle"));
        assertTrue(inv.contains("nasazene na ocich"));

        // stav (pri opilosti 3 maskuje teplo, pri 2 ukaze cislo)
        assertTrue(hra.zpracujPrikaz("stav").contains("Je ti docela fajn"));
        plan.setOpilost(2);
        assertTrue(hra.zpracujPrikaz("stav").contains("Teplo: 6/10"));

        // ukoly
        String ukoly = hra.zpracujPrikaz("ukoly");
        assertTrue(ukoly.contains("bryle [SPLNENO]"));
        assertTrue(ukoly.contains("klice [NESPLNENO]"));

        // napoveda
        String napoveda = hra.zpracujPrikaz("napoveda");
        assertTrue(napoveda.contains("jdi"));
        assertTrue(napoveda.contains("inventar"));
        assertTrue(napoveda.contains("Typy veci:"));
    }

    @Test
    public void testPrikazyUlozNactiAKonec() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        assertEquals("Zadna ulozena hra nebyla nalezena.", hra.zpracujPrikaz("nacti"));
        assertEquals("Hra byla uspesne ulozena.", hra.zpracujPrikaz("uloz"));

        plan.setTeplo(2);
        assertTrue(hra.zpracujPrikaz("nacti").contains("Hra byla nactena."));
        assertEquals(6, plan.getTeplo());

        assertEquals("Hra ukoncena prikazem konec.", hra.zpracujPrikaz("konec"));
        assertTrue(hra.konecHry());
        assertEquals(StavKonce.UKONCENO_HRACEM, plan.getStavKonce());
    }

    @Test
    public void testPolozeniBryliSundaBryle() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        hra.zpracujPrikaz("prohledni lavice");
        hra.zpracujPrikaz("vezmi bryle");
        hra.zpracujPrikaz("pouzij bryle");
        assertTrue(plan.isMaBryleNasazene());

        hra.zpracujPrikaz("poloz bryle");
        assertFalse(plan.isMaBryleNasazene());
        assertFalse(plan.getKosicek().obsahuje("bryle"));
    }

    @Test
    public void testDrobneSeNedajiObnovit() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        hra.zpracujPrikaz("prohledni zem");
        hra.zpracujPrikaz("vezmi drobne");
        hra.zpracujPrikaz("kup pivo");
        hra.zpracujPrikaz("poloz drobne");
        hra.zpracujPrikaz("vezmi drobne");
        assertEquals(30, plan.getDrobne());
    }

    @Test
    public void testPepaBerePullitryJenSBrylemi() {
        Hra hra = new Hra();
        HerniPlan plan = hra.getHerniPlan();

        hra.zpracujPrikaz("vezmi pullitr");
        assertTrue(hra.zpracujPrikaz("dej pullitr pepa").contains("Bez bryli"));
        assertEquals(0, plan.getOdevzdanePullitry());
    }
}
