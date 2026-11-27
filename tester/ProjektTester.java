package tester;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

/**
 * ProjektTester fuer das Bibliotheks-Projekt (Nachpruefung WiSe 2026/27, TINF25).
 *
 * Dieser Tester ruft die main-Methode eurer Hauptklasse per Reflection auf,
 * faengt die Ausgabe auf System.out ab und vergleicht sie mit dem erwarteten
 * Ergebnis. Getestet werden die beiden Features mit fest definiertem
 * Ausgabeformat:
 *   - Feature 1: --lesestatistik=<id>
 *   - Feature 2: --empfehlung=<id>
 * Die beiden Suchfunktionen haben kein naeher definiertes Ausgabeformat und
 * werden hier daher nicht geprueft.
 *
 * Hinweis: Dies ist KEIN Unit-Test. Eure eigenen Unit-Tests duerfen den
 * Standard-Out-/Standard-Err-Stream nicht abgreifen.
 *
 * Die erwarteten Werte beziehen sich auf die offizielle Datei
 * bibliothek2026.db.
 */
public class ProjektTester {
    // Konfiguration eurer Hauptklasse. Bitte vollqualifizierten Klassennamen plus Paket angeben.
    // Z.b. die Klasse MeinProjekt im Paket dhbw.java, muss lauten: 'dhbw.java.MeinProjekt'
    private static final String MAIN_CLASS = "Main";

    public static void main(String[] args) {
        boolean passed = true;

        // Feature 1: Lesestatistik eines Lesers (absteigend nach gelesenen Seiten
        // = Anzahl Ausleihen x Seitenzahl, bei Gleichstand alphabetisch nach Titel)
        passed &= passedTest("--lesestatistik=1",
                "Krabat (1056), Die unendliche Geschichte (428), Der Vorleser (416), Faust (414), 1984 (328), Der Prozess (272), Farm der Tiere (144), Die Verwandlung (74)");
        passed &= passedTest("--lesestatistik=4",
                "Krabat (352), Der Hobbit (336), Das Parfum (320), Momo (304), Die Welle (186), Die Verwandlung (74)");
        passed &= passedTest("--lesestatistik=7",
                "Der Schwarm (987), Effi Briest (712), Harry Potter und der Stein der Weisen (670), Das Parfum (640), Momo (608), Tintenherz (573), Der Prozess (272), Der kleine Prinz (192)");
        passed &= passedTest("--lesestatistik=11",
                "Der Schwarm (987), Die unendliche Geschichte (856), Die Entdeckung der Langsamkeit (720), 1984 (328), Faust (207), Farm der Tiere (144), Die Verwandlung (74)");
        passed &= passedTest("--lesestatistik=15",
                "Der Herr der Ringe (2432), Der Steppenwolf (864), Er ist wieder da (800), 1984 (656), Tintenherz (573), Ruhm (406), Momo (304), Homo faber (208), Faust (207)");

        // Feature 2: Buchempfehlung (Top 8, absteigend nach Anzahl verschiedener
        // Lesepartner, bei Gleichstand alphabetisch nach Titel)
        passed &= passedTest("--empfehlung=1",
                "Der kleine Prinz (7), Die Entdeckung der Langsamkeit (6), Harry Potter und der Stein der Weisen (6), Momo (6), Der Hobbit (5), Die Physiker (5), Homo faber (5), Der Herr der Ringe (4)");
        passed &= passedTest("--empfehlung=4",
                "Faust (7), Der kleine Prinz (6), Farm der Tiere (6), Harry Potter und der Stein der Weisen (6), 1984 (5), Der Prozess (5), Die Entdeckung der Langsamkeit (5), Der Herr der Ringe (4)");
        passed &= passedTest("--empfehlung=7",
                "Faust (7), Die Entdeckung der Langsamkeit (6), Farm der Tiere (6), 1984 (5), Die Verwandlung (5), Homo faber (5), Der Herr der Ringe (4), Der Hobbit (4)");
        passed &= passedTest("--empfehlung=11",
                "Der kleine Prinz (7), Momo (6), Harry Potter und der Stein der Weisen (5), Homo faber (5), Der Herr der Ringe (4), Der Hobbit (4), Der Prozess (4), Die Physiker (4)");
        passed &= passedTest("--empfehlung=15",
                "Der kleine Prinz (7), Farm der Tiere (7), Die Entdeckung der Langsamkeit (6), Harry Potter und der Stein der Weisen (6), Der Hobbit (5), Der Prozess (5), Die Physiker (5), Die Verwandlung (5)");

        if (passed) {
            System.out.println("Alle Tests bestanden ᕕ( ᐛ )ᕗ");
        } else {
            System.out.println("Leider nicht alle Tests bestanden.");
        }
    }

