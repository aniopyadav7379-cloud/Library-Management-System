import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.*;

public class Library {
    private List<Book> books = new ArrayList<>();
    private List<Student> students = new ArrayList<>();
    private List<IssueRecord> issueRecords = new ArrayList<>();

    private static final String BOOK_FILE = "books.txt";
    private static final String STUDENT_FILE = "students.txt";
    private static final String ISSUE_FILE = "issues.txt";

    // ANSI color codes
    private static final String RESET = "\033[0m";
    private static final String RED = "\033[31m";
    private static final String GREEN = "\033[32m";
    private static final String CYAN = "\033[36m";
    private static final String BOLD = "\033[1m";

    private final Scanner scanner;

    public Library(Scanner scanner) {
        this.scanner = scanner;
        loadData();
    }

    // -------------------------------------------------------------------------
    // Utility helpers
    // -------------------------------------------------------------------------

    private void clearScreen() {
        System.out.print("\033[2J\033[H");
        System.out.flush();
    }

    private void drawLine(int length, char ch) {
        System.out.println(String.valueOf(ch).repeat(length));
    }

    private void drawLine(int length) {
        drawLine(length, '=');
    }

    private void centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        System.out.print(" ".repeat(Math.max(0, padding)));
        System.out.print(text);
        System.out.print(" ".repeat(Math.max(0, width - text.length() - padding)));
        System.out.println();
    }

    private String generateId(String prefix, int currentSize) {
        return prefix + (currentSize + 1);
    }

    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    // -------------------------------------------------------------------------
    // Persistence
    // -------------------------------------------------------------------------

    public void saveData() {
        // Save books
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOK_FILE))) {
            for (Book b : books) b.save(pw);
        } catch (IOException e) {
            System.err.println(RED + "Error: Unable to open book file for saving." + RESET);
        }

        // Save students
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENT_FILE))) {
            for (Student s : students) s.save(pw);
        } catch (IOException e) {
            System.err.println(RED + "Error: Unable to open student file for saving." + RESET);
        }

        // Save issue records
        try (PrintWriter pw = new PrintWriter(new FileWriter(ISSUE_FILE))) {
            for (IssueRecord r : issueRecords) r.save(pw);
        } catch (IOException e) {
            System.err.println(RED + "Error: Unable to open issue file for saving." + RESET);
        }
    }

    public void loadData() {
        // Load books
        File booksFile = new File(BOOK_FILE);
        if (booksFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(booksFile))) {
                while (br.ready()) {
                    Book book = new Book();
                    book.load(br);
                    if (book.getId() != null && !book.getId().isEmpty()) {
                        books.add(book);
                    }
                }
            } catch (IOException e) {
                System.err.println(RED + "Warning: Could not load books." + RESET);
            }
        }

        // Load students
        File studentsFile = new File(STUDENT_FILE);
        if (studentsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(studentsFile))) {
                while (br.ready()) {
                    Student student = new Student();
                    student.load(br);
                    if (student.getId() != null && !student.getId().isEmpty()) {
                        students.add(student);
                    }
                }
            } catch (IOException e) {
                System.err.println(RED + "Warning: Could not load students." + RESET);
            }
        }

        // Load issue records
        File issuesFile = new File(ISSUE_FILE);
        if (issuesFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(issuesFile))) {
                while (br.ready()) {
                    IssueRecord record = new IssueRecord();
                    record.load(br);
                    if (record.getId() != null && !record.getId().isEmpty()) {
                        issueRecords.add(record);
                    }
                }
            } catch (IOException e) {
                System.err.println(RED + "Warning: Could not load issue records." + RESET);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Book Management
    // -------------------------------------------------------------------------

    public void addBook() {
        System.out.println(BOLD + "\n  ADD NEW BOOK" + RESET);
        drawLine(80, '-');

        System.out.print("  Enter Title: ");
        String title = readLine();

        System.out.print("  Enter Author: ");
        String author = readLine();

        System.out.print("  Enter Genre: ");
        String genre = readLine();

        int quantity = 1;
        System.out.print("  Enter Quantity: ");
        try {
            quantity = Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            System.out.println("  Invalid quantity entered. Defaulting to 1.");
        }

        String newId = generateId("B", books.size());
        books.add(new Book(newId, title, author, genre, quantity));
        System.out.println(GREEN + "\n  Book added successfully with ID: " + newId + RESET);
        saveData();
    }

    public void displayAllBooks() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(95);
        centerText("ALL BOOKS IN LIBRARY", 95);
        drawLine(95);
        System.out.print(RESET);

        if (books.isEmpty()) {
            System.out.println("  No books to display.");
            drawLine(95);
            return;
        }

        System.out.printf(BOLD + "%-10s %-30s %-20s %-15s %-10s %-10s%n" + RESET,
                "ID", "Title", "Author", "Genre", "Total", "Available");
        drawLine(95, '-');

        for (Book book : books) book.display();
        drawLine(95);
    }

    public void searchBook() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("SEARCH BOOK", 80);
        drawLine(80);
        System.out.print(RESET);

        System.out.print("  Search by:\n  1. ID\n  2. Title\n  Enter choice: ");
        int choice = 1;
        try {
            choice = Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            choice = 1;
        }

        System.out.print("  Enter search query: ");
        String query = readLine();

        List<Book> found = new ArrayList<>();
        if (choice == 1) {
            books.stream()
                    .filter(b -> b.getId().equals(query))
                    .findFirst()
                    .ifPresent(found::add);
        } else {
            books.stream()
                    .filter(b -> b.getTitle().toLowerCase().contains(query.toLowerCase()))
                    .forEach(found::add);
        }

        if (found.isEmpty()) {
            System.out.println(RED + "\n  No books found matching your query." + RESET);
        } else {
            System.out.println(BOLD + GREEN + "\n  Found Books:" + RESET);
            drawLine(95, '-');
            System.out.printf(BOLD + "%-10s %-30s %-20s %-15s %-10s %-10s%n" + RESET,
                    "ID", "Title", "Author", "Genre", "Total", "Available");
            drawLine(95, '-');
            found.forEach(Book::display);
            drawLine(95);
        }
    }

    public void updateBook() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("UPDATE BOOK DETAILS", 80);
        drawLine(80);
        System.out.print(RESET);

        System.out.print("  Enter Book ID to update: ");
        String bookId = readLine();

        Optional<Book> bookOpt = books.stream().filter(b -> b.getId().equals(bookId)).findFirst();

        if (bookOpt.isEmpty()) {
            System.out.println(RED + "\n  Book with ID " + bookId + " not found." + RESET);
            return;
        }

        Book book = bookOpt.get();
        System.out.println(GREEN + "\n  Book found. Enter new details (leave blank to keep current value):" + RESET);

        System.out.print("  Current Title: " + book.getTitle() + "\n  New Title: ");
        String newTitle = readLine();
        if (!newTitle.isEmpty()) book.setTitle(newTitle);

        System.out.print("  Current Author: " + book.getAuthor() + "\n  New Author: ");
        String newAuthor = readLine();
        if (!newAuthor.isEmpty()) book.setAuthor(newAuthor);

        System.out.print("  Current Genre: " + book.getGenre() + "\n  New Genre: ");
        String newGenre = readLine();
        if (!newGenre.isEmpty()) book.setGenre(newGenre);

        System.out.print("  Current Quantity: " + book.getQuantity() + "\n  New Quantity (enter 0 to keep current): ");
        String newQtyStr = readLine();
        if (!newQtyStr.isEmpty()) {
            try {
                int newQty = Integer.parseInt(newQtyStr);
                if (newQty > 0) {
                    int diff = newQty - book.getQuantity();
                    book.setQuantity(newQty);
                    book.setAvailableQuantity(book.getAvailableQuantity() + diff);
                } else if (newQty < 0) {
                    System.out.println(RED + "  Quantity cannot be negative. Keeping current quantity." + RESET);
                }
            } catch (NumberFormatException e) {
                System.out.println(RED + "  Invalid input for quantity. Keeping current quantity." + RESET);
            }
        }

        System.out.println(GREEN + "\n  Book details updated successfully." + RESET);
        saveData();
    }

    public void deleteBook() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("DELETE BOOK", 80);
        drawLine(80);
        System.out.print(RESET);

        System.out.print("  Enter Book ID to delete: ");
        String bookId = readLine();

        boolean removed = books.removeIf(b -> b.getId().equals(bookId));
        if (removed) {
            System.out.println(GREEN + "\n  Book with ID " + bookId + " deleted successfully." + RESET);
            saveData();
        } else {
            System.out.println(RED + "\n  Book with ID " + bookId + " not found." + RESET);
        }
    }

    // -------------------------------------------------------------------------
    // Student Management
    // -------------------------------------------------------------------------

    public void registerStudent() {
        System.out.println(BOLD + "\n  REGISTER NEW STUDENT" + RESET);
        drawLine(80, '-');

        System.out.print("  Enter Student Name: ");
        String name = readLine();

        System.out.print("  Enter Contact Info: ");
        String contact = readLine();

        String newId = generateId("S", students.size());
        students.add(new Student(newId, name, contact));
        System.out.println(GREEN + "\n  Student registered successfully with ID: " + newId + RESET);
        saveData();
    }

    public void displayAllStudents() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(70);
        centerText("ALL REGISTERED STUDENTS", 70);
        drawLine(70);
        System.out.print(RESET);

        if (students.isEmpty()) {
            System.out.println("  No students to display.");
            drawLine(70);
            return;
        }

        System.out.printf(BOLD + "%-10s %-30s %-20s%n" + RESET, "ID", "Name", "Contact");
        drawLine(70, '-');

        for (Student s : students) s.display();
        drawLine(70);
    }

    public void searchStudent() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(70);
        centerText("SEARCH STUDENT", 70);
        drawLine(70);
        System.out.print(RESET);

        System.out.print("  Search by:\n  1. ID\n  2. Name\n  Enter choice: ");
        int choice = 1;
        try {
            choice = Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            choice = 1;
        }

        System.out.print("  Enter search query: ");
        String query = readLine();

        List<Student> found = new ArrayList<>();
        if (choice == 1) {
            students.stream().filter(s -> s.getId().equals(query)).findFirst().ifPresent(found::add);
        } else {
            students.stream()
                    .filter(s -> s.getName().toLowerCase().contains(query.toLowerCase()))
                    .forEach(found::add);
        }

        if (found.isEmpty()) {
            System.out.println(RED + "\n  No students found matching your query." + RESET);
        } else {
            System.out.println(BOLD + GREEN + "\n  Found Students:" + RESET);
            drawLine(70, '-');
            System.out.printf(BOLD + "%-10s %-30s %-20s%n" + RESET, "ID", "Name", "Contact");
            drawLine(70, '-');
            found.forEach(Student::display);
            drawLine(70);
        }
    }

    // -------------------------------------------------------------------------
    // Issue / Return Management
    // -------------------------------------------------------------------------

    public void issueBook() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("ISSUE BOOK", 80);
        drawLine(80);
        System.out.print(RESET);

        System.out.print("  Enter Book ID to issue: ");
        String bookId = readLine();

        System.out.print("  Enter Student ID: ");
        String studentId = readLine();

        Optional<Book> bookOpt = books.stream().filter(b -> b.getId().equals(bookId)).findFirst();
        Optional<Student> studentOpt = students.stream().filter(s -> s.getId().equals(studentId)).findFirst();

        if (bookOpt.isEmpty()) {
            System.out.println(RED + "  Book with ID " + bookId + " not found." + RESET);
            return;
        }
        if (studentOpt.isEmpty()) {
            System.out.println(RED + "  Student with ID " + studentId + " not found." + RESET);
            return;
        }

        Book book = bookOpt.get();
        if (book.getAvailableQuantity() <= 0) {
            System.out.println(RED + "  No copies of this book are currently available." + RESET);
            return;
        }

        // Check if student already has this book issued
        boolean alreadyIssued = issueRecords.stream()
                .anyMatch(r -> r.getBookId().equals(bookId)
                        && r.getStudentId().equals(studentId)
                        && !r.isReturned());
        if (alreadyIssued) {
            System.out.println(RED + "  Student already has this book issued." + RESET);
            return;
        }

        String newId = generateId("I", issueRecords.size());
        IssueRecord record = new IssueRecord(newId, bookId, studentId, LocalDateTime.now());
        issueRecords.add(record);
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);

        System.out.println(GREEN + "\n  Book issued successfully!"
                + "\n  Issue Record ID: " + newId
                + "\n  Book: " + book.getTitle()
                + "\n  Student: " + studentOpt.get().getName()
                + "\n  Issue Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                + RESET);
        saveData();
    }

    public void returnBook() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("RETURN BOOK", 80);
        drawLine(80);
        System.out.print(RESET);

        System.out.print("  Enter Issue Record ID: ");
        String issueId = readLine();

        Optional<IssueRecord> recordOpt = issueRecords.stream()
                .filter(r -> r.getId().equals(issueId) && !r.isReturned())
                .findFirst();

        if (recordOpt.isEmpty()) {
            System.out.println(RED + "  Active issue record with ID " + issueId + " not found." + RESET);
            return;
        }

        IssueRecord record = recordOpt.get();
        LocalDateTime returnDate = LocalDateTime.now();
        record.setReturnDate(returnDate);
        record.setReturned(true);

        // Calculate fine (14-day loan period)
        long daysIssued = ChronoUnit.DAYS.between(record.getIssueDate(), returnDate);
        int daysLate = (int) Math.max(0, daysIssued - 14);
        long fine = record.calculateFine(daysLate);

        // Update available quantity
        books.stream()
                .filter(b -> b.getId().equals(record.getBookId()))
                .findFirst()
                .ifPresent(b -> b.setAvailableQuantity(b.getAvailableQuantity() + 1));

        System.out.println(GREEN + "\n  Book returned successfully!"
                + "\n  Return Date: " + returnDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                + "\n  Days on loan: " + daysIssued + RESET);

        if (fine > 0) {
            System.out.println(RED + "  Fine for " + daysLate + " late day(s): " + fine + " units" + RESET);
        } else {
            System.out.println(GREEN + "  No fine applicable." + RESET);
        }

        saveData();
    }

    public void displayAllIssueRecords() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("ALL ISSUE RECORDS", 80);
        drawLine(80);
        System.out.print(RESET);

        if (issueRecords.isEmpty()) {
            System.out.println("  No issue records to display.");
            drawLine(80);
            return;
        }

        System.out.printf(BOLD + "%-10s %-10s %-10s %-20s %-20s %-10s%n" + RESET,
                "Issue ID", "Book ID", "Stud ID", "Issue Date", "Return Date", "Returned");
        drawLine(80, '-');

        for (IssueRecord r : issueRecords) r.display();
        drawLine(80);
    }

    public void displayActiveIssues() {
        clearScreen();
        System.out.print(BOLD + CYAN);
        drawLine(80);
        centerText("ACTIVE ISSUES", 80);
        drawLine(80);
        System.out.print(RESET);

        List<IssueRecord> active = issueRecords.stream()
                .filter(r -> !r.isReturned())
                .collect(Collectors.toList());

        if (active.isEmpty()) {
            System.out.println("  No active issues.");
            drawLine(80);
            return;
        }

        System.out.printf(BOLD + "%-10s %-10s %-10s %-20s %-10s%n" + RESET,
                "Issue ID", "Book ID", "Stud ID", "Issue Date", "Days Out");
        drawLine(80, '-');

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (IssueRecord r : active) {
            long daysOut = ChronoUnit.DAYS.between(r.getIssueDate(), LocalDateTime.now());
            System.out.printf("%-10s %-10s %-10s %-20s %-10d%n",
                    r.getId(), r.getBookId(), r.getStudentId(),
                    r.getIssueDate().format(fmt), daysOut);
        }
        drawLine(80);
    }
}
