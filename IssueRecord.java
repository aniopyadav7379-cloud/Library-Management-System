import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class IssueRecord extends Identifiable {
    private String bookId;
    private String studentId;
    private LocalDateTime issueDate;
    private LocalDateTime returnDate;
    private boolean returned;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public IssueRecord() {
        super();
        this.bookId = "";
        this.studentId = "";
        this.issueDate = LocalDateTime.now();
        this.returnDate = null;
        this.returned = false;
    }

    public IssueRecord(String id, String bookId, String studentId, LocalDateTime issueDate) {
        this.id = id;
        this.bookId = bookId;
        this.studentId = studentId;
        this.issueDate = issueDate;
        this.returnDate = null;
        this.returned = false;
    }

    // Getters
    public String getBookId() { return bookId; }
    public String getStudentId() { return studentId; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public boolean isReturned() { return returned; }

    // Setters
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    public void setReturned(boolean returned) { this.returned = returned; }

    public long calculateFine(int daysLate) {
        return (long) daysLate * 10; // 10 units per day
    }

    @Override
    public void display() {
        System.out.printf("%-10s %-10s %-10s %-20s",
                id, bookId, studentId,
                issueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        if (returned && returnDate != null) {
            System.out.printf("%-20s %-10s%n",
                    returnDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), "Yes");
        } else {
            System.out.printf("%-20s %-10s%n", "N/A", "No");
        }
    }

    @Override
    public void save(PrintWriter pw) {
        pw.println(id);
        pw.println(bookId);
        pw.println(studentId);
        pw.println(issueDate.format(FORMATTER));
        pw.println(returnDate != null ? returnDate.format(FORMATTER) : "null");
        pw.println(returned);
    }

    @Override
    public void load(BufferedReader br) throws IOException {
        this.id = br.readLine();
        this.bookId = br.readLine();
        this.studentId = br.readLine();
        this.issueDate = LocalDateTime.parse(br.readLine().trim(), FORMATTER);
        String returnStr = br.readLine().trim();
        this.returnDate = returnStr.equals("null") ? null : LocalDateTime.parse(returnStr, FORMATTER);
        this.returned = Boolean.parseBoolean(br.readLine().trim());
    }
}
