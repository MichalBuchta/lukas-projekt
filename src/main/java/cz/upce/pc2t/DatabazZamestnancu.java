package cz.upce.pc2t;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Správce databáze zaměstnanců v paměti.
 * Umožňuje přidávání zaměstnanců, vyhledávání a správu spolupráce.
 */
public class DatabazZamestnancu {

    /** Mapa zaměstnanců indexovaná podle ID pro rychlý přístup. */
    private final Map<Integer, Zamestnanec> zamestnanci;

    public DatabazZamestnancu() {
        this.zamestnanci = new HashMap<>();
    }

    /**
     * Přidá zaměstnance do databáze.
     *
     * @param zamestnanec zaměstnanec k přidání
     * @return true pokud byl zaměstnanec přidán, false pokud ID již existuje
     */
    public boolean pridatZamestnance(Zamestnanec zamestnanec) {
        if (zamestnanci.containsKey(zamestnanec.getId())) {
            return false;
        }
        zamestnanci.put(zamestnanec.getId(), zamestnanec);
        return true;
    }

    /**
     * Najde zaměstnance podle ID.
     *
     * @param id ID zaměstnance
     * @return nalezený zaměstnanec nebo null
     */
    public Zamestnanec najitPodleId(int id) {
        return zamestnanci.get(id);
    }

    /**
     * Vrátí seznam všech zaměstnanců.
     *
     * @return seznam zaměstnanců
     */
    public List<Zamestnanec> vsichniZamestnanci() {
        return new ArrayList<>(zamestnanci.values());
    }

    /**
     * Obnoví počítadlo ID na základě maximálního ID v databázi.
     * Měl by se volat po načtení dat ze souboru nebo databáze.
     */
    public void obnoviPocitadloID() {
        if (zamestnanci.isEmpty()) {
            Zamestnanec.resetIdPocitadlo();
            return;
        }
        
        int maxId = zamestnanci.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
        Zamestnanec.nastavitDalsiId(maxId + 1);
    }

    /**
     * Vrátí seznam zaměstnanců podle skupiny (typu).
     *
     * @param skupina název skupiny
     * @return filtrovaný seznam zaměstnanců
     */
    public List<Zamestnanec> zamestnanciPodleSkupiny(String skupina) {
        List<Zamestnanec> vysledek = new ArrayList<>();
        for (Zamestnanec z : zamestnanci.values()) {
            if (z.getSkupina().equals(skupina)) {
                vysledek.add(z);
            }
        }
        return vysledek;
    }

    /**
     * Přidá obousměrnou spolupráci mezi dvěma zaměstnanci.
     *
     * @param id1    ID prvního zaměstnance
     * @param id2    ID druhého zaměstnance
     * @param uroven úroveň spolupráce
     * @return true pokud byla spolupráce úspěšně přidána
     */
    public boolean pridatSpolupraci(int id1, int id2, UrovenSpoluprace uroven) {
        if (id1 == id2) {
            return false; // Zaměstnanec se nemůže spolupracovat sám se sebou
        }

        Zamestnanec z1 = najitPodleId(id1);
        Zamestnanec z2 = najitPodleId(id2);

        if (z1 == null || z2 == null) {
            return false;
        }

        // Kontrola, zda spolupráce již neexistuje
        for (Spoluprace s : z1.getSpoluprace()) {
            if (s.getSpolupracovnik().getId() == id2) {
                return false; // Spolupráce již existuje
            }
        }

        z1.pridatSpolupraci(new Spoluprace(z2, uroven));
        z2.pridatSpolupraci(new Spoluprace(z1, uroven));
        return true;
    }

    /**
     * Vrátí celkový počet zaměstnanců v databázi.
     *
     * @return počet zaměstnanců
     */
    public int pocetZamestnancu() {
        return zamestnanci.size();
    }

    /**
     * Odstraní zaměstnance z databáze včetně všech vazeb.
     *
     * @param id ID zaměstnance k odstranění
     * @return true pokud byl zaměstnanec odstraněn, false pokud neexistuje
     */
    public boolean odstranit(int id) {
        Zamestnanec z = zamestnanci.remove(id);
        if (z == null) {
            return false;
        }

        // Odstraní všechny vazby s tímto zaměstnancem
        for (Zamestnanec zamestnanec : zamestnanci.values()) {
            zamestnanec.getSpoluprace().removeIf(s -> s.getSpolupracovnik().getId() == id);
        }

        return true;
    }

    /**
     * Vrátí zaměstnance seřazené abecedně podle příjmení.
     *
     * @return seřazený seznam zaměstnanců
     */
    public List<Zamestnanec> vsichniAbecedne() {
        List<Zamestnanec> seznam = new ArrayList<>(zamestnanci.values());
        seznam.sort((a, b) -> a.getPrijmeni().compareTo(b.getPrijmeni()));
        return seznam;
    }

