package cz.upce.pc2t;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Třída pro práci se soubory zaměstnanců.
 * Umožňuje načítání a ukládání zaměstnanců do textových souborů.
 */
public class FileIO {

    private static final String DELIMITER = "||";

    /**
     * Uloží zaměstnance do souboru (připojí k existujícímu).
     *
     * @param filePath cesta k souboru
     * @param zamestnanec zaměstnanec k uložení
     * @return true pokud se podařilo uložit, false pokud se vyskytla chyba
     */
    public static boolean ulozitZamestnance(String filePath, Zamestnanec zamestnanec) {
        try {
            Path path = Paths.get(filePath).toAbsolutePath();
            Files.createDirectories(path.getParent());
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, true))) {
                String radka = formatujZamestnance(zamestnanec);
                writer.println(radka);
                writer.flush();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Chyba při uložení zaměstnance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Nahraje zaměstnance ze souboru do databáze.
     *
     * @param filePath cesta k souboru
     * @param databaze databáze pro přidání zaměstnanců
     * @return počet načtených zaměstnanců
     */
    public static int nacistZamestnance(String filePath, DatabazZamestnancu databaze) {
        int pocet = 0;
        Path path = Paths.get(filePath).toAbsolutePath();
        File soubor = path.toFile();

        if (!soubor.exists()) {
            System.out.printf("Soubor neexistuje: %s%n", path);
            return 0;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(soubor))) {
            String radka;
            while ((radka = reader.readLine()) != null) {
                if (radka.trim().isEmpty()) {
                    continue;
                }
                Zamestnanec z = parsujZamestnance(radka);
                if (z != null && databaze.pridatZamestnance(z)) {
                    pocet++;
                }
            }
        } catch (IOException e) {
            System.out.println("Chyba při čtení souboru: " + e.getMessage());
        }

        return pocet;
    }

    /**
     * Uloží všechny zaměstnance do souboru (přepíše starý soubor).
     *
     * @param filePath cesta k souboru
     * @param databaze databáze se zaměstnanci
     * @return počet uložených zaměstnanců
     */
    public static int ulozitVsechny(String filePath, DatabazZamestnancu databaze) {
        try {
            Path path = Paths.get(filePath).toAbsolutePath();
            Files.createDirectories(path.getParent());
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, false))) {
                List<Zamestnanec> seznam = databaze.vsichniZamestnanci();
                for (Zamestnanec z : seznam) {
                    String radka = formatujZamestnance(z);
                    writer.println(radka);
                }
                writer.flush();
                System.out.printf("Soubor vytvořen: %s%n", path);
                return seznam.size();
            }
        } catch (IOException e) {
            System.out.println("Chyba při uložení: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Formátuje zaměstnance pro uložení do souboru.
     *
     * @param z zaměstnanec
     * @return formátovaný řetězec
     */
    private static String formatujZamestnance(Zamestnanec z) {
        String typ = (z instanceof DataAnalyst) ? "DA" : "SS";
        return typ + DELIMITER + z.getId() + DELIMITER + z.getJmeno() + DELIMITER + z.getPrijmeni() + DELIMITER + z.getRokNarozeni();
    }

    /**
     * Parsuje řetězec a vytvoří zaměstnance.
     *
     * @param radka textový řetězec
     * @return zaměstnanec nebo null pokud parsování selhalo
     */
    private static Zamestnanec parsujZamestnance(String radka) {
        try {
            String[] casti = radka.split("\\" + DELIMITER);
            if (casti.length != 5) {
                System.out.printf("Varování: Řádek má špatný formát (očekáváno 5 polí, nalezeno %d): %s%n", casti.length, radka);
                return null;
            }

            String typ = casti[0].trim();
            int id = Integer.parseInt(casti[1].trim());
            String jmeno = casti[2].trim();
            String prijmeni = casti[3].trim();
            int rokNarozeni = Integer.parseInt(casti[4].trim());

            if ("DA".equals(typ)) {
                return new DataAnalyst(id, jmeno, prijmeni, rokNarozeni);
            } else if ("SS".equals(typ)) {
                return new SecuritySpecialist(id, jmeno, prijmeni, rokNarozeni);
            } else {
                System.out.printf("Varování: Neznámý typ zaměstnance: %s%n", typ);
            }
        } catch (Exception e) {
            System.out.println("Chyba při parsování řádku: " + e.getMessage());
        }
        return null;
    }
}
