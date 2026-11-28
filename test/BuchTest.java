import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

// testet buch: id, titel, autor, seitenzahl eingabe ob getter wieder das gleiche zurückgibt
public class BuchTest {

    @Test
    public void testBuchErstellen() {
        Buch buch = new Buch(10, "Der Hobbit", "J.R.R. Tolkien", 336);

        assertEquals(10, buch.getId());
        assertEquals("Der Hobbit", buch.getTitel());
        assertEquals("J.R.R. Tolkien", buch.getAutor());
        assertEquals(336, buch.getSeitenzahl());
    }
}