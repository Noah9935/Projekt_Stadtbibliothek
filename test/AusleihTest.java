import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

// testet ausleihe: leser, buch, zeitpunkt ob getter wieder das gleiche zurückgibt
public class AusleihTest {

    @Test
    public void testAusleiheErstellen() {
        Leser leser = new Leser(1, "Marie");
        Buch buch = new Buch(10, "Der Hobbit", "J.R.R. Tolkien", 336);
        String zeit = "2026-03-14T10:30:00";

        Ausleihe ausleihe = new Ausleihe(leser, buch, zeit);

        assertEquals(leser, ausleihe.getLeser());
        assertEquals(buch, ausleihe.getBuch());
        assertEquals(zeit, ausleihe.getZeitpunkt());
    }
}