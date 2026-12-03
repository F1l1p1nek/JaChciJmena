package logika;

public class Vec {
    private final String nazev;
    private final boolean prenositelna;
    public Vec(String nazev, boolean prenositelna) { this.nazev = nazev; this.prenositelna = prenositelna; }
    public String getNazev() { return nazev; }
    public boolean jePrenositelna() { return prenositelna; }
    @Override public String toString() { return nazev; }
}
