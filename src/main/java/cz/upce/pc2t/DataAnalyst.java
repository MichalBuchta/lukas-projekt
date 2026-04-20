package cz.upce.pc2t;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Třída reprezentující datového analytika.
 * Obsahuje specifickou logiku pro hledání společných spolupracovníků.
 */
public class DataAnalyst extends Zamestnanec {

    /**
     * Vytvoří nového datového analytika.
     *
     * @param jmeno       křestní jméno
     * @param prijmeni    příjmení
     * @param rokNarozeni rok narození
     */
    public DataAnalyst(String jmeno, String prijmeni, int rokNarozeni) {
        super(jmeno, prijmeni, rokNarozeni);
    }

    /**
     * Vytvoří nového datového analytika s předem určeným ID.
     *
     * @param id          ID zaměstnance
     * @param jmeno       křestní jméno
     * @param prijmeni    příjmení
     * @param rokNarozeni rok narození
     */
    public DataAnalyst(int id, String jmeno, String prijmeni, int rokNarozeni) {
        super(id, jmeno, prijmeni, rokNarozeni);
    }

    @Override
    public String getSkupina() {
        return "Datový analytik";
    }

    @Override
    public String popisDovednosti() {
        return "Analýza dat, hledání společných spolupracovníků";
    }

    /**
     * Najde společné spolupracovníky s jiným zaměstnancem.
     * (Zástupná logika – bude rozšířena v další fázi.)
     *
     * @param druhy druhý zaměstnanec pro porovnání
     * @return seznam společných spolupracovníků
     */
    public List<Zamestnanec> najdiSpolecneSpolupracovniky(Zamestnanec druhy) {
        Set<Integer> mojeIds = new HashSet<>();
        for (Spoluprace s : this.getSpoluprace()) {
            mojeIds.add(s.getSpolupracovnik().getId());
        }

        List<Zamestnanec> spolecni = new ArrayList<>();
        Set<Integer> pridani = new HashSet<>();
        for (Spoluprace s : druhy.getSpoluprace()) {
            int id = s.getSpolupracovnik().getId();
            if (mojeIds.contains(id) && pridani.add(id)) {
                spolecni.add(s.getSpolupracovnik());
            }
        }
        return spolecni;
    }
}
