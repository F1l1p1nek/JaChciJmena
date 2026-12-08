package logika;

public class Postava {

    private final String jmeno;
    private final String popis;

    public Postava(String jmeno, String popis) {
        this.jmeno = jmeno;
        this.popis = popis;
    }

    public String getJmeno() {
        return jmeno;
    }

    public String getPopis() {
        return popis;
    }
}
