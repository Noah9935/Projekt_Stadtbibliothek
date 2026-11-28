
// welcher leser hat welches buch wann ausgeliehen
public class Ausleihe {
    private Leser leser;
    private Buch buch;
    private String zeitpunkt;

    public Ausleihe(Leser leser, Buch buch, String zeitpunkt) {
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
    public String getZeitpunkt() {
        return zeitpunkt;
    }
}
