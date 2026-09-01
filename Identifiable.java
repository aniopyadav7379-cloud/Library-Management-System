import java.io.*;

public abstract class Identifiable {
    protected String id;

    public Identifiable() {
        this.id = "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public abstract void display();
    public abstract void save(PrintWriter pw);
    public abstract void load(BufferedReader br) throws IOException;
}
