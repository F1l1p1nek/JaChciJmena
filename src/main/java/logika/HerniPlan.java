package logika;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Herni plan - drzi mapu sveta, inventar a veskery menici se stav hry.
 */
public class HerniPlan {

    private final Map<String, Prostor> prostory = new LinkedHashMap<>();
    private final Kosicek kosicek = new Kosicek();
    private final Random random = new Random();

    private Prostor aktualniProstor;
    private int teplo = 6;
    private int opilost = 3;
    private int penizeVPenezence = 200;
    private int drobne = 0;
    private int hodnotaDrobnych = 60;

    private int pocetTahu = 0;
    private int pocetVenkovnichTahu = 0;
    private int cekaniNaAutobus = 0;
    private int hledaniVTrni = 0;
    private int odevzdanePullitry = 0;

    private boolean maBryleNasazene = false;
    private boolean dvereHospodyOdemcene = false;
    private boolean odeselOknem = false;
    private boolean radaPoradil = false;
    private boolean mirekVyresen = false;
    private boolean penezenkaVracena = false;
    private boolean brutusUklidnen = false;
    private boolean vencaSplnen = false;
    private boolean ukolPullitryAktivni = false;
    private boolean ukolVencaAktivni = false;
    private boolean dvereDomuOdemcene = false;

    private String aktivniDialog = null;
    private String cekajiciPrikaz = null;
    private StavKonce stavKonce = StavKonce.HRA_BEZI;

    public HerniPlan() {
        NacitacDat.nactiSvet(this);
    }

    public void inicializujProstory(Map<String, Prostor> nacteneProstory, String startId) {
        prostory.clear();
        prostory.putAll(nacteneProstory);
        aktualniProstor = prostory.get(startId);
    }

    /**
     * Zpracuje uplynuti jednoho tahu (pohyb, cekani, hledani v trni).
     * Resi ubytek tepla (s ohledem na bundu) a postupne strizliveni kazde 3 tahy.
     */
    public String zpracujTah(boolean venkovniAkce, int zakladniZtrataTepla) {
        StringBuilder zprava = new StringBuilder();
        pocetTahu++;

        if (venkovniAkce && zakladniZtrataTepla > 0) {
            pocetVenkovnichTahu++;
            if (maBundu()) {
                if (pocetVenkovnichTahu % 2 == 0) {
                    zmenTeplo(-zakladniZtrataTepla);
                }
            } else {
                zmenTeplo(-zakladniZtrataTepla);
            }
        }

        if (pocetTahu % 3 == 0 && opilost > 0) {
            zmenOpilost(-1);
            zprava.append("Trochu jsi vystrizlivel. ");
        }

        vyhodnotKonecPodleStavu();
        return zprava.toString().trim();
    }

    public void vyhodnotKonecPodleStavu() {
        if (stavKonce != StavKonce.HRA_BEZI) {
            return;
        }
        if (teplo <= 0) {
            stavKonce = StavKonce.PODCHLAZENI;
        } else if (opilost >= 5) {
            stavKonce = StavKonce.OMDLENI;
        }
    }

    public void zmenTeplo(int delta) {
        teplo = Math.max(0, Math.min(10, teplo + delta));
        vyhodnotKonecPodleStavu();
    }

    public void zmenOpilost(int delta) {
        opilost = Math.max(0, Math.min(5, opilost + delta));
        vyhodnotKonecPodleStavu();
    }

    public boolean maBundu() {
        return kosicek.obsahuje("bunda");
    }

    public boolean maPenezenku() {
        return kosicek.obsahuje("penezenka");
    }

    public boolean zaplatZPenazenky(int castka) {
        if (!maPenezenku() || penizeVPenezence < castka) {
            return false;
        }
        penizeVPenezence -= castka;
        return true;
    }

    public boolean zaplatZDrobnych(int castka) {
        if (drobne < castka) {
            return false;
        }
        drobne -= castka;
        if (drobne == 0) {
            kosicek.odeber("drobne");
        }
        return true;
    }

    public void resetujSvetZeSouboru() {
        kosicek.vymazVse();
        drobne = 0;
        pocetTahu = 0;
        pocetVenkovnichTahu = 0;
        cekaniNaAutobus = 0;
        hledaniVTrni = 0;
        odevzdanePullitry = 0;
        maBryleNasazene = false;
        dvereHospodyOdemcene = false;
        odeselOknem = false;
        radaPoradil = false;
        mirekVyresen = false;
        penezenkaVracena = false;
        brutusUklidnen = false;
        vencaSplnen = false;
        ukolPullitryAktivni = false;
        ukolVencaAktivni = false;
        dvereDomuOdemcene = false;
        aktivniDialog = null;
        cekajiciPrikaz = null;
        stavKonce = StavKonce.HRA_BEZI;
        NacitacDat.nactiSvet(this);
    }

