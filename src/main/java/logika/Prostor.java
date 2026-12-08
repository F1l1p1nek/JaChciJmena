package logika;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Jedna lokalita ve hre. Obsahuje vychody, veci (viditelne i skryte) a postavy.
 */
public class Prostor {

    private final String nazev;
    private final String popis;
    private final String rozmazanyPopis;
    private final boolean venkovni;
    private final Set<Prostor> vychody = new LinkedHashSet<>();
    private final List<Vec> veci = new ArrayList<>();
    private final List<Postava> postavy = new ArrayList<>();

    public Prostor(String nazev, String popis, String rozmazanyPopis, boolean venkovni) {
        this.nazev = nazev;
        this.popis = popis;
        this.rozmazanyPopis = rozmazanyPopis;
        this.venkovni = venkovni;
    }

    public String getNazev() {
        return nazev;
    }

    public boolean isVenkovni() {
        return venkovni;
    }

    public void setVychod(Prostor soused) {
        vychody.add(soused);
    }

    public Set<Prostor> getVychody() {
        return Collections.unmodifiableSet(vychody);
    }

    public Prostor vratSousedniProstor(String nazevSouseda) {
        for (Prostor soused : vychody) {
            if (soused.getNazev().equals(nazevSouseda)) {
                return soused;
            }
        }
        return null;
    }

    public void vlozVec(Vec vec) {
        veci.add(vec);
    }

    public boolean obsahujeViditelnouVec(String nazevVeci) {
        for (Vec vec : veci) {
            if (!vec.isSkryta() && vec.getNazev().equals(nazevVeci)) {
                return true;
            }
        }
        return false;
    }

    /** Odebere a vrati viditelnou vec z prostoru; kdyz tu neni, vrati null. */
    public Vec vyberVec(String nazevVeci) {
        for (int i = 0; i < veci.size(); i++) {
            Vec vec = veci.get(i);
            if (!vec.isSkryta() && vec.getNazev().equals(nazevVeci)) {
                return veci.remove(i);
            }
        }
        return null;
    }

    /** Odkryje vsechny skryte veci na zadanem miste (napr. "lavice", "kos") a vrati je. */
    public List<Vec> odkryjVeciVMiste(String misto) {
        List<Vec> nalezene = new ArrayList<>();
        for (Vec vec : veci) {
            if (misto.equals(vec.getSkrytaVMiste())) {
                vec.odkryj();
                nalezene.add(vec);
            }
        }
        return nalezene;
    }

    public List<Vec> getVeci() {
        return veci;
    }

    public void vlozPostavu(Postava postava) {
        postavy.add(postava);
    }

    public Postava najdiPostavu(String jmeno) {
        for (Postava postava : postavy) {
            if (postava.getJmeno().equals(jmeno)) {
                return postava;
            }
        }
        return null;
    }

    public List<Postava> getPostavy() {
        return Collections.unmodifiableList(postavy);
    }

    public String dlouhyPopis() {
        return dlouhyPopis(true);
    }

    public String dlouhyPopis(boolean maBryle) {
        StringBuilder sb = new StringBuilder();
        sb.append(nazev.toUpperCase()).append("\n");
        sb.append(maBryle ? popis : rozmazanyPopis).append("\n");
        sb.append("Vychody:");
        for (Prostor soused : vychody) {
            sb.append(" ").append(soused.getNazev());
        }
        if (nazev.equals("hospoda")) {
            sb.append(" (nebo okno)");
        }
        sb.append("\nPostavy:");
        boolean nejakaPostava = false;
        for (Postava postava : postavy) {
            if (postava.getJmeno().equals("sef")) {
                continue; // sef spi uvnitr, dokud pes nezasteka
            }
            sb.append(" ").append(postava.getJmeno());
            nejakaPostava = true;
        }
        if (!nejakaPostava) {
            sb.append(" zadne");
        }
        sb.append("\nVeci:");
        boolean nejakaVec = false;
        if (maBryle) {
            for (Vec vec : veci) {
                if (!vec.isSkryta()) {
                    sb.append(" ").append(vec.getNazev());
                    nejakaVec = true;
                }
            }
        }
        if (!nejakaVec) {
            sb.append(maBryle ? " zadne" : " (bez bryli nic poradne nevidis, zkus 'prohledni')");
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prostor)) {
            return false;
        }
        Prostor druhy = (Prostor) o;
        return Objects.equals(nazev, druhy.nazev);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(nazev);
    }
}
