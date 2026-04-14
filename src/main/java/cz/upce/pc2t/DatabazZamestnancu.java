package cz.upce.pc2t;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabazZamestnancu {

    private final Map<Integer, Zamestnanec> zamestnanci;

    public DatabazZamestnancu() {
        this.zamestnanci = new HashMap<>();
    }

    public boolean pridatZamestnance(Zamestnanec zamestnanec) {
        if (zamestnanci.containsKey(zamestnanec.getId())) {
            return false;
        }
        zamestnanci.put(zamestnanec.getId(), zamestnanec);
        return true;
    }

    public Zamestnanec najitPodleId(int id) {
        return zamestnanci.get(id);
    }

    public List<Zamestnanec> vsichniZamestnanci() {
        return new ArrayList<>(zamestnanci.values());
    }

    public int pocetZamestnancu() {
        return zamestnanci.size();
    }

    public List<Zamestnanec> zamestnanciPodleSkupiny(String skupina) {
        List<Zamestnanec> vysledek = new ArrayList<>();
        for (Zamestnanec z : zamestnanci.values()) {
            if (z.getSkupina().equals(skupina)) {
                vysledek.add(z);
            }
        }
        return vysledek;
    }

    public boolean odstranit(int id) {
        Zamestnanec z = zamestnanci.remove(id);
        if (z == null) {
            return false;
        }

        for (Zamestnanec zamestnanec : zamestnanci.values()) {
            zamestnanec.getSpoluprace().removeIf(s -> s.getSpolupracovnik().getId() == id);
        }

        return true;
    }

    public boolean pridatSpolupraci(int id1, int id2, UrovenSpoluprace uroven) {
        if (id1 == id2) {
            return false;
        }

        Zamestnanec z1 = najitPodleId(id1);
        Zamestnanec z2 = najitPodleId(id2);

        if (z1 == null || z2 == null) {
            return false;
        }

        for (Spoluprace s : z1.getSpoluprace()) {
            if (s.getSpolupracovnik().getId() == id2) {
                return false;
            }
        }

        z1.pridatSpolupraci(new Spoluprace(z2, uroven));
        z2.pridatSpolupraci(new Spoluprace(z1, uroven));
        return true;
    }
}
