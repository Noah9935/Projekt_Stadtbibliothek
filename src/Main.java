import java.io.IOException;
import java.util.List;
import java.util.Scanner;

// startpunkt vom programm, über kommandozeile

public class Main {
    public static void main(String[] args) {
        DatenImporter importer = new DatenImporter();

        if (args.length > 0) {
            Bibliothek bib = ladeBibliothek(importer);
            if (bib == null) {
                return;
            }
            for (String z : importer.getIgnorierteZeilen()) {
                System.err.println("Ignoriert: " + z);
            }
            for (String arg : args) {
                fuehreBefehlAus(arg, bib);
            }
            return;
        }

        System.out.println("========== Init ==========");
        System.out.println("Lade Daten aus bibliothek2026.db ...");
        Bibliothek bib = ladeBibliothek(importer);
        if (bib == null) {
            return;
        }
        System.out.println("Fertig: " + bib.getLeserMap().size() + " Leser, " + bib.getBuecherMap().size()
                + " Buecher, " + bib.getAusleihen().size() + " Ausleihen geladen.");
        System.out.println();

        List<String> ignoriert = importer.getIgnorierteZeilen();
        System.out.println("Ignorierte Zeilen (" + ignoriert.size() + "):");
        for (String z : ignoriert) {
            System.out.println("  - " + z);
        }
        System.out.println();

        starteInteraktivenModus(bib);
    }

    private static Bibliothek ladeBibliothek(DatenImporter importer) {
        try {
            return importer.ladeDaten("bibliothek2026.db");
        } catch (IOException e) {
            System.err.println("Datei bibliothek2026.db nicht gefunden. Programm im Projektordner starten.");
            return null;
        }
    }

    private static void fuehreBefehlAus(String eingabe, Bibliothek bib) {
        String[] teile = eingabe.split("=", 2);

        if (teile.length < 2) {
            System.err.println("Bitte das Format --befehl=wert verwenden");
            return;
        }

        String befehl = teile[0].trim();
        String wert = teile[1].trim().replace("\"", "");

        try {
            switch (befehl) {
                case "--buchsuche":
                    List<Buch> buecher = bib.sucheBuecher(wert);
                    if (buecher.isEmpty()) {
                        System.out.println("Kein Buch gefunden: " + wert);
                    }
                    for (Buch b : buecher) {
                        System.out.println(b.getId() + " | " + b.getTitel() + " | " + b.getAutor() + " | " + b.getSeitenzahl() + " Seiten");
                    }
                    break;
                case "--lesersuche":
                    List<Leser> leserListe = bib.sucheLeser(wert);
                    if (leserListe.isEmpty()) {
                        System.out.println("Kein Leser gefunden: " + wert);
                    }
                    for (Leser l : leserListe) {
                        System.out.println(l.getId() + " | " + l.getName());
                    }
                    break;
                case "--lesestatistik":
                    String statistik = bib.lesestatistik(Integer.parseInt(wert));
                    if (statistik.isEmpty()) {
                        System.err.println("Keine Ausleihen fuer Leser " + wert);
                    } else {
                        System.out.println(statistik);
                    }
                    break;
                case "--empfehlung":
                    String empfehlung = bib.empfehlung(Integer.parseInt(wert));
                    if (empfehlung.isEmpty()) {
                        System.err.println("Keine Empfehlung fuer Leser " + wert);
                    } else {
                        System.out.println(empfehlung);
                    }
                    break;
                default:
                    System.err.println("Unbekannter Befehl: " + befehl);
                    break;
            }
        } catch (NumberFormatException e) {
            System.err.println("Ungueltige Leser-ID (nur Zahlen erlaubt): " + wert);
        }
    }

    private static void starteInteraktivenModus(Bibliothek bib) {
        Scanner scanner = new Scanner(System.in);

        zeigeBefehle();

        while (true) {
            System.out.println("========== Eingabe ==========");
            System.out.print("Was moechtest du machen? > ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String eingabe = scanner.nextLine().trim();

            if (eingabe.isEmpty()) {
                continue;
            }

            if (eingabe.contains("=")) {
                System.out.println();
                System.out.println("========== Ergebnis ==========");
                fuehreBefehlAus(eingabe, bib);
                System.out.println();
                continue;
            }

            switch (eingabe.toLowerCase()) {
                case "1":
                case "--buchsuche":
                    frageUndFuehreAus(scanner, bib, "Buchsuche", "Suchbegriff (Titel/Autor): ", "--buchsuche=");
                    break;
                case "2":
                case "--lesersuche":
                    frageUndFuehreAus(scanner, bib, "Lesersuche", "Suchbegriff (Name): ", "--lesersuche=");
                    break;
                case "3":
                case "--lesestatistik":
                    frageUndFuehreAus(scanner, bib, "Lesestatistik", "Leser-ID: ", "--lesestatistik=");
                    break;
                case "4":
                case "--empfehlung":
                    frageUndFuehreAus(scanner, bib, "Empfehlung", "Leser-ID: ", "--empfehlung=");
                    break;
                case "help":
                    System.out.println();
                    zeigeBefehle();
                    break;
                case "exit":
                    System.out.println();
                    System.out.println("========== Ende ==========");
                    System.out.println("Programm beendet.");
                    return;
                default:
                    System.out.println("Unbekannter Befehl: " + eingabe + " ('help' zeigt alle Befehle)");
                    System.out.println();
                    break;
            }
        }
    }

    private static void frageUndFuehreAus(Scanner scanner, Bibliothek bib, String name, String frage, String befehl) {
        System.out.print(frage);

        if (!scanner.hasNextLine()) {
            return;
        }
        String wert = scanner.nextLine().trim();

        System.out.println();
        System.out.println("========== Ergebnis: " + name + " ==========");
        if (wert.isEmpty()) {
            System.out.println("Nichts eingegeben, abgebrochen.");
        } else {
            fuehreBefehlAus(befehl + wert, bib);
        }
        System.out.println();
    }

    private static void zeigeBefehle() {
        System.out.println("========== Befehle ==========");
        System.out.println("  1    Buchsuche       --buchsuche=\"Tolkien\"");
        System.out.println("  2    Lesersuche      --lesersuche=\"Marie\"");
        System.out.println("  3    Lesestatistik   --lesestatistik=1");
        System.out.println("  4    Empfehlung      --empfehlung=1");
        System.out.println();
        System.out.println("  help -> Befehle anzeigen");
        System.out.println("  exit -> beenden");
        System.out.println();
    }
}
