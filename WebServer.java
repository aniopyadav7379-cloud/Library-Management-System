import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Minimal REST API + static-file server for the Library Management System.
 * Uses only classes bundled with the JDK (com.sun.net.httpserver) so the
 * whole project still builds and runs with plain javac/java — no Maven,
 * no internet access required.
 */
public class WebServer {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LibraryService service;
    private final Path webRoot;

    public WebServer(LibraryService service, Path webRoot) {
        this.service = service;
        this.webRoot = webRoot;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/books", this::handleBooks);
        server.createContext("/api/books/", this::handleBookById);
        server.createContext("/api/students", this::handleStudents);
        server.createContext("/api/students/", this::handleStudentById);
        server.createContext("/api/issues", this::handleIssues);
        server.createContext("/api/issues/", this::handleIssueById);
        server.createContext("/", this::handleStatic);

        server.setExecutor(null);
        server.start();
        System.out.println("Library web server running:  http://localhost:" + port + "/");
    }

    // -------------------------------------------------------------------
    // Books
    // -------------------------------------------------------------------

    private void handleBooks(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            if (method.equals("GET")) {
                Map<String, String> q = queryParams(ex);
                List<Book> books;
                if (q.containsKey("q")) {
                    String type = q.getOrDefault("type", "title");
                    if (type.equals("id")) {
                        books = service.getBookById(q.get("q")).map(List::of).orElse(List.of());
                    } else {
                        books = service.searchBooksByTitle(q.get("q"));
                    }
                } else {
                    books = service.getAllBooks();
                }
                sendJson(ex, 200, Json.array(books.stream().map(this::bookJson).collect(Collectors.toList())));
            } else if (method.equals("POST")) {
                Map<String, String> body = Json.parseFlatObject(readBody(ex));
                Book book = service.addBook(body.get("title"), body.get("author"), body.get("genre"),
                        parseIntOr(body.get("quantity"), 1));
                sendJson(ex, 201, bookJson(book));
            } else {
                sendJson(ex, 405, Json.error("Method not allowed"));
            }
        } catch (LibraryService.LibraryException e) {
            sendJson(ex, 400, Json.error(e.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Json.error("Server error: " + e.getMessage()));
        }
    }

