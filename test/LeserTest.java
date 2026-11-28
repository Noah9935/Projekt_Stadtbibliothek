import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

// testet leser: id + name eingabe ob getter wieder das gleiche zurückgibt
public class LeserTest {

    @Test
    public void testLeserErstellen() {
        Leser leser = new Leser(1, "Marie");

        assertEquals(1, leser.getId());
        assertEquals("Marie", leser.getName());
    }
}