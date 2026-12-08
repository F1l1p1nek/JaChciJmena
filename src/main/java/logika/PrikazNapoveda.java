package logika;

/**
 * Prikaz "napoveda" - vypise cil hry, seznam prikazu i typy veci pres enum TypVeci.
 */
public class PrikazNapoveda implements IPrikaz {

    private static final String NAZEV = "napoveda";
    private final SeznamPrikazu platnePrikazy;

    public PrikazNapoveda(SeznamPrikazu platnePrikazy) {
        this.platnePrikazy = platnePrikazy;
    }

    @Override
    public String provedPrikaz(String... parametry) {
        StringBuilder typy = new StringBuilder();
        for (TypVeci typ : TypVeci.values()) {
            typy.append(typ.getCeskyNazev()).append(" ");
        }
        return "Cil hry: Dostat se z hospody domu, najit bryle, klice a penezenku a odemknout dvere.\n"
                + "Muzes zadat tyto prikazy: " + platnePrikazy.vratNazvyPrikazu() + "\n"
                + "Typy veci: " + typy.toString().trim();
    }

    @Override
    public String getNazev() {
        return NAZEV;
    }
}
