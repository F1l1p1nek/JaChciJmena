package logika;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Inventar hrace (Kosicek). Podle GDD nema pevny limit kapacity.
 */
public class Kosicek {

    private final List<Vec> veci = new ArrayList<>();

    public void vloz(Vec vec) {
        if (vec != null) {
            veci.add(vec);
        }
    }

    public boolean obsahuje(String nazevVeci) {
        return vratVec(nazevVeci) != null;
    }

    public Vec vratVec(String nazevVeci) {
        return veci.stream()
                .filter(vec -> vec.getNazev().equals(nazevVeci))
                .findFirst()
                .orElse(null);
    }

    public Vec odeber(String nazevVeci) {
        for (int i = 0; i < veci.size(); i++) {
            if (veci.get(i).getNazev().equals(nazevVeci)) {
                return veci.remove(i);
            }
        }
        return null;
    }

    public int spocitej(String nazevVeci) {
        return (int) veci.stream()
                .filter(vec -> vec.getNazev().equals(nazevVeci))
                .count();
    }

    public void vymazVse() {
        veci.clear();
    }

    public List<Vec> getVeci() {
        return Collections.unmodifiableList(veci);
    }

    public String vratObsahText() {
        if (veci.isEmpty()) {
            return "Inventar je prazdny.";
        }
        return "Mas u sebe: " + veci.stream()
                .map(Vec::getNazev)
                .collect(Collectors.joining(", "));
    }
}
