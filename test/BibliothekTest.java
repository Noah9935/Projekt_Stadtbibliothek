import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

// testet die 4 features: buchsuche (titel + autor, gross/klein egal), lesersuche ("ma" -> marie + mara)
// lesestatistik: 3x ausgeliehen = 3x seiten, sortierung seiten absteigend dann titel
// empfehlung: nur lesepartner, eigene buecher raus, zaehlt partner nicht ausleihen, max 8

public class BibliothekTest {

    @Test
    public void testSucheBuecher() {
        Map<Integer, Buch> buecher = new HashMap<>();
        buecher.put(1, new Buch(1, "Der Hobbit", "J.R.R. Tolkien", 336));
        buecher.put(2, new Buch(2, "Dune", "Frank Herbert", 600));

        Bibliothek bib = new Bibliothek(new HashMap<>(), buecher, new ArrayList<>());

        List<Buch> nachAutor = bib.sucheBuecher("tolkien");
        assertEquals(1, nachAutor.size());
        assertEquals("Der Hobbit", nachAutor.get(0).getTitel());

        List<Buch> nachTitel = bib.sucheBuecher("DU");
        assertEquals(1, nachTitel.size());
        assertEquals("Dune", nachTitel.get(0).getTitel());
    }

    @Test
    public void testSucheLeser() {
        Map<Integer, Leser> leser = new HashMap<>();
        leser.put(1, new Leser(1, "Marie"));
        leser.put(2, new Leser(2, "Mara"));
        leser.put(3, new Leser(3, "Paul"));

        Bibliothek bib = new Bibliothek(leser, new HashMap<>(), new ArrayList<>());

        List<Leser> treffer = bib.sucheLeser("ma");
        assertEquals(2, treffer.size());
    }

    @Test
    public void testLesestatistik() {
        Leser marie = new Leser(1, "Marie");
        Buch hobbit = new Buch(1, "Der Hobbit", "Tolkien", 300);
        Buch alpha = new Buch(2, "Alpha", "Autor A", 200);
        Buch beta = new Buch(3, "Beta", "Autor B", 200);

        Map<Integer, Leser> leserMap = new HashMap<>();
        leserMap.put(1, marie);

        Map<Integer, Buch> buecherMap = new HashMap<>();
        buecherMap.put(1, hobbit);
        buecherMap.put(2, alpha);
        buecherMap.put(3, beta);

        String zeit = "2026-03-14T10:30:00";
        List<Ausleihe> ausleihen = new ArrayList<>();
        ausleihen.add(new Ausleihe(marie, hobbit, zeit));
        ausleihen.add(new Ausleihe(marie, hobbit, zeit));
        ausleihen.add(new Ausleihe(marie, hobbit, zeit));
        ausleihen.add(new Ausleihe(marie, beta, zeit));
        ausleihen.add(new Ausleihe(marie, alpha, zeit));

        Bibliothek bib = new Bibliothek(leserMap, buecherMap, ausleihen);
        assertEquals("Der Hobbit (900), Alpha (200), Beta (200)", bib.lesestatistik(1));
    }

    @Test
    public void testEmpfehlung() {
        Leser marie = new Leser(1, "Marie");
        Leser mara = new Leser(2, "Mara");
        Leser paul = new Leser(3, "Paul");
        Leser fremder = new Leser(4, "Fremder");

        Buch gemeinsam = new Buch(1, "Gemeinsam", "A", 100);
        Buch topBuch = new Buch(2, "TopBuch", "B", 100);
        Buch buchA = new Buch(3, "A-Buch", "C", 100);
        Buch buchZ = new Buch(4, "Z-Buch", "D", 100);
        Buch irrelevant = new Buch(5, "Irrelevant", "E", 100);

        String zeit = "2026-03-14T10:30:00";
        List<Ausleihe> ausleihen = new ArrayList<>();

        ausleihen.add(new Ausleihe(marie, gemeinsam, zeit));

        ausleihen.add(new Ausleihe(mara, gemeinsam, zeit));
        ausleihen.add(new Ausleihe(mara, topBuch, zeit));
        ausleihen.add(new Ausleihe(mara, topBuch, zeit));
        ausleihen.add(new Ausleihe(mara, buchZ, zeit));

        ausleihen.add(new Ausleihe(paul, gemeinsam, zeit));
        ausleihen.add(new Ausleihe(paul, topBuch, zeit));
        ausleihen.add(new Ausleihe(paul, buchA, zeit));

        ausleihen.add(new Ausleihe(fremder, irrelevant, zeit));

        Bibliothek bib = new Bibliothek(new HashMap<>(), new HashMap<>(), ausleihen);
        assertEquals("TopBuch (2), A-Buch (1), Z-Buch (1)", bib.empfehlung(1));
    }

    @Test
    public void testEmpfehlungMaximalAcht() {
        Leser marie = new Leser(1, "Marie");
        Leser partner = new Leser(2, "Partner");
        Buch gemeinsam = new Buch(0, "Gemeinsam", "A", 100);
        String zeit = "2026-03-14T10:30:00";

        List<Ausleihe> ausleihen = new ArrayList<>();
        ausleihen.add(new Ausleihe(marie, gemeinsam, zeit));
        ausleihen.add(new Ausleihe(partner, gemeinsam, zeit));

        for (int i = 1; i <= 10; i++) {
            ausleihen.add(new Ausleihe(partner, new Buch(i, "Buch " + i, "Autor", 100), zeit));
        }

        Bibliothek bib = new Bibliothek(new HashMap<>(), new HashMap<>(), ausleihen);
        assertEquals(8, bib.empfehlung(1).split(", ").length);
    }
}