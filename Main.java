import java.util.Scanner;

public class Main {

    // ANSI color codes
    private static final String RESET     = "\033[0m";
    private static final String CYAN      = "\033[36m";
    private static final String YELLOW    = "\033[33m";
    private static final String GREEN     = "\033[32m";
    private static final String RED       = "\033[31m";
    private static final String BOLD      = "\033[1m";

    private static final int WIDTH = 60;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Library library = new Library(scanner);

        boolean running = true;
        while (running) {
            displayMainMenu();
            System.out.print("  Enter your choice: ");
            String input = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                // Book Management
                case 1 -> library.addBook();
                case 2 -> library.displayAllBooks();
                case 3 -> library.searchBook();
                case 4 -> library.updateBook();
                case 5 -> library.deleteBook();

                // Student Management
                case 6 -> library.registerStudent();
                case 7 -> library.displayAllStudents();
                case 8 -> library.searchStudent();

                // Issue / Return
                case 9  -> library.issueBook();
                case 10 -> library.returnBook();
                case 11 -> library.displayAllIssueRecords();
                case 12 -> library.displayActiveIssues();

                case 0 -> {
                    library.saveData();
                    System.out.println(GREEN + "\n  Data saved. Goodbye!" + RESET);
                    running = false;
                }
                default -> System.out.println(RED + "\n  Invalid choice. Please try again." + RESET);
            }

            if (running && choice != -1) {
                System.out.print("\n  Press Enter to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private static void displayMainMenu() {
        System.out.print("\033[2J\033[H");
        System.out.print(BOLD + CYAN);
        printLine('=', WIDTH);
        centerText("LIBRARY MANAGEMENT SYSTEM", WIDTH);
        printLine('=', WIDTH);
        System.out.print(RESET);

        System.out.println(BOLD + YELLOW + "\n  BOOK MANAGEMENT" + RESET);
        printLine('-', WIDTH);
        System.out.println("  1.  Add Book");
        System.out.println("  2.  Display All Books");
        System.out.println("  3.  Search Book");
        System.out.println("  4.  Update Book");
        System.out.println("  5.  Delete Book");

        System.out.println(BOLD + YELLOW + "\n  STUDENT MANAGEMENT" + RESET);
        printLine('-', WIDTH);
        System.out.println("  6.  Register Student");
        System.out.println("  7.  Display All Students");
        System.out.println("  8.  Search Student");

        System.out.println(BOLD + YELLOW + "\n  ISSUE / RETURN MANAGEMENT" + RESET);
        printLine('-', WIDTH);
        System.out.println("  9.  Issue Book");
        System.out.println("  10. Return Book");
        System.out.println("  11. View All Issue Records");
        System.out.println("  12. View Active Issues");

        System.out.println(BOLD + YELLOW + "\n  OTHER" + RESET);
        printLine('-', WIDTH);
        System.out.println("  0.  Exit");

        System.out.print(BOLD + CYAN);
        printLine('=', WIDTH);
        System.out.print(RESET);
        System.out.println();
    }

    private static void printLine(char ch, int length) {
        System.out.println(String.valueOf(ch).repeat(length));
    }

    private static void centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        System.out.print(" ".repeat(Math.max(0, padding)));
        System.out.println(text);
    }
}
