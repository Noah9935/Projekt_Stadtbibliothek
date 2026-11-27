
// leser von der bibliothek hat nur id + name
public class Leser {
    private String name;
    private int id;

    public Leser(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

}