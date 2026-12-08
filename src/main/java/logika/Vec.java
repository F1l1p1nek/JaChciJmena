package logika;

/**
 * Predmet ve hre. Muze lezet v prostoru (viditelny nebo skryty) nebo byt v kosicku (inventari).
 */
public class Vec {

    private final String nazev;
    private final String popis;
    private final TypVeci typ;
    private final int zmenaTepla;
    private final int zmenaOpilosti;
    private final int cena;
    private final boolean spotrebovatelna;
    private String skrytaVMiste; // null nebo prazdne = viditelna primo v mistnosti

    public Vec(String nazev, String popis, TypVeci typ, String skrytaVMiste,
               int zmenaTepla, int zmenaOpilosti, int cena, boolean spotrebovatelna) {
        this.nazev = nazev;
        this.popis = popis;
        this.typ = typ;
        this.skrytaVMiste = (skrytaVMiste == null || skrytaVMiste.isBlank()) ? null : skrytaVMiste;
        this.zmenaTepla = zmenaTepla;
        this.zmenaOpilosti = zmenaOpilosti;
        this.cena = cena;
        this.spotrebovatelna = spotrebovatelna;
    }

    public String getNazev() {
        return nazev;
    }

    public String getPopis() {
        return popis;
    }

    public TypVeci getTyp() {
        return typ;
    }

    public boolean jePrenositelna() {
        return typ.isPrenositelna();
    }

    public int getZmenaTepla() {
        return zmenaTepla;
    }

    public int getZmenaOpilosti() {
        return zmenaOpilosti;
    }

    public int getCena() {
        return cena;
    }

    public boolean isSpotrebovatelna() {
        return spotrebovatelna;
    }

    public boolean isSkryta() {
        return skrytaVMiste != null;
    }

    public String getSkrytaVMiste() {
        return skrytaVMiste;
    }

    public void odkryj() {
        this.skrytaVMiste = null;
    }

    /** Pomocne tovarni metody pro predmety ziskane behem hry (nakup / odmeny). */
    public static Vec vytvorPivo() {
        return new Vec("pivo", "Vychlazene tocene pivo z baru.", TypVeci.NAPOJ, null, 1, 1, 30, true);
    }

    public static Vec vytvorSlivovici() {
        return new Vec("slivovice", "Domaci slivovice od Pepy. Hreje a potesi Mirka.", TypVeci.NAPOJ, null, 2, 2, 0, true);
    }

    public static Vec vytvorPenezenku() {
        return new Vec("penezenka", "Tvoje penezenka s doklady a penezi.", TypVeci.PENIZE, null, 0, 0, 0, false);
    }

    public static Vec vytvorKebab() {
        return new Vec("kebab", "Horky kebab od Aliho (+3 teplo, -1 opilost).", TypVeci.JIDLO, null, 3, -1, 60, true);
    }

    public static Vec vytvorKlobasu() {
        return new Vec("klobasa", "Vonava klobasa od Aliho. Pes Brutus ji neodola.", TypVeci.JIDLO, null, 0, 0, 20, true);
    }

    public static Vec vytvorTermosku() {
        return new Vec("termoska", "Termoska s horkym cajem od Vency (+3 teplo, -1 opilost).", TypVeci.NAPOJ, null, 3, -1, 0, true);
    }
}