    /**
     * Vrátí zaměstnance skupiny seřazené abecedně podle příjmení.
     *
     * @param skupina název skupiny
     * @return seřazený seznam zaměstnanců
     */
    public List<Zamestnanec> skupinaPodleAbecedy(String skupina) {
        List<Zamestnanec> seznam = zamestnanciPodleSkupiny(skupina);
        seznam.sort((a, b) -> a.getPrijmeni().compareTo(b.getPrijmeni()));
        return seznam;
    }

    /**
     * Vrátí počet zaměstnanců v jednotlivých skupinách.
     *
     * @return mapu skupiny -> počet zaměstnanců
     */
    public Map<String, Integer> poctyPodleSkupin() {
        Map<String, Integer> pocty = new HashMap<>();
        for (Zamestnanec z : zamestnanci.values()) {
            String skupina = z.getSkupina();
            pocty.put(skupina, pocty.getOrDefault(skupina, 0) + 1);
        }
        return pocty;
    }

    /**
     * Vrátí zaměstnance s nejvíce vazbami.
     *
     * @return zaměstnanec s nejvíce vazbami nebo null pokud je databáze prázdná
     */
    public Zamestnanec naleziNejviceSpolupracovniku() {
        return zamestnanci.values().stream()
                .max((a, b) -> Integer.compare(a.getSpoluprace().size(), b.getSpoluprace().size()))
                .orElse(null);
    }

    /**
     * Vrátí převažující úroveň spolupráce v databázi.
     *
     * @return převažující úroveň nebo null pokud žádné nejsou
     */
    public UrovenSpoluprace prevaziJiciUroven() {
        Map<UrovenSpoluprace, Integer> pocty = new HashMap<>();

        for (Zamestnanec z : zamestnanci.values()) {
            for (Spoluprace s : z.getSpoluprace()) {
                UrovenSpoluprace uroven = s.getUroven();
                pocty.put(uroven, pocty.getOrDefault(uroven, 0) + 1);
            }
        }

        if (pocty.isEmpty()) {
            return null;
        }

        return Collections.max(pocty.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    /**
     * Vrátí statistiky pro zaměstnance.
     *
     * @param id ID zaměstnance
     * @return mapu se statistikami nebo null pokud zaměstnanec neexistuje
     */
    public Map<String, Object> ziskejStatistikyZamestnance(int id) {
        Zamestnanec z = najitPodleId(id);
        if (z == null) {
            return null;
        }

        Map<String, Object> statistiky = new HashMap<>();
        statistiky.put("jmeno", z.getJmeno());
        statistiky.put("prijmeni", z.getPrijmeni());
        statistiky.put("id", z.getId());
        statistiky.put("skupina", z.getSkupina());
        statistiky.put("rokNarozeni", z.getRokNarozeni());
        statistiky.put("pocetSpoluprace", z.getSpoluprace().size());

        // Počty podle úrovně
        Map<UrovenSpoluprace, Integer> poctyUroven = new HashMap<>();
        for (Spoluprace s : z.getSpoluprace()) {
            UrovenSpoluprace uroven = s.getUroven();
            poctyUroven.put(uroven, poctyUroven.getOrDefault(uroven, 0) + 1);
        }
        statistiky.put("poctyUroven", poctyUroven);

        // Průměrné skóre (1=špatná, 2=průměrná, 3=dobrá)
        if (!z.getSpoluprace().isEmpty()) {
            double soucet = 0;
            for (Spoluprace s : z.getSpoluprace()) {
                switch (s.getUroven()) {
                    case SPATNA -> soucet += 1.0;
                    case PRUMERNA -> soucet += 2.0;
                    case DOBRA -> soucet += 3.0;
                }
            }
            double priemer = soucet / z.getSpoluprace().size();
            statistiky.put("prumerSkore", priemer);
        }

        return statistiky;
    }

    /**
     * Kontroluje, zda zaměstnanec s danými údaji již existuje.
     *
     * @param jmeno jméno
     * @param prijmeni příjmení
     * @param rokNarozeni rok narození
     * @return true pokud zaměstnanec existuje
     */
    public boolean existujeZamestnnanec(String jmeno, String prijmeni, int rokNarozeni) {
        for (Zamestnanec z : zamestnanci.values()) {
            if (z.getJmeno().equalsIgnoreCase(jmeno) &&
                    z.getPrijmeni().equalsIgnoreCase(prijmeni) &&
                    z.getRokNarozeni() == rokNarozeni) {
                return true;
            }
        }
        return false;
    }
}
