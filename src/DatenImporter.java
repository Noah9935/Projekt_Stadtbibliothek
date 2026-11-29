import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;


/*
liest eine Datei ein, die die Daten der Bibliothek enthält, und erstellt eine Bibliothek-Instanz daraus.
Format der Datei:
== Leser ==
    id; name
== Buecher ==
    id; titel; autor; seitenzahl
== Ausleihen ==
    leserId; buchId; zeitpunkt
*/


public class DatenImporter {
    private List<String> ignorierteZeilen = new ArrayList<>();

    public List<String> getIgnorierteZeilen() {
        return ignorierteZeilen;
    }

    public Bibliothek ladeDaten(String dateipfad) throws IOException {
        ignorierteZeilen = new ArrayList<>();
        Map<Integer, Leser> leserMap = new HashMap<>();
        Map<Integer, Buch> buecherMap = new HashMap<>();
        List<Ausleihe> ausleihen = new ArrayList<>();

        String abschnitt = "";
        boolean kopfzeileUeberspringen = false;

        try (BufferedReader br = new BufferedReader(new FileReader(dateipfad))) {
            String zeile;

            while ((zeile = br.readLine()) != null) {
                zeile = zeile.trim();
                if (zeile.isEmpty()) {
                    continue;
                }
                if (zeile.startsWith("==")) {
                    abschnitt = zeile;
                    kopfzeileUeberspringen = true;
                    continue;
                }
                if (kopfzeileUeberspringen) {
                    kopfzeileUeberspringen = false;
                    continue;
                }

                String[] teile = zeile.split(";");

                try {
                    if (abschnitt.equals("== Leser ==")) {
                        if (teile.length != 2 || teile[1].trim().isEmpty()) {
                            ignorierteZeilen.add("Defekter Leser: " + zeile);
                            continue;
                        }
                        int id = Integer.parseInt(teile[0].trim());
                        String name = teile[1].trim();
                        if (!leserMap.containsKey(id)) {
                            leserMap.put(id, new Leser(id, name));
                        } else {
                            ignorierteZeilen.add("Doppelte Leser-ID: " + zeile);
                        }

                    } else if (abschnitt.equals("== Buecher ==")) {
                        if (teile.length != 4 || teile[1].trim().isEmpty() || teile[2].trim().isEmpty()) {
                            ignorierteZeilen.add("Defektes Buch: " + zeile);
                            continue;
                        }
                        int id = Integer.parseInt(teile[0].trim());
                        String titel = teile[1].trim();
                        String autor = teile[2].trim();
                        int seiten = Integer.parseInt(teile[3].trim());
                        if (!buecherMap.containsKey(id)) {
                            buecherMap.put(id, new Buch(id, titel, autor, seiten));
                        } else {
                            ignorierteZeilen.add("Doppelte Buch-ID: " + zeile);
                        }

                    } else if (abschnitt.equals("== Ausleihen ==")) {
                        if (teile.length != 3 || teile[2].trim().isEmpty()) {
                            ignorierteZeilen.add("Defekte Ausleihe: " + zeile);
                            continue;
                        }
                        int leserId = Integer.parseInt(teile[0].trim());
                        int buchId = Integer.parseInt(teile[1].trim());
                        String zeitpunkt = teile[2].trim();

                        Leser leser = leserMap.get(leserId);
                        Buch buch = buecherMap.get(buchId);

                        if (leser != null && buch != null) {
                            ausleihen.add(new Ausleihe(leser, buch, zeitpunkt));
                        } else {
                            ignorierteZeilen.add("Ausleihe mit unbekanntem Leser/Buch: " + zeile);
                        }
                    }
                } catch (NumberFormatException e) {
                    ignorierteZeilen.add("Keine gueltige Zahl: " + zeile);
                }
            }
        }

        return new Bibliothek(leserMap, buecherMap, ausleihen);
    }
}
