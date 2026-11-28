import java.util.*;

// hier sind alle daten drin: leser, buecher, ausleihen
// suche, lesestatistik und empfehlung

public class Bibliothek {
    private Map<Integer, Leser> leserMap;
    private Map<Integer, Buch> buecherMap;
    private List<Ausleihe> ausleihen;

    public Bibliothek(Map<Integer, Leser> leserMap, Map<Integer, Buch> buecherMap, List<Ausleihe> ausleihen) {
        this.leserMap = leserMap;
        this.buecherMap = buecherMap;
        this.ausleihen = ausleihen;
    }

    public Map<Integer, Leser> getLeserMap() {
        return leserMap;
    }

    public Map<Integer, Buch> getBuecherMap() {
        return buecherMap;
    }

    public List<Ausleihe> getAusleihen() {
        return ausleihen;
    }

    public List<Buch> sucheBuecher(String begriff) {
        String suche = begriff.toLowerCase();
        List<Buch> treffer = new ArrayList<>();

        for (Buch buch : buecherMap.values()) {
            if (buch.getTitel().toLowerCase().contains(suche) || buch.getAutor().toLowerCase().contains(suche)) {
                treffer.add(buch);
            }
        }
        return treffer;
    }

    public List<Leser> sucheLeser(String begriff) {
        String suche = begriff.toLowerCase();
        List<Leser> treffer = new ArrayList<>();

        for (Leser leser : leserMap.values()) {
            if (leser.getName().toLowerCase().contains(suche)) {
                treffer.add(leser);
            }
        }
        return treffer;
    }

    public String lesestatistik(int leserId) {
        Map<Buch, Integer> seitenProBuch = new HashMap<>();

        for (Ausleihe a : ausleihen) {
            if (a.getLeser().getId() == leserId) {
                Buch buch = a.getBuch();
                seitenProBuch.put(buch, seitenProBuch.getOrDefault(buch, 0) + buch.getSeitenzahl());
            }
        }
        return sortiereUndFormatiere(seitenProBuch, seitenProBuch.size());
    }

    public String empfehlung(int leserId) {
        Set<Buch> eigeneBuecher = new HashSet<>();
        for (Ausleihe a : ausleihen) {
            if (a.getLeser().getId() == leserId) {
                eigeneBuecher.add(a.getBuch());
            }
        }

        Set<Leser> partner = new HashSet<>();
        for (Ausleihe a : ausleihen) {
            if (a.getLeser().getId() != leserId && eigeneBuecher.contains(a.getBuch())) {
                partner.add(a.getLeser());
            }
        }

        Map<Buch, Set<Leser>> buchZuPartnern = new HashMap<>();
        for (Ausleihe a : ausleihen) {
            if (partner.contains(a.getLeser()) && !eigeneBuecher.contains(a.getBuch())) {
                if (!buchZuPartnern.containsKey(a.getBuch())) {
                    buchZuPartnern.put(a.getBuch(), new HashSet<>());
                }
                buchZuPartnern.get(a.getBuch()).add(a.getLeser());
            }
        }

        Map<Buch, Integer> anzahlProBuch = new HashMap<>();
        for (Map.Entry<Buch, Set<Leser>> eintrag : buchZuPartnern.entrySet()) {
            anzahlProBuch.put(eintrag.getKey(), eintrag.getValue().size());
        }

        return sortiereUndFormatiere(anzahlProBuch, 8);
    }

    private String sortiereUndFormatiere(Map<Buch, Integer> werte, int maxAnzahl) {
        List<Map.Entry<Buch, Integer>> liste = new ArrayList<>(werte.entrySet());

        for (int i = 0; i < liste.size(); i++) {
            for (int j = i + 1; j < liste.size(); j++) {
                Map.Entry<Buch, Integer> a = liste.get(i);
                Map.Entry<Buch, Integer> b = liste.get(j);

                boolean tauschen = false;

                if (b.getValue() > a.getValue()) {
                    tauschen = true;
                } else if (b.getValue().equals(a.getValue())) {
                    if (b.getKey().getTitel().compareToIgnoreCase(a.getKey().getTitel()) < 0) {
                        tauschen = true;
                    }
                }
                if (tauschen) {
                    liste.set(i, b);
                    liste.set(j, a);
                }
            }
        }

        String ausgabe = "";
        int limit = Math.min(maxAnzahl, liste.size());

        for (int i = 0; i < limit; i++) {
            Map.Entry<Buch, Integer> eintrag = liste.get(i);
            ausgabe = ausgabe + eintrag.getKey().getTitel() + " (" + eintrag.getValue() + ")";
            if (i < limit - 1) {
                ausgabe = ausgabe + ", ";
            }
        }
        return ausgabe;
    }
}
