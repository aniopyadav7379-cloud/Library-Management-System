import java.io.*;

public class Book extends Identifiable {
    private String title;
    private String author;
    private String genre;
    private int quantity;
    private int availableQuantity;

    public Book() {
        super();
        this.title = "";
        this.author = "";
        this.genre = "";
        this.quantity = 0;
        this.availableQuantity = 0;
    }

    public Book(String id, String title, String author, String genre, int quantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.quantity = quantity;
        this.availableQuantity = quantity;
    }

    // Getters
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getQuantity() { return quantity; }
    public int getAvailableQuantity() { return availableQuantity; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    @Override
    public void display() {
        System.out.printf("%-10s %-30s %-20s %-15s %-10d %-10d%n",
                id, title, author, genre, quantity, availableQuantity);
    }

    @Override
    public void save(PrintWriter pw) {
        pw.println(id);
        pw.println(title);
        pw.println(author);
        pw.println(genre);
        pw.println(quantity);
        pw.println(availableQuantity);
    }

    @Override
    public void load(BufferedReader br) throws IOException {
        this.id = br.readLine();
        this.title = br.readLine();
        this.author = br.readLine();
        this.genre = br.readLine();
        this.quantity = Integer.parseInt(br.readLine().trim());
        this.availableQuantity = Integer.parseInt(br.readLine().trim());
    }
}
