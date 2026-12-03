package logika;

import java.util.*;

public class Prostor {
    private final String nazev, popis;
    private final Map<String, Prostor> vychody = new LinkedHashMap<>();
    private final List<Vec> veci = new ArrayList<>();
    public Prostor(String nazev, String popis) { this.nazev = nazev; this.popis = popis; }
    public String getNazev() { return nazev; }
    public String getPopis() { return popis; }
    public void setVychod(Prostor prostor) { vychody.put(prostor.getNazev(), prostor); }
    public Prostor vratSousedniProstor(String jmeno) { return vychody.get(jmeno); }
    public Collection<Prostor> getVychody() { return vychody.values(); }
    public void vlozVec(Vec vec) { veci.add(vec); }
    public Vec vyberVec(String jmeno) {
        for (Vec v : veci) if (v.getNazev().equalsIgnoreCase(jmeno)) { veci.remove(v); return v; }
        return null;
    }
    public boolean obsahujeVec(String jmeno) { return veci.stream().anyMatch(v -> v.getNazev().equalsIgnoreCase(jmeno)); }
    public List<Vec> getVeci() { return Collections.unmodifiableList(veci); }
}
