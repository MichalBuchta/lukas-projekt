package cz.upce.pc2t;

/**
 * Výčtový typ pro úroveň spolupráce mezi zaměstnanci.
 */
public enum UrovenSpoluprace {
    SPATNA("Špatná"),
    PRUMERNA("Průměrná"),
    DOBRA("Dobrá");

    private final String popis;

    UrovenSpoluprace(String popis) {
        this.popis = popis;
    }

    /**
     * Vrátí textový popis úrovně spolupráce.
     */
    public String getPopis() {
        return popis;
    }

    @Override
    public String toString() {
        return popis;
    }
}
