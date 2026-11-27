
// buch mit id, titel, autor, seitenzahl
public class Buch {
    private int id;
    private String titel;
    private String Autor;
    private int seitenzahl;

    public Buch(int id, String titel, String Autor, int seitenzahl) {
        this.id = id;
        this.titel = titel;
        this.Autor = Autor;
        this.seitenzahl = seitenzahl;
    }

    public String getTitel() {
        return titel;
    }

    public int getSeitenzahl() {
        return seitenzahl;
    }

    public String getAutor() {
        return Autor;
    }

    public int getId() {
        return id;
    }
}