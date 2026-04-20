package cz.upce.pc2t;

/**
 * Třída reprezentující bezpečnostního specialistu.
 * Obsahuje specifickou logiku pro výpočet rizikového skóre.
 */
public class SecuritySpecialist extends Zamestnanec {

    /**
     * Vytvoří nového bezpečnostního specialistu.
     *
     * @param jmeno       křestní jméno
     * @param prijmeni    příjmení
     * @param rokNarozeni rok narození
     */
    public SecuritySpecialist(String jmeno, String prijmeni, int rokNarozeni) {
        super(jmeno, prijmeni, rokNarozeni);
    }

    /**
     * Vytvoří nového bezpečnostního specialistu s předem určeným ID.
     *
     * @param id          ID zaměstnance
     * @param jmeno       křestní jméno
     * @param prijmeni    příjmení
     * @param rokNarozeni rok narození
     */
    public SecuritySpecialist(int id, String jmeno, String prijmeni, int rokNarozeni) {
        super(id, jmeno, prijmeni, rokNarozeni);
    }

    @Override
    public String getSkupina() {
        return "Bezpečnostní specialista";
    }

    @Override
    public String popisDovednosti() {
        return "Bezpečnostní analýza, výpočet rizikového skóre";
    }

    /**
     * Vypočítá rizikové skóre na základě počtu spolupracovníků a úrovní spolupráce.
     * (Zástupná logika – bude rozšířena v další fázi.)
     *
     * @return rizikové skóre
     */
    public double vypoctiRizikoveSkore() {
        if (getSpoluprace().isEmpty()) {
            return 0.0;
        }

        double skore = 0.0;
        for (Spoluprace s : getSpoluprace()) {
            switch (s.getUroven()) {
                case SPATNA -> skore += 3.0;
                case PRUMERNA -> skore += 1.0;
                case DOBRA -> skore += 0.5;
            }
        }
        return skore / getSpoluprace().size();
    }
}
