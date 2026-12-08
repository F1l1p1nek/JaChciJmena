package logika;

/**
 * Ridi cislovane rozhovory s NPC postavami bez pouziti Scanneru v logice.
 */
public class DialogManager {

    public static String zahajDialog(HerniPlan plan, String jmenoPostavy) {
        Prostor prostor = plan.getAktualniProstor();
        Postava postava = prostor.najdiPostavu(jmenoPostavy);
        if (postava == null || jmenoPostavy.equals("sef")) {
            return "Nikdo takovy tu neni.";
        }

        switch (jmenoPostavy) {
            case "pepa":
                if (!plan.isMaBryleNasazene()) {
                    return "Pepa: \"Bez bryli s tebou o dverich mluvit nebudu, ani nevidis na cestu!\"";
                }
                if (plan.isOdeselOknem()) {
                    return "Pepa: \"Vylezl jsi oknem jako zlodej, ted uz po mne nic nechtej.\"";
                }
                if (plan.isDvereHospodyOdemcene()) {
                    return "Pepa: \"Dvere jsou odemcene a slivovici uz mas. Tak maz domu!\"";
                }
                plan.setUkolPullitryAktivni(true);
                plan.setAktivniDialog("pepa");
                return "Pepa se na tebe mrzute podiva: \"Nazdar Franto, konecne vidis? Jestli chces pustit ven, dones mi ty tri prazdne pullitry ze stolu, co tu po vas zustaly.\"\n"
                        + "1 - Odevzdat sebrane pullitry\n"
                        + "2 - Zeptat se, co za to dostanu\n"
                        + "0 - Ukoncit rozhovor";

            case "rada":
                plan.setAktivniDialog("rada");
                return "Rada sedi u baru a pokyvuje hlavou: \"Radim jen kamosum s pivem. Kup dve piva (jedno pro me, jedno pro tebe) a pripijeme si!\"\n"
                        + "1 - Pripit si s Radou (vyzaduje 2x pivo)\n"
                        + "2 - Pripomenout Radovu radu\n"
                        + "0 - Ukoncit rozhovor";

            case "mirek":
                plan.setAktivniDialog("mirek");
                return "Bezdomovec Mirek sedi primo v ceste a v ruce svira tvoji penezenku: \"Kam spechas, kamarade? Tudy jen tak neprojdes.\"\n"
                        + "1 - Nabidnout Mirkovi slivovici na zahrati\n"
                        + "2 - Popit s Mirkem (vyzaduje opilost alespon 2)\n"
                        + "3 - Rict: \"Dej mi tu penezenku, je to moje!\"\n"
                        + "0 - Ukoncit rozhovor";

            case "ali":
                plan.setAktivniDialog("ali");
                return "Ali se usmeje spoza pultu: \"Salam alejkum! Mam cerstvy kebab za 60 Kc nebo klobasu za 20 Kc.\"\n"
                        + "1 - Koupit kebab (60 Kc)\n"
                        + "2 - Koupit klobasu (20 Kc)\n"
                        + "0 - Ukoncit rozhovor";

            case "brutus":
                return "Pes Brutus na tebe ceni zuby a tise vrci. Mozna by ho uklidnila klobasa (prikaz 'dej klobasa brutus').";

            case "venca":
                if (plan.isVencaSplnen()) {
                    return "Venca: \"Diky moc za ty klice, Franto! Bez radsi domu, nez zmrznes.\"";
                }
                plan.setAktivniDialog("venca");
                return "Venca se plazi v trni: \"Franto! Pomoz mi, ztratil jsem v tomhle krovi klice od auta!\"\n"
                        + "1 - Pomoct Vencovi hledat klice\n"
                        + "2 - Odmitnout a jit dal\n"
                        + "3 - Zeptat se na cestu domu\n"
                        + "0 - Ukoncit rozhovor";

            default:
                return "Nikdo takovy tu neni.";
        }
    }

