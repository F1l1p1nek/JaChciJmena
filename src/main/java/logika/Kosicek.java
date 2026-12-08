package logika;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
        for (Vec vec : veci) {
            if (vec.getNazev().equals(nazevVeci)) {
                return vec;
            }
        }
        return null;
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
        int pocet = 0;
        for (Vec vec : veci) {
            if (vec.getNazev().equals(nazevVeci)) {
                pocet++;
            }
        }
        return pocet;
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
        StringBuilder sb = new StringBuilder("Mas u sebe: ");
        for (int i = 0; i < veci.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(veci.get(i).getNazev());
        }
        return sb.toString();
    }
}