    private void handleBookById(HttpExchange ex) throws IOException {
        try {
            String id = lastSegment(ex.getRequestURI().getPath());
            String method = ex.getRequestMethod();
            if (method.equals("PUT")) {
                Map<String, String> body = Json.parseFlatObject(readBody(ex));
                Book book = service.updateBook(id, body.get("title"), body.get("author"), body.get("genre"),
                        body.get("quantity") == null ? null : parseIntOr(body.get("quantity"), -1));
                sendJson(ex, 200, bookJson(book));
            } else if (method.equals("DELETE")) {
                boolean removed = service.deleteBook(id);
                if (removed) sendJson(ex, 200, new Json.ObjectBuilder().putBool("deleted", true).build());
                else sendJson(ex, 404, Json.error("Book with ID " + id + " not found."));
            } else {
                sendJson(ex, 405, Json.error("Method not allowed"));
            }
        } catch (LibraryService.LibraryException e) {
            sendJson(ex, 400, Json.error(e.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Json.error("Server error: " + e.getMessage()));
        }
    }

    // -------------------------------------------------------------------
    // Students
    // -------------------------------------------------------------------

    private void handleStudents(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            if (method.equals("GET")) {
                Map<String, String> q = queryParams(ex);
                List<Student> students;
                if (q.containsKey("q")) {
                    String type = q.getOrDefault("type", "name");
                    if (type.equals("id")) {
                        students = service.getStudentById(q.get("q")).map(List::of).orElse(List.of());
                    } else {
                        students = service.searchStudentsByName(q.get("q"));
                    }
                } else {
                    students = service.getAllStudents();
                }
                sendJson(ex, 200, Json.array(students.stream().map(this::studentJson).collect(Collectors.toList())));
            } else if (method.equals("POST")) {
                Map<String, String> body = Json.parseFlatObject(readBody(ex));
                Student student = service.registerStudent(body.get("name"), body.get("contact"));
                sendJson(ex, 201, studentJson(student));
            } else {
                sendJson(ex, 405, Json.error("Method not allowed"));
            }
        } catch (LibraryService.LibraryException e) {
            sendJson(ex, 400, Json.error(e.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Json.error("Server error: " + e.getMessage()));
        }
    }

    private void handleStudentById(HttpExchange ex) throws IOException {
        sendJson(ex, 405, Json.error("Method not allowed"));
    }

    // -------------------------------------------------------------------
    // Issues
    // -------------------------------------------------------------------

    private void handleIssues(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            if (method.equals("GET")) {
                Map<String, String> q = queryParams(ex);
                List<IssueRecord> records = "active".equals(q.get("filter"))
                        ? service.getActiveIssues() : service.getAllIssueRecords();
                sendJson(ex, 200, Json.array(records.stream().map(this::issueJson).collect(Collectors.toList())));
            } else if (method.equals("POST")) {
                Map<String, String> body = Json.parseFlatObject(readBody(ex));
                IssueRecord record = service.issueBook(body.get("bookId"), body.get("studentId"));
                sendJson(ex, 201, issueJson(record));
            } else {
                sendJson(ex, 405, Json.error("Method not allowed"));
            }
        } catch (LibraryService.LibraryException e) {
            sendJson(ex, 400, Json.error(e.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Json.error("Server error: " + e.getMessage()));
        }
    }

    private void handleIssueById(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath(); // /api/issues/{id}/return
            String method = ex.getRequestMethod();
            if (method.equals("POST") && path.endsWith("/return")) {
                String id = path.substring("/api/issues/".length(), path.length() - "/return".length());
                LibraryService.ReturnResult result = service.returnBook(id);
                String json = new Json.ObjectBuilder()
                        .put("record", issueJson(result.record))
                        .putNum("daysIssued", result.daysIssued)
                        .putNum("fine", result.fine)
                        .build();
                sendJson(ex, 200, json);
            } else {
                sendJson(ex, 404, Json.error("Not found"));
            }
        } catch (LibraryService.LibraryException e) {
            sendJson(ex, 400, Json.error(e.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, Json.error("Server error: " + e.getMessage()));
        }
    }

    // -------------------------------------------------------------------
    // JSON representations
    // -------------------------------------------------------------------

    private String bookJson(Book b) {
        return new Json.ObjectBuilder()
                .putStr("id", b.getId())
                .putStr("title", b.getTitle())
                .putStr("author", b.getAuthor())
                .putStr("genre", b.getGenre())
                .putNum("quantity", b.getQuantity())
                .putNum("availableQuantity", b.getAvailableQuantity())
                .build();
    }

    private String studentJson(Student s) {
        return new Json.ObjectBuilder()
                .putStr("id", s.getId())
                .putStr("name", s.getName())
                .putStr("contact", s.getContact())
                .build();
    }

    private String issueJson(IssueRecord r) {
        Book book = service.getBookById(r.getBookId()).orElse(null);
        Student student = service.getStudentById(r.getStudentId()).orElse(null);
        long daysOut = ChronoUnit.DAYS.between(r.getIssueDate(),
                r.isReturned() && r.getReturnDate() != null ? r.getReturnDate() : LocalDateTime.now());
        return new Json.ObjectBuilder()
                .putStr("id", r.getId())
                .putStr("bookId", r.getBookId())
                .putStr("bookTitle", book != null ? book.getTitle() : "")
                .putStr("studentId", r.getStudentId())
                .putStr("studentName", student != null ? student.getName() : "")
                .putStr("issueDate", r.getIssueDate().format(DATE_FMT))
                .putNullable("returnDate", r.isReturned() && r.getReturnDate() != null ? r.getReturnDate().format(DATE_FMT) : null)
                .putBool("returned", r.isReturned())
                .putNum("daysOut", daysOut)
                .build();
    }

    // -------------------------------------------------------------------
    // Static file serving (web/ directory: dashboard HTML/CSS/JS)
    // -------------------------------------------------------------------

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.exists(file) || Files.isDirectory(file)) {
            byte[] notFound = "404 Not Found".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(notFound); }
            return;
        }
        String contentType = guessContentType(file.toString());
        byte[] data = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

    private String guessContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (path.endsWith(".json")) return "application/json; charset=utf-8";
        if (path.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    // -------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------

    private String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

    private Map<String, String> queryParams(HttpExchange ex) {
        Map<String, String> params = new LinkedHashMap<>();
        String query = ex.getRequestURI().getRawQuery();
        if (query == null) return params;
        for (String pair : query.split("&")) {
            int idx = pair.indexOf('=');
            if (idx < 0) continue;
            String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            params.put(key, value);
        }
        return params;
    }

    private String lastSegment(String path) {
        String[] parts = path.split("/");
        return parts[parts.length - 1];
    }

    private int parseIntOr(String s, int fallback) {
        try {
            return s == null ? fallback : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
