import java.io.*;

public class Student extends Identifiable {
    private String name;
    private String contact;

    public Student() {
        super();
        this.name = "";
        this.contact = "";
    }

    public Student(String id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    // Getters
    public String getName() { return name; }
    public String getContact() { return contact; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }

    @Override
    public void display() {
        System.out.printf("%-10s %-30s %-20s%n", id, name, contact);
    }

    @Override
    public void save(PrintWriter pw) {
        pw.println(id);
        pw.println(name);
        pw.println(contact);
    }

    @Override
    public void load(BufferedReader br) throws IOException {
        this.id = br.readLine();
        this.name = br.readLine();
        this.contact = br.readLine();
    }
}