    public Prostor getAktualniProstor() { return aktualniProstor; }
    public void setAktualniProstor(Prostor prostor) { this.aktualniProstor = prostor; }
    public Prostor getProstor(String nazev) { return prostory.get(nazev); }
    public Map<String, Prostor> getVsechnyProstory() { return Collections.unmodifiableMap(prostory); }
    public Kosicek getKosicek() { return kosicek; }
    public Random getRandom() { return random; }

    public int getTeplo() { return teplo; }
    public void setTeplo(int teplo) { this.teplo = Math.max(0, Math.min(10, teplo)); }
    public int getOpilost() { return opilost; }
    public void setOpilost(int opilost) { this.opilost = Math.max(0, Math.min(5, opilost)); }
    public int getPenizeVPenezence() { return penizeVPenezence; }
    public void setPenizeVPenezence(int penizeVPenezence) { this.penizeVPenezence = Math.max(0, penizeVPenezence); }
    public int getDrobne() { return drobne; }
    public void setDrobne(int drobne) { this.drobne = Math.max(0, drobne); }
    public int getHodnotaDrobnych() { return hodnotaDrobnych; }
    public void setHodnotaDrobnych(int hodnotaDrobnych) { this.hodnotaDrobnych = hodnotaDrobnych; }

    public int getPocetTahu() { return pocetTahu; }
    public void setPocetTahu(int pocetTahu) { this.pocetTahu = pocetTahu; }
    public int getPocetVenkovnichTahu() { return pocetVenkovnichTahu; }
    public void setPocetVenkovnichTahu(int pocetVenkovnichTahu) { this.pocetVenkovnichTahu = pocetVenkovnichTahu; }
    public int getCekaniNaAutobus() { return cekaniNaAutobus; }
    public void setCekaniNaAutobus(int cekaniNaAutobus) { this.cekaniNaAutobus = cekaniNaAutobus; }
    public int getHledaniVTrni() { return hledaniVTrni; }
    public void setHledaniVTrni(int hledaniVTrni) { this.hledaniVTrni = hledaniVTrni; }
    public int getOdevzdanePullitry() { return odevzdanePullitry; }
    public void setOdevzdanePullitry(int odevzdanePullitry) { this.odevzdanePullitry = odevzdanePullitry; }

    public boolean isMaBryleNasazene() { return maBryleNasazene; }
    public void setMaBryleNasazene(boolean maBryleNasazene) { this.maBryleNasazene = maBryleNasazene; }
    public boolean isDvereHospodyOdemcene() { return dvereHospodyOdemcene; }
    public void setDvereHospodyOdemcene(boolean dvereHospodyOdemcene) { this.dvereHospodyOdemcene = dvereHospodyOdemcene; }
    public boolean isOdeselOknem() { return odeselOknem; }
    public void setOdeselOknem(boolean odeselOknem) { this.odeselOknem = odeselOknem; }
    public boolean isRadaPoradil() { return radaPoradil; }
    public void setRadaPoradil(boolean radaPoradil) { this.radaPoradil = radaPoradil; }
    public boolean isMirekVyresen() { return mirekVyresen; }
    public void setMirekVyresen(boolean mirekVyresen) { this.mirekVyresen = mirekVyresen; }
    public boolean isPenezenkaVracena() { return penezenkaVracena; }
    public void setPenezenkaVracena(boolean penezenkaVracena) { this.penezenkaVracena = penezenkaVracena; }
    public boolean isBrutusUklidnen() { return brutusUklidnen; }
    public void setBrutusUklidnen(boolean brutusUklidnen) { this.brutusUklidnen = brutusUklidnen; }
    public boolean isVencaSplnen() { return vencaSplnen; }
    public void setVencaSplnen(boolean vencaSplnen) { this.vencaSplnen = vencaSplnen; }
    public boolean isUkolPullitryAktivni() { return ukolPullitryAktivni; }
    public void setUkolPullitryAktivni(boolean ukolPullitryAktivni) { this.ukolPullitryAktivni = ukolPullitryAktivni; }
    public boolean isUkolVencaAktivni() { return ukolVencaAktivni; }
    public void setUkolVencaAktivni(boolean ukolVencaAktivni) { this.ukolVencaAktivni = ukolVencaAktivni; }
    public boolean isDvereDomuOdemcene() { return dvereDomuOdemcene; }
    public void setDvereDomuOdemcene(boolean dvereDomuOdemcene) { this.dvereDomuOdemcene = dvereDomuOdemcene; }

    public String getAktivniDialog() { return aktivniDialog; }
    public void setAktivniDialog(String aktivniDialog) { this.aktivniDialog = aktivniDialog; }
    public StavKonce getStavKonce() { return stavKonce; }
    public void setStavKonce(StavKonce stavKonce) { this.stavKonce = stavKonce; }

    public String getCekajiciPrikaz() { return cekajiciPrikaz; }
    public void setCekajiciPrikaz(String cekajiciPrikaz) { this.cekajiciPrikaz = cekajiciPrikaz; }
}
