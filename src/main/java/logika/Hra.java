package logika;

import java.text.Normalizer;
import java.util.*;

/** Herní logika adventury Poslední půllitr. */
public class Hra implements IHra {
    private final HerniPlan plan = new HerniPlan();
    private boolean konec;
    private int opilost = 3, teplo = 6, tahy, cekaniAutobusu, penize;
    private boolean bryleNasazene, pepaOdemkl, mirekVyresen, penezena, pesUklidnen, sefProbuzen, bunda, vencovyKliceNalezeny, termoska;
    private boolean radaZiskana, pullitryOdevzdany, domovOdemcen, spatnyAutobus;
    private int hledaniTrni;
    private String epilog = "Díky, že sis zahrál.";

    @Override public String vratUvitani() {
        return "POSLEDNÍ PŮLLITR\nMrazivá noc, menší město. Jsi Franta a po dlouhém večeru v hospodě se potřebuješ dostat domů.\n"+
                "Začínáš s opilostí 3/5 a teplem 6/10. Brýle nemáš nasazené.\n\n"+popisAktualniho()+"\n\nNapiš 'napoveda' pro seznam příkazů.";
    }
    @Override public String vratEpilog() { return "\n"+epilog+"\n"+(konec ? "" : "Hra byla ukončena."); }
    @Override public boolean konecHry() { return konec; }