    public static String zpracujVolbu(HerniPlan plan, String vstup) {
        String dialog = plan.getAktivniDialog();
        int volba;
        try {
            volba = Integer.parseInt(vstup.trim());
        } catch (NumberFormatException e) {
            return "Vyber cislo z nabidky.";
        }

        if (volba == 0) {
            plan.setAktivniDialog(null);
            return "Ukoncil jsi rozhovor.";
        }

        switch (dialog) {
            case "pepa":
                if (volba == 1) {
                    plan.setAktivniDialog(null);
                    int pocet = plan.getKosicek().spocitej("pullitr");
                    if (pocet == 0) {
                        return "Nemas u sebe zadny pullitr. Posbirej je ze stolu (prikaz 'vezmi pullitr').";
                    }
                    for (int i = 0; i < pocet; i++) {
                        plan.getKosicek().odeber("pullitr");
                        plan.setOdevzdanePullitry(plan.getOdevzdanePullitry() + 1);
                    }
                    if (plan.getOdevzdanePullitry() >= 3) {
                        plan.setDvereHospodyOdemcene(true);
                        plan.getKosicek().vloz(Vec.vytvorSlivovici());
                        return "Odevzdal jsi vsechny 3 pullitry! Pepa odemkl hlavni dvere a dal ti slivovici na cestu.";
                    }
                    return "Odevzdal jsi " + pocet + " pullitr(y). Zbyva donest jeste " + (3 - plan.getOdevzdanePullitry()) + ".";
                } else if (volba == 2) {
                    plan.setAktivniDialog(null);
                    return "Pepa: \"Odemknu ti hlavni dvere a pridam panaka slivovice na cestu.\"";
                }
                return "Vyber cislo z nabidky.";

            case "rada":
                if (volba == 1) {
                    plan.setAktivniDialog(null);
                    if (plan.getKosicek().spocitej("pivo") < 2) {
                        return "Rada: \"Radim jen kamosum s pivem. Kup dve piva u baru (potrebujes drobne ze zeme).\"";
                    }
                    if (plan.getOpilost() + 1 >= 5) {
                        return "Rada: \"Tohle uz bys neprezil, kamarade. Mas dost.\"";
                    }
                    plan.getKosicek().odeber("pivo");
                    plan.getKosicek().odeber("pivo");
                    plan.zmenOpilost(1);
                    plan.zmenTeplo(1);
                    plan.setRadaPoradil(true);
                    return "Pripili jste si s Radou! (+1 opilost, +1 teplo)\n"
                            + "Rada: \"Klice ti v parku spadly do kose, ale musis se v nem hrabat dost nality. "
                            + "Mirek ti vrati penezenku jen kdyz budes v pohode (strizlivejsi). A houstim se da projit, jen kdyz se nebojis.\"";
                } else if (volba == 2) {
                    plan.setAktivniDialog(null);
                    if (!plan.isRadaPoradil()) {
                        return "Rada: \"Nejdriv kup dve piva a pripijeme si!\"";
                    }
                    return "Rada: \"Klice jsou v parku v kosi (musis byt opily), penezenku ma Mirek (musis byt strizlivejsi).\"";
                }
                return "Vyber cislo z nabidky.";

            case "mirek":
                if (volba == 1) {
                    plan.setAktivniDialog(null);
                    if (!plan.getKosicek().obsahuje("slivovice")) {
                        return "Nemas u sebe zadnou slivovici.";
                    }
                    plan.getKosicek().odeber("slivovice");
                    plan.setMirekVyresen(true);
                    if (plan.getOpilost() <= 2 && !plan.isPenezenkaVracena()) {
                        plan.setPenezenkaVracena(true);
                        plan.getKosicek().vloz(Vec.vytvorPenezenku());
                        return "Mirek si lokl slivovice, uvolnil ti cestu a protoze vypadas rozumne, vratil ti i tvoji penezenku (200 Kc)!";
                    }
                    return "Mirek si s chuti lokl slivovice a uvolnil ti cesty z parku. Penezenku ti ale nevrati, dokud trochu nevystrizlivis.";
                } else if (volba == 2) {
                    plan.setAktivniDialog(null);
                    if (plan.getOpilost() < 2) {
                        return "Mirek: \"Jsi moc strizlivy, s tebou pit nebudu.\"";
                    }
                    plan.zmenOpilost(2);
                    plan.zmenTeplo(2);
                    plan.setMirekVyresen(true);
                    if (plan.getStavKonce() == StavKonce.OMDLENI) {
                        return "Dal jsi si s Mirkem poradne do nosu (+2 opilost, +2 teplo)... az jsi omdlel!";
                    }
                    return "Popili jste s Mirkem (+2 opilost, +2 teplo). Mirek te bere jako partaka a uvolnil ti cesty z parku!";
                } else if (volba == 3) {
                    plan.setAktivniDialog(null);
                    if (plan.isPenezenkaVracena()) {
                        return "Penezenku uz mas u sebe.";
                    }
                    if (plan.getOpilost() <= 2) {
                        plan.setPenezenkaVracena(true);
                        plan.setMirekVyresen(true);
                        plan.getKosicek().vloz(Vec.vytvorPenezenku());
                        return "Mirek: \"No jo, uz vypadas rozumne. Tady ji mas.\" Ziskal jsi penezenku (200 Kc) a cesta je volna!";
                    }
                    return "Mirek: \"Prochlastas ji! Vrat se, az trochu vystrizlivis (opilost nejvys 2).\"";
                }
                return "Vyber cislo z nabidky.";

            case "ali":
                plan.setAktivniDialog(null);
                if (volba == 1) {
                    return new PrikazKup(plan).provedPrikaz("kebab");
                } else if (volba == 2) {
                    return new PrikazKup(plan).provedPrikaz("klobasa");
                }
                return "Vyber cislo z nabidky.";

            case "venca":
                plan.setAktivniDialog(null);
                if (volba == 1) {
                    plan.setUkolVencaAktivni(true);
                    return "Venca: \"Super! Nasad si bryle a prohledej trni ('prohledni trni') dvakrat za sebou, urcite je najdes.\"";
                } else if (volba == 2) {
                    return "Venca: \"Nevadi, zkusim to sam. Cesta domu vede rovne dal za houstim.\"";
                } else if (volba == 3) {
                    return "Venca: \"Staci jit rovne ('jdi domov'), ale bacha na zimu, v trni je ledovo.\"";
                }
                return "Vyber cislo z nabidky.";

            default:
                plan.setAktivniDialog(null);
                return "Vyber cislo z nabidky.";
        }
    }
}
