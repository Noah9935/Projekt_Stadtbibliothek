import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import org.junit.jupiter.api.Test;

// testet import mit temporären datei
// kaputte zeilen (zu wenig felder, keine zahl, unbekannter leser) werden uebersprungen

public class DatenImporterTest {

    @Test
    public void testLadeDatenMitDublettenUndFehlern() throws IOException {
        File tempDatei = File.createTempFile("test_import", ".db");
        tempDatei.deleteOnExit();

        FileWriter writer = new FileWriter(tempDatei);
        writer.write("== Leser ==\n");
        writer.write("id; name\n");
        writer.write("1;  Marie  \n");
        writer.write("1; DoppelteMarie\n");
        writer.write("2; Mara\n");
        writer.write("defekteZeile\n");
        writer.write("== Buecher ==\n");
        writer.write("id; titel; autor; seitenzahl\n");
        writer.write("10;  Der Hobbit ; J.R.R. Tolkien ; 336\n");
        writer.write("10; DoppeltesBuch; Autor; 100\n");
        writer.write("11; Dune; Frank Herbert; keineZahl\n");
        writer.write("== Ausleihen ==\n");
        writer.write("leserId; buchId; zeitpunkt\n");
        writer.write("1; 10; 2026-03-14T10:30:00\n");
        writer.write("1; 10; 2026-03-20T12:00:00\n");
        writer.write("99; 10; 2026-03-21T12:00:00\n");
        writer.close();

        DatenImporter importer = new DatenImporter();
        Bibliothek bib = importer.ladeDaten(tempDatei.getAbsolutePath());

        assertEquals(2, bib.getLeserMap().size());
        assertEquals("Marie", bib.getLeserMap().get(1).getName());

        assertEquals(1, bib.getBuecherMap().size());
        assertEquals("Der Hobbit", bib.getBuecherMap().get(10).getTitel());

        assertEquals(2, bib.getAusleihen().size());
    }
}
