package logika;

import java.util.*;

/** Inventář Franty; podle GDD nemá kapacitní omezení. */
public class Kosicek {
    private final List<Vec> veci = new ArrayList<>();
    public void vloz(Vec vec) { veci.add(vec); }
    public Vec odeber(String jmeno) {
        for (Vec v : veci) if (v.getNazev().equalsIgnoreCase(jmeno)) { veci.remove(v); return v; }
        return null;
    }
    public boolean obsahuje(String jmeno) { return veci.stream().anyMatch(v -> v.getNazev().equalsIgnoreCase(jmeno)); }
    public List<Vec> getVeci() { return Collections.unmodifiableList(veci); }
}