    /**
     * Ruft die main-Methode der konfigurierten Hauptklasse mit dem gegebenen
     * Argument auf und vergleicht die erste nicht-leere Ausgabezeile mit dem
     * erwarteten Ergebnis.
     *
     * @param arg      Programmargument, z.B. "--lesestatistik=1"
     * @param expected Die erwartete (erste) Ausgabezeile
     * @return true, wenn die Ausgabe dem erwarteten Ergebnis entspricht
     */
    private static boolean passedTest(String arg, String expected) {
        // Der System.out Stream muss umgebogen werden, damit dieser spaeter ueberprueft werden kann.
        PrintStream normalerOutput = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        String[] args = {arg};
        try {
            // MainClass mittels Reflection bekommen und main Methode aufrufen
            Class<?> mainClass = Class.forName(MAIN_CLASS);
            Method mainMethod = mainClass.getDeclaredMethod("main", String[].class);
            mainMethod.invoke(null, (Object) args);
        } catch (Exception e) {
            System.setOut(normalerOutput);
            e.printStackTrace();
            System.err.println("Main Klasse konnte nicht geladen werden, bitte Konfiguration pruefen.");
            System.exit(1);
        } finally {
            // System.out wieder zuruecksetzen
            System.setOut(normalerOutput);
        }

        // Ergebnisse ueberpruefen: erste nicht-leere Zeile gegen das erwartete Ergebnis.
        String output = baos.toString();
        String[] lines = output.split("\\R");
        String actual = "";
        for (String l : lines) {
            if (!l.trim().isEmpty()) {
                actual = l.trim();
                break;
            }
        }

        boolean passed = expected.equals(actual);
        if (!passed) {
            System.out.println("Test fehlgeschlagen fuer Argument: " + arg);
            System.out.println("  Erwartet : " + expected);
            System.out.println("  Berechnet: " + actual);
            System.out.println("  Hinweis  : " + diffHint(expected, actual));
        }
        return passed;
    }

    /**
     * Liefert einen kurzen Hinweis, wo sich erwartete und berechnete Ausgabe
     * zum ersten Mal unterscheiden. Hilft beim Korrigieren, ein reines
     * Format-Problem von einem Logik-Fehler zu unterscheiden.
     */
    private static String diffHint(String expected, String actual) {
        int n = Math.min(expected.length(), actual.length());
        int i = 0;
        while (i < n && expected.charAt(i) == actual.charAt(i)) i++;
        if (i == expected.length() && i == actual.length()) {
            return "(kein Unterschied gefunden)";
        }
        String e = i < expected.length() ? "'" + expected.charAt(i) + "'" : "<Ende>";
        String a = i < actual.length() ? "'" + actual.charAt(i) + "'" : "<Ende>";
        String hint = "Erste Abweichung an Position " + i + ": erwartet " + e + ", erhalten " + a;
        if (expected.length() != actual.length()) {
            hint += "  (Laenge: erwartet " + expected.length() + ", erhalten " + actual.length() + ")";
        }
        return hint;
    }
}
