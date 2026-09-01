# Library Management System

Now runnable two ways, sharing the same `books.txt` / `students.txt` / `issues.txt` data files:

1. **Console app** (unchanged) — `Main.java`
2. **Web dashboard** (new) — `WebMain.java` + `WebServer.java` + `LibraryService.java` + `web/`

No external libraries or build tool required — everything uses only the standard JDK
(`com.sun.net.httpserver.HttpServer` for the web server), so plain `javac` / `java` is enough.

## Run the website

```bash
javac *.java
java WebMain          # starts on http://localhost:8080
# or choose a port:
java WebMain 9090
```

Open `http://localhost:8080` in a browser. The dashboard has three tabs:

- **Books** — add, search (by ID or title), edit, delete
- **Students** — register, search (by ID or name)
- **Issue / Return** — issue a book, return a book (shows any late fine), view all/active issue records

## Run the console app (as before)

```bash
javac *.java
java Main
```

## How it fits together

- `LibraryService.java` — all the business logic (add/search/update/delete books & students,
  issue/return, fines) with no console I/O, reused by both front ends.
- `WebServer.java` — a small REST API (`/api/books`, `/api/students`, `/api/issues`, ...) plus
  static file serving for the `web/` folder.
- `web/index.html`, `web/style.css`, `web/app.js` — the browser dashboard (no framework, no build step).
- `Main.java` / `Library.java` — the original console menu, untouched.

Since both entry points read/write the same `.txt` files, don't run the console app and the web
server against the same data directory **at the same time** — pick one per session to avoid one
overwriting the other's save.

### REST API reference

| Method | Path                          | Body                              | Notes                        |
|--------|-------------------------------|------------------------------------|-------------------------------|
| GET    | `/api/books`                  | —                                   | `?type=id\|title&q=...` to search |
| POST   | `/api/books`                  | `{title,author,genre,quantity}`     | add book |
| PUT    | `/api/books/{id}`             | `{title,author,genre,quantity}`     | any field optional |
| DELETE | `/api/books/{id}`             | —                                   | |
| GET    | `/api/students`               | —                                   | `?type=id\|name&q=...` to search |
| POST   | `/api/students`               | `{name,contact}`                    | |
| GET    | `/api/issues`                 | —                                   | `?filter=active` for active only |
| POST   | `/api/issues`                 | `{bookId,studentId}`                | issue a book |
| POST   | `/api/issues/{id}/return`     | —                                   | returns book, reports fine |
