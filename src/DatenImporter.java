import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

// liest die bibliothek2026.db ein und macht daraus die objekte
// zeile fuer zeile, "==" = neuer abschnitt, zeile danach (spaltennamen) skippen
// rest an ; aufteilen + trimmen -> leser / buch / ausleihe erstellen
// doppelte id -> erstes bleibt, ausleihe nur wenn leser + buch existieren
// kaputte zeilen werden uebersprungen + meldung auf System.err
public class DatenImporter {

    public Bibliothek ladeDaten(String dateipfad) throws IOException {
        Map<Integer, Leser> leserMap = new HashMap<>();
        Map<Integer, Buch> buecherMap = new HashMap<>();
        List<Ausleihe> ausleihen = new ArrayList<>();

        String abschnitt = "";
        boolean kopfzeileUeberspringen = false;

        List<String> zeilen = Files.readAllLines(Path.of(dateipfad), StandardCharsets.UTF_8);

        for (String zeile : zeilen) {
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

            String[] teile = zeile.split(";", -1);

            try {
                if (abschnitt.equals("== Leser ==")) {
                    if (teile.length != 2 || teile[1].trim().isEmpty()) {
                        System.err.println("Defekter Leser ignoriert: " + zeile);
                        continue;
                    }
                    int id = Integer.parseInt(teile[0].trim());
                    String name = teile[1].trim();
                    if (!leserMap.containsKey(id)) {
                        leserMap.put(id, new Leser(id, name));
                    }

                } else if (abschnitt.equals("== Buecher ==")) {
                    if (teile.length != 4 || teile[1].trim().isEmpty() || teile[2].trim().isEmpty()) {
                        System.err.println("Defektes Buch ignoriert: " + zeile);
                        continue;
                    }
                    int id = Integer.parseInt(teile[0].trim());
                    String titel = teile[1].trim();
                    String autor = teile[2].trim();
                    int seiten = Integer.parseInt(teile[3].trim());
                    if (!buecherMap.containsKey(id)) {
                        buecherMap.put(id, new Buch(id, titel, autor, seiten));
                    }

                } else if (abschnitt.equals("== Ausleihen ==")) {
                    if (teile.length != 3) {
                        System.err.println("Defekte Ausleihe ignoriert: " + zeile);
                        continue;
                    }
                    int leserId = Integer.parseInt(teile[0].trim());
                    int buchId = Integer.parseInt(teile[1].trim());
                    LocalDateTime zeitpunkt = LocalDateTime.parse(teile[2].trim());

                    Leser leser = leserMap.get(leserId);
                    Buch buch = buecherMap.get(buchId);

                    if (leser != null && buch != null) {
                        ausleihen.add(new Ausleihe(leser, buch, zeitpunkt));
                    } else {
                        System.err.println("Ausleihe mit unbekannter ID ignoriert: " + zeile);
                    }
                }
            } catch (Exception e) {
                System.err.println("Defekte Zeile ignoriert: " + zeile);
            }
        }

        return new Bibliothek(leserMap, buecherMap, ausleihen);
    }
}