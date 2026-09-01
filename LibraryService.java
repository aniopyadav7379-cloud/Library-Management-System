import java.io.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pure data / business logic layer for the Library Management System.
 * Contains no console I/O so it can be shared by both the console app
 * (Main/Library) and the WebServer (REST API).
 * Uses the same books.txt / students.txt / issues.txt files as the
 * console app, so data stays in sync no matter which front end is used.
 */
public class LibraryService {

    public static class LibraryException extends RuntimeException {
        public LibraryException(String message) { super(message); }
    }

    private final List<Book> books = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
    private final List<IssueRecord> issueRecords = new ArrayList<>();

    private static final String BOOK_FILE = "books.txt";
    private static final String STUDENT_FILE = "students.txt";
    private static final String ISSUE_FILE = "issues.txt";

    public LibraryService() {
        loadData();
    }

    private String generateId(String prefix, int currentSize) {
        return prefix + (currentSize + 1);
    }

    // -------------------------------------------------------------------
    // Persistence (same file format as the console app)
    // -------------------------------------------------------------------

    public synchronized void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOK_FILE))) {
            for (Book b : books) b.save(pw);
        } catch (IOException e) {
            System.err.println("Error: Unable to save books.");
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENT_FILE))) {
            for (Student s : students) s.save(pw);
        } catch (IOException e) {
            System.err.println("Error: Unable to save students.");
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(ISSUE_FILE))) {
            for (IssueRecord r : issueRecords) r.save(pw);
        } catch (IOException e) {
            System.err.println("Error: Unable to save issue records.");
        }
    }

    public synchronized void loadData() {
        books.clear();
        students.clear();
        issueRecords.clear();

        File booksFile = new File(BOOK_FILE);
        if (booksFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(booksFile))) {
                while (br.ready()) {
                    Book book = new Book();
                    book.load(br);
                    if (book.getId() != null && !book.getId().isEmpty()) books.add(book);
                }
            } catch (IOException e) {
                System.err.println("Warning: Could not load books.");
            }
        }

        File studentsFile = new File(STUDENT_FILE);
        if (studentsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(studentsFile))) {
                while (br.ready()) {
                    Student student = new Student();
                    student.load(br);
                    if (student.getId() != null && !student.getId().isEmpty()) students.add(student);
                }
            } catch (IOException e) {
                System.err.println("Warning: Could not load students.");
            }
        }

        File issuesFile = new File(ISSUE_FILE);
        if (issuesFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(issuesFile))) {
                while (br.ready()) {
                    IssueRecord record = new IssueRecord();
                    record.load(br);
                    if (record.getId() != null && !record.getId().isEmpty()) issueRecords.add(record);
                }
            } catch (IOException e) {
                System.err.println("Warning: Could not load issue records.");
            }
        }
    }

    // -------------------------------------------------------------------
    // Books
    // -------------------------------------------------------------------

    public synchronized Book addBook(String title, String author, String genre, int quantity) {
        if (title == null || title.isBlank()) throw new LibraryException("Title is required.");
        if (quantity < 0) quantity = 0;
        String newId = generateId("B", books.size());
        Book book = new Book(newId, title, author == null ? "" : author, genre == null ? "" : genre, quantity);
        books.add(book);
        saveData();
        return book;
    }

    public synchronized List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public synchronized Optional<Book> getBookById(String id) {
        return books.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public synchronized List<Book> searchBooksByTitle(String query) {
        String q = query == null ? "" : query.toLowerCase();
        return books.stream().filter(b -> b.getTitle().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    public synchronized Book updateBook(String id, String title, String author, String genre, Integer quantity) {
        Book book = getBookById(id).orElseThrow(() -> new LibraryException("Book with ID " + id + " not found."));
        if (title != null && !title.isBlank()) book.setTitle(title);
        if (author != null && !author.isBlank()) book.setAuthor(author);
        if (genre != null && !genre.isBlank()) book.setGenre(genre);
        if (quantity != null && quantity >= 0) {
            int diff = quantity - book.getQuantity();
            book.setQuantity(quantity);
            book.setAvailableQuantity(Math.max(0, book.getAvailableQuantity() + diff));
        }
        saveData();
        return book;
    }

    public synchronized boolean deleteBook(String id) {
        boolean removed = books.removeIf(b -> b.getId().equals(id));
        if (removed) saveData();
        return removed;
    }

    // -------------------------------------------------------------------
    // Students
    // -------------------------------------------------------------------

    public synchronized Student registerStudent(String name, String contact) {
        if (name == null || name.isBlank()) throw new LibraryException("Name is required.");
        String newId = generateId("S", students.size());
        Student student = new Student(newId, name, contact == null ? "" : contact);
        students.add(student);
        saveData();
        return student;
    }

    public synchronized List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public synchronized Optional<Student> getStudentById(String id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public synchronized List<Student> searchStudentsByName(String query) {
        String q = query == null ? "" : query.toLowerCase();
        return students.stream().filter(s -> s.getName().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    // -------------------------------------------------------------------
    // Issue / Return
    // -------------------------------------------------------------------

    public synchronized IssueRecord issueBook(String bookId, String studentId) {
        Book book = getBookById(bookId).orElseThrow(() -> new LibraryException("Book with ID " + bookId + " not found."));
        Student student = getStudentById(studentId).orElseThrow(() -> new LibraryException("Student with ID " + studentId + " not found."));

        if (book.getAvailableQuantity() <= 0) {
            throw new LibraryException("No copies of \"" + book.getTitle() + "\" are currently available.");
        }

        boolean alreadyIssued = issueRecords.stream()
                .anyMatch(r -> r.getBookId().equals(bookId) && r.getStudentId().equals(studentId) && !r.isReturned());
        if (alreadyIssued) {
            throw new LibraryException(student.getName() + " already has this book issued.");
        }

        String newId = generateId("I", issueRecords.size());
        IssueRecord record = new IssueRecord(newId, bookId, studentId, LocalDateTime.now());
        issueRecords.add(record);
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        saveData();
        return record;
    }

    public static class ReturnResult {
        public final IssueRecord record;
        public final long daysIssued;
        public final long fine;

        public ReturnResult(IssueRecord record, long daysIssued, long fine) {
            this.record = record;
            this.daysIssued = daysIssued;
            this.fine = fine;
        }
    }

    public synchronized ReturnResult returnBook(String issueId) {
        IssueRecord record = issueRecords.stream()
                .filter(r -> r.getId().equals(issueId) && !r.isReturned())
                .findFirst()
                .orElseThrow(() -> new LibraryException("Active issue record with ID " + issueId + " not found."));

        LocalDateTime returnDate = LocalDateTime.now();
        record.setReturnDate(returnDate);
        record.setReturned(true);

        long daysIssued = ChronoUnit.DAYS.between(record.getIssueDate(), returnDate);
        int daysLate = (int) Math.max(0, daysIssued - 14);
        long fine = record.calculateFine(daysLate);

        getBookById(record.getBookId())
                .ifPresent(b -> b.setAvailableQuantity(b.getAvailableQuantity() + 1));

        saveData();
        return new ReturnResult(record, daysIssued, fine);
    }

    public synchronized List<IssueRecord> getAllIssueRecords() {
        return new ArrayList<>(issueRecords);
    }

    public synchronized List<IssueRecord> getActiveIssues() {
        return issueRecords.stream().filter(r -> !r.isReturned()).collect(Collectors.toList());
    }
}
