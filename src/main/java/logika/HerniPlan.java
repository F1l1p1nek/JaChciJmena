package logika;

import java.util.*;

/** Herní svět a jeho lokality. */
public class HerniPlan {
    private final Map<String, Prostor> prostory = new LinkedHashMap<>();
    private Prostor aktualniProstor;
    private final Kosicek inventar = new Kosicek();
    public HerniPlan() {
        Prostor hospoda = pridej("hospoda", "Hospoda U Zlatého kohouta. Uvnitř je teplo, ale Pepa už zamyká.");
        Prostor park = pridej("park", "Zasněžený park. U cesty sedí Mirek, vedle něj je lavička a odpadkový koš.");
        Prostor kebab = pridej("kebab", "Kebab stánek. Za pultem stojí Ali a z grilu sálá příjemné teplo.");
        Prostor sef = pridej("sef", "Zahrada domu tvého šéfa. Za plotem hlídá pes Brutus; na plotě visí bunda.");
        Prostor zastavka = pridej("zastavka", "Autobusová zastávka. Na jízdním řádu je číslo linky a v dálce je slyšet motor.");
        Prostor zkratka = pridej("zkratka", "Úzká pěšina zarostlá trním. V houští se hrabe tvůj kamarád Venca.");
        Prostor domov = pridej("domov", "Předsíň tvého domu. Před tebou jsou zamčené vstupní dveře.");
        spoj(hospoda, park); spoj(park, kebab); spoj(kebab, sef); spoj(sef, domov); spoj(park, zastavka); spoj(park, zkratka); spoj(zastavka, domov); spoj(zkratka, domov);
        hospoda.vlozVec(new Vec("bryle", true));
        hospoda.vlozVec(new Vec("pullitr1", true)); hospoda.vlozVec(new Vec("pullitr2", true)); hospoda.vlozVec(new Vec("pullitr3", true));
        hospoda.vlozVec(new Vec("drobne", true));
        park.vlozVec(new Vec("klice", true));
        sef.vlozVec(new Vec("bunda", true));
        zkratka.vlozVec(new Vec("vencovy_klice", true));
        aktualniProstor = hospoda;
    }
    private Prostor pridej(String n, String p) { Prostor x = new Prostor(n,p); prostory.put(n,x); return x; }
    private void spoj(Prostor a, Prostor b) { a.setVychod(b); b.setVychod(a); }
    public Prostor getAktualniProstor() { return aktualniProstor; }
    public void setAktualniProstor(Prostor p) { aktualniProstor = p; }
    public Prostor getProstor(String n) { return prostory.get(n); }
    public Kosicek getInventar() { return inventar; }
    public Collection<Prostor> getProstory() { return prostory.values(); }
}
