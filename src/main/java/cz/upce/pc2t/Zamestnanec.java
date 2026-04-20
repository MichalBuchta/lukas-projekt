package cz.upce.pc2t;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstraktní základní třída reprezentující zaměstnance.
 * Obsahuje společné vlastnosti a metody pro všechny typy zaměstnanců.
 */
public abstract class Zamestnanec {

    /** Počítadlo pro automatické přidělování ID. */
    private static int dalsiId = 1;

    private final int id;
    private String jmeno;
    private String prijmeni;
    private int rokNarozeni;

    /** Seznam spolupracovníků tohoto zaměstnance. */
    private final List<Spoluprace> spoluprace;

    /**
     * Konstruktor zaměstnance s automatickým přidělením ID.
     *
     * @param jmeno       křestní jméno
     * @param prijmeni    příjmení
     * @param rokNarozeni rok narození
     */
    protected Zamestnanec(String jmeno, String prijmeni, int rokNarozeni) {
        this.id = dalsiId++;
        this.jmeno = kapitalizuj(jmeno);
        this.prijmeni = kapitalizuj(prijmeni);
        this.rokNarozeni = rokNarozeni;
        this.spoluprace = new ArrayList<>();
    }

    /**
     * Konstruktor zaměstnance s předem určeným ID (pro načítání z databáze).
     *
     * @param id          ID zaměstnance
     * @param jmeno       křestní jméno
     * @param prijmeni    příjmení
     * @param rokNarozeni rok narození
     */
    protected Zamestnanec(int id, String jmeno, String prijmeni, int rokNarozeni) {
        this.id = id;
        this.jmeno = kapitalizuj(jmeno);
        this.prijmeni = kapitalizuj(prijmeni);
        this.rokNarozeni = rokNarozeni;
        this.spoluprace = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getJmeno() {
        return jmeno;
    }

    public void setJmeno(String jmeno) {
        this.jmeno = kapitalizuj(jmeno);
    }

    public String getPrijmeni() {
        return prijmeni;
    }

    public void setPrijmeni(String prijmeni) {
        this.prijmeni = kapitalizuj(prijmeni);
    }

    public int getRokNarozeni() {
        return rokNarozeni;
    }

    public void setRokNarozeni(int rokNarozeni) {
        this.rokNarozeni = rokNarozeni;
    }

    public List<Spoluprace> getSpoluprace() {
        return spoluprace;
    }

    /**
     * Přidá spolupráci s jiným zaměstnancem.
     *
     * @param spoluprace vazba spolupráce
     */
    public void pridatSpolupraci(Spoluprace spoluprace) {
        this.spoluprace.add(spoluprace);
    }

    /**
     * Odstraní spolupráci s konkrétním zaměstnancem.
     *
     * @param idSpolupracovnika ID zaměstnance
     * @return true pokud byla odstraněna
     */
    public boolean odstranirSpolupraci(int idSpolupracovnika) {
        return this.spoluprace.removeIf(s -> s.getSpolupracovnik().getId() == idSpolupracovnika);
    }

    /**
     * Vrátí název skupiny (typu) zaměstnance.
     *
     * @return název skupiny
     */
    public abstract String getSkupina();

    /**
     * Vrátí popis specifických dovedností zaměstnance.
     *
     * @return popis dovedností
     */
    public abstract String popisDovednosti();

    /**
     * Resetuje počítadlo ID (užitečné pro testování).
     */
    public static void resetIdPocitadlo() {
        dalsiId = 1;
    }

    /**
     * Nastaví počítadlo ID na konkrétní hodnotu.
     *
     * @param novaHodnota nová hodnota pro počítadlo
     */
    public static void nastavitDalsiId(int novaHodnota) {
        dalsiId = novaHodnota;
    }

    /**
     * Kapitalizuje řetězec (první písmeno velké, zbytek malé).
     *
     * @param text text k kapitalizaci
     * @return kapitalizovaný text
     */
    private static String kapitalizuj(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    @Override
    public String toString() {
        return String.format("[%d] %s %s (nar. %d) - %s", id, jmeno, prijmeni, rokNarozeni, getSkupina());
    }
}