    @Override public String zpracujPrikaz(String radek) {
        if (konec) return "Hra už skončila.";
        String vstup = normalizuj(radek == null ? "" : radek.trim());
        if (vstup.isEmpty()) return "Napiš nějaký příkaz.";
        String[] casti = vstup.split("\\s+");
        String prikaz = casti[0]; String arg = casti.length > 1 ? String.join(" ", Arrays.copyOfRange(casti,1,casti.length)) : "";
        String vysledek;
        switch (prikaz) {
            case "napoveda": case "pomoc": vysledek = napoveda(); break;
            case "stav": vysledek = stav(); break;
            case "inventar": case "inventář": vysledek = inventar(); break;
            case "ukoly": vysledek = ukoly(); break;
            case "konec": konec = true; epilog = "Franta to dnes vzdává. Snad se domů dostane zítra."; return "Ukončil jsi hru.";
            case "jdi": case "jit": vysledek = jdi(arg); break;
            case "prohledni": case "prohledej": vysledek = prohledni(arg); break;
            case "vezmi": case "seber": vysledek = vezmi(arg); break;
            case "poloz": vysledek = poloz(arg); break;
            case "pouzij": vysledek = pouzij(arg); break;
            case "mluv": vysledek = mluv(arg); break;
            case "dej": vysledek = dej(arg); break;
            case "kup": vysledek = kup(arg); break;
            case "cekej": vysledek = cekej(); break;
            default: vysledek = "Tomuto příkazu nerozumím. Zadej napoveda pro seznam příkazů.";
        }
        return vysledek;
    }
    private String normalizuj(String s) { return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "").replaceAll("\\s+", " ").trim(); }
    private String misto() { return plan.getAktualniProstor().getNazev(); }
    private boolean venku() { return !misto().equals("hospoda") && !misto().equals("domov"); }
    private String napoveda() { return "Příkazy: jdi <lokalita>, prohledni <misto>, vezmi <predmet>, poloz <predmet>, mluv <postava>, pouzij <predmet> [objekt], dej <predmet> <postava>, kup <predmet>, cekej, stav, inventar, ukoly, napoveda, konec.\n"+
            "Lokality: park, kebab, sef, zastavka, zkratka, domov.\nTip: Brýle najdeš v hospodě pod lavicí. Zkus 'prohledni lavice'."; }
    private String stav() { String t = opilost >= 3 ? "Je ti docela fajn. (skutečné teplo kvůli opilosti nevnímáš)" : "Teplo: "+teplo+"/10"; return t+"\nOpilost: "+opilost+"/5"+(opilost<=1?" (střízlivý)":opilost<=3?" (opilý)":" (hodně opilý)"); }
    private String inventar() { return plan.getInventar().getVeci().isEmpty() ? "V kapsách máš jen drobky a účtenku." : "U sebe máš: "+String.join(", ", plan.getInventar().getVeci().stream().map(Vec::getNazev).toList()); }
    private String ukoly() { return "HLAVNÍ ÚKOL – Dostat se domů: brýle "+(plan.getInventar().obsahuje("bryle")?"✓":"✗")+", klíče "+(plan.getInventar().obsahuje("klice")?"✓":"✗")+", peněženka "+(penezena?"✓":"✗")+".\nVEDLEJŠÍ ÚKOL – Půllitry: "+(pullitryOdevzdany?"splněno":"nesplněno")+".\nVEDLEJŠÍ ÚKOL – Vencovy klíče: "+(termoska?"splněno":vencovyKliceNalezeny?"klíče nalezeny":"nesplněno"); }
    private String popisAktualniho() {
        String popis = plan.getAktualniProstor().getPopis();
        if (misto().equals("hospoda") && !bryleNasazene) popis += " Vidíš jen rozmazané obrysy a světla.";
        if (!plan.getAktualniProstor().getVeci().isEmpty()) popis += "\nV okolí můžeš najít: "+String.join(", ", plan.getAktualniProstor().getVeci().stream().map(Vec::getNazev).toList())+".";
        return popis+"\nVýchody: "+String.join(", ", plan.getAktualniProstor().getVychody().stream().map(Prostor::getNazev).toList());
    }
    private String jdi(String kam) {
        if (kam.isEmpty()) return "Kam mám jít?";
        kam = kam.replace("u zlateho kohouta", "hospoda").replace("kebab stanek", "kebab").replace("dum sefa", "sef").replace("autobusova zastavka", "zastavka").replace("zkratka houstim", "zkratka");
        Prostor cil = plan.getAktualniProstor().vratSousedniProstor(kam);
        if (cil == null) return "Tímto směrem cesta nevede.";
        if (misto().equals("hospoda") && kam.equals("park") && !pepaOdemkl && opilost < 3) return "Hlavní dveře jsou zamčené. Oknem můžeš vylézt jen s opilostí alespoň 3.";
        if (misto().equals("hospoda") && kam.equals("park") && !pepaOdemkl && opilost >= 3) { /* okno */ }
        if (misto().equals("park") && !mirekVyresen) return "Mirek ti blokuje cestu. Nejdřív s ním vyřeš rozhovor.";
        if (misto().equals("zkratka") && kam.equals("domov") && opilost < 3) return "Střízlivý se houštím neprotáhneš. Potřebuješ opilost alespoň 3.";
        if (misto().equals("park") && kam.equals("zkratka") && opilost < 3) return "Do houští se dostaneš jen s opilostí alespoň 3.";
        if (misto().equals("zastavka") && kam.equals("domov")) {
            if (cekaniAutobusu < 3) return "Autobus ještě nepřijel. Zkus několikrát 'cekej'.";
            if (!penezena || penize < 30) return "Nemáš na jízdenku (30 Kč).";
            if (!bryleNasazene) { spatnyAutobus = true; konec = true; epilog = "Nastoupil jsi do špatného autobusu. Bez brýlí jsi přehlédl číslo linky. Konečná."; return epilog; }
            penize -= 30; plan.setAktualniProstor(cil); tah(); return "Nastoupil jsi do správného autobusu a dovezl ses domů.\n"+popisAktualniho();
        }
        plan.setAktualniProstor(cil);
        if (misto().equals("domov")) return popisAktualniho()+"\nDveře jsou zamčené. Potřebuješ klíče a nasazené brýle.";
        tah(); return popisAktualniho()+"\n"+stav();
    }
    private void tah() { tahy++; if (venku()) { int pokles = bunda && tahy % 2 == 0 ? 0 : (misto().equals("zkratka") ? 2 : 1); teplo -= pokles; } if (tahy % 3 == 0 && opilost > 0) opilost--; kontrola(); }
    private void kontrola() { if (teplo <= 0) { teplo=0; konec=true; epilog="Franta prochladl a zmrzl. Měl ses lépe obléct nebo najíst."; } else if (opilost >= 5) { opilost=5; konec=true; epilog="Franta se opil tak, že omdlel ve sněhu. Ráno ho čeká nepříjemné probuzení."; } }
    private String prohledni(String co) {
        if (co.isEmpty()) return "Co mám prohledat?";
        if (misto().equals("hospoda") && (co.equals("lavice") || co.equals("mistnost") || co.equals("místnost"))) return plan.getAktualniProstor().obsahujeVec("bryle") ? "Pod lavicí nahmatáš obroučky svých zapomenutých brýlí." : "Pod lavicí už nic není. Na stolech zůstaly půllitry.";
        if (misto().equals("hospoda") && co.equals("zem")) return "Na zemi se válí pár drobných. Můžeš je sebrat příkazem 'vezmi drobne'.";
        if (misto().equals("park") && co.equals("kos")) { if (opilost < 3) return "Do koše se hrabat nebudeš. Musíš být trochu víc opilý."; return plan.getAktualniProstor().obsahujeVec("klice") ? "V koši se přehrabuješ a nahmatal jsi klíče od domu." : "V koši už nic zajímavého není."; }
        if (misto().equals("zkratka") && co.equals("trni")) { if (!bryleNasazene) return "Bez brýlí v trní nahmatáš jen trní a bláto."; tah(); hledaniTrni++; if (hledaniTrni >= 2 && !vencovyKliceNalezeny) { vencovyKliceNalezeny=true; return "Po chvíli hledání nacházíš Vencovy klíče! Můžeš mu je předat."; } return "Prohledáváš trní, ale zatím nic. Zkus to ještě jednou."; }
        return "Tady nic takového nevidíš.";
    }
    private String vezmi(String co) {
        if (co.isEmpty()) return "Co mám sebrat?";
        if (co.equals("bryle") && !misto().equals("hospoda")) return "Tady brýle nejsou.";
        Vec v = plan.getAktualniProstor().vyberVec(co);
        if (v == null) return co+" tu není.";
        plan.getInventar().vloz(v);
        if (co.equals("drobne")) { penize += 60; return "Sebral jsi drobné. Máš 60 Kč."; }
        if (co.startsWith("pullitr")) return "Sebral jsi prázdný půllitr.";
        return "Sebral jsi "+co+".";
    }
    private String poloz(String co) { Vec v=plan.getInventar().odeber(co); if(v==null)return "Tento předmět nemáš u sebe."; plan.getAktualniProstor().vlozVec(v); return "Odložil jsi "+co+"."; }
    private String pouzij(String co) {
        if (co.isEmpty()) return "Co mám použít?";
        if (co.equals("bryle")) { if (!plan.getInventar().obsahuje("bryle")) return "Brýle nemáš u sebe."; bryleNasazene=true; return "Nasadil sis brýle. Konečně vidíš svět ostře."; }
        if (co.equals("pivo")) { if(!plan.getInventar().obsahuje("pivo"))return "Pivo nemáš."; plan.getInventar().odeber("pivo"); opilost++; teplo++; kontrola(); return "Vypil jsi pivo. Zahřálo tě, ale opilost stoupla.\n"+stav(); }
        if (co.equals("slivovice")) { if(!plan.getInventar().obsahuje("slivovice"))return "Slivovici nemáš."; plan.getInventar().odeber("slivovice"); opilost+=2; teplo+=2; kontrola(); return "Lokl sis slivovice. Pálí jako čert.\n"+stav(); }
        if (co.equals("kebab")) { if(!plan.getInventar().obsahuje("kebab"))return "Kebab nemáš."; plan.getInventar().odeber("kebab"); opilost=Math.max(0,opilost-1); teplo=Math.min(10,teplo+3); return "Snědl jsi kebab. Je ti lépe."; }
        if (co.equals("termoska") || co.equals("caj")) { if(!termoska)return "Termosku s čajem nemáš."; termoska=false; opilost=Math.max(0,opilost-1); teplo=Math.min(10,teplo+3); return "Vypil jsi čaj. Zahřál tě a trochu vystřízlivěl."; }
        if (co.equals("klice dvere") || co.equals("klice dvere domu")) { if(!misto().equals("domov"))return "Tady žádné vstupní dveře nejsou."; if(!plan.getInventar().obsahuje("klice"))return "Nemáš klíče od domu."; if(!bryleNasazene)return "Netrefíš zámek. Potřebuješ nasazené brýle."; konec=true; domovOdemcen=true; epilog=penezena?"Franta odemkl dveře a vstoupil domů. Má klíče, brýle i peněženku. Dobrý konec!":"Franta je doma, ale bez peněženky. Ráno bude bída. Neúplný konec."; return "Klíčem odemykáš dveře a konečně jsi doma!\n"+epilog; }
        if (co.startsWith("pivo ")) return "Pivo můžeš vypít příkazem 'pouzij pivo'.";
        return "Tento předmět nelze použít.";
    }
    private String mluv(String kdo) {
        if(kdo.isEmpty())return "S kým mám mluvit?";
        if(kdo.equals("pepa") && misto().equals("hospoda")) return dialogPepa();
        if((kdo.equals("rada")||kdo.equals("rada")) && misto().equals("hospoda")) return dialogRada();
        if(kdo.equals("mirek") && misto().equals("park")) return dialogMirek();
        if(kdo.equals("ali") && misto().equals("kebab")) return "Ali: Čau Franto! Kebab za 60 Kč, klobása za 20 Kč. Kup si, co potřebuješ.";
        if(kdo.equals("brutus") && misto().equals("sef")) return pesUklidnen?"Brutus spokojeně vrtí ocasem.":"Brutus na tebe vrčí. Vypadá hladově.";
        if(kdo.equals("sef") && misto().equals("sef")) return sefProbuzen?"Šéf: Zítra v osm v práci! A teď už běž.":"Šéf tvrdě spí. Nechceš ho budit.";
        if(kdo.equals("venca") && misto().equals("zkratka")) return dialogVenca();
        return "Nikdo takový tu není.";
    }
    private String dialogPepa() { long n=plan.getInventar().getVeci().stream().filter(v->v.getNazev().startsWith("pullitr")).count(); if(n>=3&&!pullitryOdevzdany){ for(int i=1;i<=3;i++)plan.getInventar().odeber("pullitr"+i); pullitryOdevzdany=true; pepaOdemkl=true; plan.getInventar().vloz(new Vec("slivovice",true)); return "Pepa: No vida, všechny tři půllitry! Dveře máš odemčené. A tady máš trochu slivovice na cestu."; } return "Pepa: Jestli chceš ven hlavními dveřmi, dones mi tři prázdné půllitry ze stolů. A nasaď si ty brýle, ať vůbec víš, s kým mluvíš."; }
    private String dialogRada() { if(radaZiskana)return "Ráďa: Říkal jsem ti to – klíče budou v koši, Mirek chce střízlivého člověka a houštím se dá zkrátit cesta."; if(penize<60)return "Ráďa: Radím jen kámošům s pivem. Dvě piva stojí 60 Kč."; penize-=60; opilost++; teplo++; radaZiskana=true; kontrola(); return "Ráďa: Na zdraví! Klíče ti nejspíš spadly v parku do koše. Mirek vrátí peněženku jen někomu, kdo je v pohodě. A houštím se dá zkrátit cesta, když se nebojíš."; }
    private String dialogMirek() { if(!mirekVyresen)return "Mirek: Kam tak spěcháš, Franto? Něco na zahřátí by nebylo?\nMůžeš mu dát slivovici příkazem 'dej slivovice mirek', nebo s ním zkusit společně pít, když máš opilost alespoň 2."; if(!penezena && opilost<=2){penezena=true;penize=200;return "Mirek: Tady máš tu peněženku. Našel jsem ji cestou. Je v ní 200 Kč.";} if(!penezena)return "Mirek: Peněženku ti vrátím, až budeš střízlivější."; return "Mirek: Tak běž, Franto. A dávej na sebe pozor."; }
    private String dialogVenca() { if(termoska)return "Venca: Díky za pomoc s klíči!"; return "Venca: Franto! Pomoz mi najít klíče od auta. V trní je hledej příkazem 'prohledni trni' (potřebuješ brýle)."; }
    private String dej(String co) { String[] a=co.split("\\s+"); if(a.length<2)return "Komu mám co dát? Použij 'dej predmet postava'."; String predmet=a[0], komu=a[1]; if(komu.equals("mirek")&&misto().equals("park")&&predmet.equals("slivovice")&&plan.getInventar().obsahuje("slivovice")){plan.getInventar().odeber("slivovice");mirekVyresen=true;opilost=Math.min(4,opilost);teplo=Math.min(10,teplo+2);return "Mirek vypije slivovici a uvolní cestu. Můžeš pokračovat.";} if(komu.equals("mirek")&&misto().equals("park")&&predmet.equals("pivo"))return "Mirek: Pivo? To beru. (V této verzi ale potřebuješ slivovici nebo společné pití.)"; if(komu.equals("brutus")&&misto().equals("sef")&&predmet.equals("klobasa")&&plan.getInventar().obsahuje("klobasa")){plan.getInventar().odeber("klobasa");if(opilost>=3){sefProbuzen=true;return "Brutus zaštěká i přes klobásu. Šéf se probudil: Zítra v osm v práci! Zdržel tě.";}pesUklidnen=true;return "Dal jsi Brutovi klobásu. Spokojeně ji snědl a nechal tě projít.";} if(komu.equals("venca")&&misto().equals("zkratka")&&predmet.equals("vencovy_klice")&&vencovyKliceNalezeny){vencovyKliceNalezeny=false;termoska=true;plan.getInventar().vloz(new Vec("termoska",true));return "Venca: To jsou ony! Díky, kámo. Tady máš termosku s čajem.";} if(komu.equals("pepa")&&misto().equals("hospoda")&&predmet.startsWith("pullitr"))return "Pepa: Přines mi všechny tři půllitry najednou."; return "Takhle to nejde."; }
    private String kup(String co) { if(misto().equals("hospoda")&&co.equals("pivo")){if(penize<30)return "Nemáš dostatek peněz.";penize-=30;plan.getInventar().vloz(new Vec("pivo",true));return "Koupil sis pivo za 30 Kč.";} if(misto().equals("kebab")){if(!penezena)return "Ali: Bez peněženky ti nic neprodám.";int cena=co.equals("kebab")?60:co.equals("klobasa")?20:-1;if(cena<0)return "Ali prodává kebab (60 Kč) a klobásu (20 Kč).";if(penize<cena)return "Nemáš dostatek peněz.";penize-=cena;plan.getInventar().vloz(new Vec(co,true));return "Koupil sis "+co+" za "+cena+" Kč.";} return "Tady nic koupit nemůžeš."; }
    private String cekej() { if(!misto().equals("zastavka"))return "Tady nemá smysl čekat na autobus."; cekaniAutobusu++; tah(); if(cekaniAutobusu>=3)return "Po třetím čekání přijíždí autobus číslo 14!"; return "Čekáš na autobus... ("+cekaniAutobusu+"/3)"; }
}
