package logika;

import java.text.Normalizer;

/**
 * Hlavni trida logiky hry Posledni pullitr.
 */
public class Hra implements IHra {

    private final HerniPlan herniPlan;
    private final SeznamPrikazu platnePrikazy;

    public Hra() {
        herniPlan = new HerniPlan();
        platnePrikazy = new SeznamPrikazu();
        platnePrikazy.vlozPrikaz(new PrikazJdi(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazProhledni(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazVezmi(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazPoloz(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazMluv(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazPouzij(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazDej(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazKup(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazCekej(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazInventar(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazStav(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazUkoly(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazNapoveda(platnePrikazy));
        platnePrikazy.vlozPrikaz(new PrikazUloz(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazNacti(herniPlan));
        platnePrikazy.vlozPrikaz(new PrikazKonec(herniPlan));
    }

    @Override
    public String vratUvitani() {
        return "POSLEDNI PULLITR\n"
                + "Sedis v zaplivane hospode U Zlateho kohouta. Hostinsky Pepa prave zamyka hlavni dvere.\n"
                + "Venku je mraziva noc. Musis se dostat domu a odemknout dvere (potrebujes bryle, klice a penezenku).\n"
                + "Napis 'napoveda', pokud nevis, co delat.\n\n"
                + herniPlan.getAktualniProstor().dlouhyPopis(herniPlan.isMaBryleNasazene());
    }

    @Override
    public String vratEpilog() {
        switch (herniPlan.getStavKonce()) {
            case DOBRY_KONEC:
                return "DOBRY KONEC: Odemkl jsi dvere a vesel domu s klici, brylemi i penezenkou. Vyhral jsi!";
            case NEUPLNY_KONEC:
                return "NEUPLNY KONEC: Dostal jsi se domu, ale bez penezenky. Rano bude bida...";
            case PODCHLAZENI:
                return "SPATNY KONEC (PODCHLAZENI): Teplo kleslo na 0. V mrazive noci jsi umrzl!";
            case OMDLENI:
                return "SPATNY KONEC (OMDLENI): Opilost dosahla 5. Uprostred noci jsi usnul a omdlel!";
            case SPATNY_AUTOBUS:
                return "SPATNY KONEC (NA KONECNOU): Bez bryli jsi nastoupil do spatneho autobusu a skoncil na konecne!";
            default:
                return "Diky, ze sis zahral Posledni pullitr.";
        }
    }

    @Override
    public boolean konecHry() {
        return herniPlan.getStavKonce() != StavKonce.HRA_BEZI;
    }

    @Override
    public String zpracujPrikaz(String radek) {
        if (radek == null) {
            return "";
        }
        String upraveny = normalizujVstup(radek);
        if (upraveny.isEmpty()) {
            return "Tomuto prikazu nerozumim. Zadej napoveda pro seznam prikazu.";
        }

        // Pokud probiha cislovany rozhovor s NPC (GDD 9.2)
        if (herniPlan.getAktivniDialog() != null) {
            return DialogManager.zpracujVolbu(herniPlan, upraveny);
        }

        // TOTO JE TEN NOVY BLOK PRO DOPLNENI PARAMETRU (napr. "jdi" -> "park")
        if (herniPlan.getCekajiciPrikaz() != null) {
            String ulozenyPrikaz = herniPlan.getCekajiciPrikaz();
            herniPlan.setCekajiciPrikaz(null);
            String prvniSlovo = upraveny.split("\\s+")[0];
            if (!platnePrikazy.jePlatnyPrikaz(prvniSlovo)) {
                upraveny = ulozenyPrikaz + " " + upraveny;
            }
        }

        String[] slova = upraveny.split("\\s+");
        String nazevPrikazu = slova[0];
        String[] parametry = new String[slova.length - 1];
        System.arraycopy(slova, 1, parametry, 0, parametry.length);

        if (!platnePrikazy.jePlatnyPrikaz(nazevPrikazu)) {
            return "Tomuto prikazu nerozumim. Zadej napoveda pro seznam prikazu.";
        }
        IPrikaz prikaz = platnePrikazy.vratPrikaz(nazevPrikazu);
        return prikaz.provedPrikaz(parametry);
    }

    /** Prevede vstup na mala pismena bez diakritiky (TODO ze vzoroveho projektu). */
    private String normalizujVstup(String text) {
        String bezMezer = text.trim().toLowerCase();
        return Normalizer.normalize(bezMezer, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    @Override
    public HerniPlan getHerniPlan() {
        return herniPlan;
    }
}