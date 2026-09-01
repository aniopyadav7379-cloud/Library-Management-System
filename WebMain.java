import java.nio.file.Path;

/**
 * Entry point for running the Library Management System as a website
 * instead of the console menu. Run this class (instead of Main) to
 * control everything — books, students, issue/return — from a browser.
 *
 * Usage:  java WebMain [port]     (default port: 8080)
 */
public class WebMain {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }

        LibraryService service = new LibraryService();
        WebServer server = new WebServer(service, Path.of("web"));
        server.start(port);
    }
}
