import java.time.LocalDateTime;

// welcher leser hat welches buch wann ausgeliehen
public class Ausleihe {
    private Leser leser;
    private Buch buch;
    private LocalDateTime zeitpunkt;

    public Ausleihe(Leser leser, Buch buch, LocalDateTime zeitpunkt) {
        this.leser = leser;
        this.buch = buch;
        this.zeitpunkt = zeitpunkt;
    }

    public Leser getLeser() {
        return leser;
    }
    public Buch getBuch() {
        return buch;
    }
    public LocalDateTime getZeitpunkt() {
        return zeitpunkt; 
    }
}