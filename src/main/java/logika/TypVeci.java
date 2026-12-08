package logika;

public enum TypVeci {
    JIDLO("jidlo", true),
    NAPOJ("napoj", true),
    KLIC("klic", true),
    OBLECENI("obleceni", true),
    PENIZE("penize", true),
    UKOLOVA("ukolova vec", true),
    NABYTEK("nabytek", false);

    private final String ceskyNazev;
    private final boolean prenositelna;

    TypVeci(String ceskyNazev, boolean prenositelna) {
        this.ceskyNazev = ceskyNazev;
        this.prenositelna = prenositelna;
    }

    public String getCeskyNazev() {
        return ceskyNazev;
    }

    public boolean isPrenositelna() {
        return prenositelna;
    }
}
